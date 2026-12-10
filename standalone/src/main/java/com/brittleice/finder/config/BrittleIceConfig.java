package com.brittleice.finder.config;

import com.brittleice.finder.core.BrittleIceMode;
import com.brittleice.finder.core.BrittleIceTarget;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Locked configuration: ONLY stores scan distance and the enabled/color state
 * of the two hardcoded brittle-ice targets. No custom blocks can ever be loaded.
 */
public final class BrittleIceConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("brittle_ice_finder");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String CONFIG_FILE = "brittle-ice-finder.json";

    public static final int MIN_STEP = 0;
    public static final int MAX_STEP = 5;

    private final BrittleIceTarget waterTarget = new BrittleIceTarget(
            BrittleIceMode.WATER, false, BrittleIceMode.WATER.defaultColor()
    );
    private final BrittleIceTarget blueIceTarget = new BrittleIceTarget(
            BrittleIceMode.BLUE_ICE, false, BrittleIceMode.BLUE_ICE.defaultColor()
    );
    private final List<BrittleIceTarget> lockedTargets = List.of(waterTarget, blueIceTarget);

    private int radiusStep = 2;

    public List<BrittleIceTarget> targets() {
        return lockedTargets;
    }

    public int radiusStep() {
        return radiusStep;
    }

    public int getRadius() {
        return Math.max(MIN_STEP, Math.min(MAX_STEP, radiusStep)) * 3;
    }

    public int getHalfRange() {
        return Math.max(0, getRadius() / 2);
    }

    public int getVisualRadius() {
        return Math.max(1, getRadius());
    }

    public void incrementRadius() {
        radiusStep = (radiusStep < MAX_STEP) ? radiusStep + 1 : MIN_STEP;
        save();
    }

    public void decrementRadius() {
        radiusStep = (radiusStep > MIN_STEP) ? radiusStep - 1 : MAX_STEP;
        save();
    }

    public void load() {
        Path path = configPath();
        if (Files.notExists(path)) {
            save();
            return;
        }
        try {
            JsonObject obj = GSON.fromJson(Files.readString(path), JsonObject.class);
            if (obj == null) {
                return;
            }
            if (obj.has("radiusStep")) {
                int r = obj.get("radiusStep").getAsInt();
                radiusStep = Math.max(MIN_STEP, Math.min(MAX_STEP, r));
            }
            if (obj.has("waterEnabled")) {
                waterTarget.setEnabled(obj.get("waterEnabled").getAsBoolean());
            }
            if (obj.has("waterColor")) {
                waterTarget.setColor(obj.get("waterColor").getAsInt());
            }
            if (obj.has("blueIceEnabled")) {
                blueIceTarget.setEnabled(obj.get("blueIceEnabled").getAsBoolean());
            }
            if (obj.has("blueIceColor")) {
                blueIceTarget.setColor(obj.get("blueIceColor").getAsInt());
            }
        } catch (Exception e) {
            LOGGER.warn("Failed to load {}, using locked defaults: {}", CONFIG_FILE, e.getMessage());
        }
    }

    public void save() {
        Path path = configPath();
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            JsonObject obj = new JsonObject();
            obj.addProperty("radiusStep", radiusStep);
            obj.addProperty("waterEnabled", waterTarget.enabled());
            obj.addProperty("waterColor", waterTarget.color());
            obj.addProperty("blueIceEnabled", blueIceTarget.enabled());
            obj.addProperty("blueIceColor", blueIceTarget.color());
            Files.writeString(path, GSON.toJson(obj));
        } catch (Exception e) {
            LOGGER.error("Failed to save {}: {}", CONFIG_FILE, e.getMessage());
        }
    }

    private static Path configPath() {
        return FabricLoader.getInstance().getConfigDir().resolve(CONFIG_FILE);
    }
}
