package com.brittleice.xray;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pro.mikey.xray.core.scanner.ScanStore;
import pro.mikey.xray.core.scanner.ScanType;

import java.nio.file.Files;
import java.nio.file.Path;

public final class BrittleIceState {
    private static final Logger LOGGER = LoggerFactory.getLogger(BrittleIceConstants.MOD_ID);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String STATE_FILE = "xray-brittle-ice.json";

    private BrittleIceState() {
    }

    public static void ensureDefaultsAdded(ScanStore store) {
        if (store.categories().isEmpty()) {
            return;
        }
        if (isDefaultsAdded()) {
            return;
        }

        boolean changed = false;
        for (BrittleIceMode mode : BrittleIceMode.values()) {
            if (!hasModeEntry(store, mode)) {
                BrittleIceScanType entry = new BrittleIceScanType(
                        mode,
                        mode.displayName(),
                        mode.defaultColor(),
                        store.getNextOrder(),
                        false
                );
                store.addEntry(entry);
                changed = true;
            }
        }

        if (changed) {
            store.save();
        }
        markDefaultsAdded();
    }

    private static boolean hasModeEntry(ScanStore store, BrittleIceMode mode) {
        for (ScanStore.Category category : store.categories()) {
            for (ScanType entry : category.entries()) {
                if (entry instanceof BrittleIceScanType brittle && brittle.mode() == mode) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Path statePath() {
        return FabricLoader.getInstance().getConfigDir().resolve(STATE_FILE);
    }

    private static boolean isDefaultsAdded() {
        Path path = statePath();
        if (Files.notExists(path)) {
            return false;
        }
        try {
            JsonObject obj = GSON.fromJson(Files.readString(path), JsonObject.class);
            return obj != null && obj.has("defaultsAdded") && obj.get("defaultsAdded").getAsBoolean();
        } catch (Exception e) {
            LOGGER.warn("Failed to read {}: {}", STATE_FILE, e.getMessage());
            return false;
        }
    }

    private static void markDefaultsAdded() {
        Path path = statePath();
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            JsonObject obj = new JsonObject();
            obj.addProperty("defaultsAdded", true);
            Files.writeString(path, GSON.toJson(obj));
        } catch (Exception e) {
            LOGGER.warn("Failed to write {}: {}", STATE_FILE, e.getMessage());
        }
    }
}
