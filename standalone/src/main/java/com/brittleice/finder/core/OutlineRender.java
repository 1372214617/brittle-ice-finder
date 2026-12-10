package com.brittleice.finder.core;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.DynamicUniforms;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;

import java.io.Closeable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.Set;

public final class OutlineRender {
    private static final RenderSystem.AutoStorageIndexBuffer INDICES =
            RenderSystem.getSequentialBuffer(VertexFormat.Mode.LINES);
    private static final Map<ChunkPos, VBOHolder> VERTEX_BUFFERS = new HashMap<>();
    private static final Set<ChunkPos> CHUNKS_TO_REFRESH = Collections.synchronizedSet(new HashSet<>());

    private OutlineRender() {
    }

    public static void renderBlocks(PoseStack poseStack) {
        if (!ScanController.INSTANCE.isActive() || Minecraft.getInstance().player == null) {
            return;
        }
        if (ScanController.INSTANCE.syncRenderList.isEmpty()) {
            return;
        }

        if (!CHUNKS_TO_REFRESH.isEmpty()) {
            synchronized (CHUNKS_TO_REFRESH) {
                for (ChunkPos chunkPos : CHUNKS_TO_REFRESH) {
                    VBOHolder removed = VERTEX_BUFFERS.remove(chunkPos);
                    if (removed != null) {
                        removed.close();
                    }
                }
                CHUNKS_TO_REFRESH.clear();
            }
        }

        List<Map.Entry<ChunkPos, Set<OutlineRenderTarget>>> entries;
        synchronized (ScanController.INSTANCE.syncRenderList) {
            entries = new ArrayList<>(ScanController.INSTANCE.syncRenderList.entrySet());
        }

        for (Map.Entry<ChunkPos, Set<OutlineRenderTarget>> entry : entries) {
            ChunkPos chunkPos = entry.getKey();
            Set<OutlineRenderTarget> targets = entry.getValue();
            if (targets == null || targets.isEmpty()) {
                continue;
            }

            VBOHolder holder = VERTEX_BUFFERS.get(chunkPos);
            if (holder == null) {
                BufferBuilder bufferBuilder = Tesselator.getInstance().begin(
                        RenderPipelines.LINES.getVertexFormatMode(),
                        RenderPipelines.LINES.getVertexFormat()
                );
                List<OutlineRenderTarget> snapshot;
                synchronized (targets) {
                    snapshot = new ArrayList<>(targets);
                }
                for (OutlineRenderTarget target : snapshot) {
                    if (target == null) {
                        continue;
                    }
                    ShapeRenderer.renderShape(
                            poseStack,
                            bufferBuilder,
                            Shapes.block(),
                            target.x(),
                            target.y(),
                            target.z(),
                            target.color(),
                            1.0f
                    );
                }
                try (MeshData meshData = bufferBuilder.build()) {
                    if (meshData != null) {
                        int indexCount = meshData.drawState().indexCount();
                        GpuBuffer gpuBuffer = RenderSystem.getDevice().createBuffer(
                                () -> "Brittle Ice vertex buffer",
                                GpuBuffer.USAGE_VERTEX,
                                meshData.vertexBuffer()
                        );
                        holder = new VBOHolder(gpuBuffer, indexCount);
                        VERTEX_BUFFERS.put(chunkPos, holder);
                    }
                }
            }

            if (holder == null || holder.vertexBuffer() == null || holder.indexCount() == 0) {
                continue;
            }

            Vec3 negatedCam = Minecraft.getInstance().gameRenderer.getMainCamera().position().reverse();
            Matrix4fStack modelView = RenderSystem.getModelViewStack();
            GpuTextureView colorTexture = Minecraft.getInstance().getMainRenderTarget().getColorTextureView();
            GpuTextureView depthTexture = Minecraft.getInstance().getMainRenderTarget().getDepthTextureView();

            modelView.pushMatrix();
            modelView.translate((float) negatedCam.x(), (float) negatedCam.y(), (float) negatedCam.z());

            GpuBufferSlice[] uniforms = RenderSystem.getDynamicUniforms().writeTransforms(
                    new DynamicUniforms.Transform(
                            new Matrix4f(modelView),
                            new Vector4f(1.0f, 1.0f, 1.0f, 1.0f),
                            new Vector3f(),
                            new Matrix4f()
                    )
            );

            GL11.glDisable(GL11.GL_DEPTH_TEST);
            RenderSystem.setShaderFog(uniforms[0]);
            GpuBuffer indexBuffer = INDICES.getBuffer(holder.indexCount());

            try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                    () -> "brittle_ice_finder",
                    colorTexture,
                    OptionalInt.empty(),
                    depthTexture,
                    OptionalDouble.empty()
            )) {
                RenderSystem.bindDefaultUniforms(renderPass);
                renderPass.setVertexBuffer(0, holder.vertexBuffer());
                renderPass.setIndexBuffer(indexBuffer, INDICES.type());
                renderPass.setUniform("DynamicTransforms", uniforms[0]);
                renderPass.setPipeline(RenderPipelines.LINES);
                renderPass.drawIndexed(0, 0, holder.indexCount(), 1);
            }

            GL11.glEnable(GL11.GL_DEPTH_TEST);
            modelView.popMatrix();
        }
    }

    public static void clearVBOs() {
        for (VBOHolder holder : VERTEX_BUFFERS.values()) {
            if (holder != null) {
                holder.close();
            }
        }
        VERTEX_BUFFERS.clear();
        CHUNKS_TO_REFRESH.clear();
    }

    public static void clearVBOsFor(List<ChunkPos> chunks) {
        if (!chunks.isEmpty()) {
            CHUNKS_TO_REFRESH.addAll(chunks);
        }
    }

    public static void refreshVBOForChunk(ChunkPos chunkPos) {
        CHUNKS_TO_REFRESH.add(chunkPos);
    }

    private record VBOHolder(GpuBuffer vertexBuffer, int indexCount) implements Closeable {
        @Override
        public void close() {
            if (vertexBuffer != null) {
                vertexBuffer.close();
            }
        }
    }
}
