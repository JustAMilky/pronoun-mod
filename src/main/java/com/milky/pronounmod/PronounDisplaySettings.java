package com.milky.pronounmod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

public class PronounDisplaySettings extends SavedData {

    public static class DisplayConfig {
        public boolean showInTabList;
        public boolean showInChat;
    }

    private final Map<UUID, DisplayConfig> displayConfigs = new HashMap<>();

    public static final SavedData.Factory<PronounDisplaySettings> FACTORY =
        new SavedData.Factory<>(PronounDisplaySettings::new, PronounDisplaySettings::load, null);

    public static PronounDisplaySettings get(MinecraftServer server) {
        return server.overworld()
            .getDataStorage()
            .computeIfAbsent(FACTORY, "pronounmod_display_settings");
    }

    public void setDisplayConfig(UUID player, DisplayConfig value) {
        displayConfigs.put(player, value);
        setDirty();
    }

    public DisplayConfig getDisplayConfig(UUID player) {
        return displayConfigs.computeIfAbsent(player, uuid -> {
            DisplayConfig config = new DisplayConfig();
            config.showInTabList = true;
            config.showInChat = true;
            setDirty();
            return config;
        });
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        for (Map.Entry<UUID, DisplayConfig> entry : displayConfigs.entrySet()) {
            CompoundTag config = new CompoundTag();
            config.putBoolean("showInTabList", entry.getValue().showInTabList);
            config.putBoolean("showInChat", entry.getValue().showInChat);

            tag.put(entry.getKey().toString(), config);
        }

        return tag;
    }

    public static PronounDisplaySettings load(
        CompoundTag tag,
        HolderLookup.Provider registries
    ) {
        PronounDisplaySettings data = new PronounDisplaySettings();

        for (String key : tag.getAllKeys()) {
            UUID uuid = UUID.fromString(key);
            CompoundTag config = tag.getCompound(key);

            DisplayConfig displayConfig = new DisplayConfig();
            displayConfig.showInTabList = config.getBoolean("showInTabList");
            displayConfig.showInChat = config.getBoolean("showInChat");

            data.displayConfigs.put(uuid, displayConfig);
        }

        return data;
    }
}
