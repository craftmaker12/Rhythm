package com.craftmaker.rhythm;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RhythmData extends SavedData {
    public boolean nightmare;
    public final Map<UUID, String> morphs = new HashMap<>();

    public static RhythmData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(RhythmData::load, RhythmData::new, "rhythm_horror");
    }

    private static RhythmData load(CompoundTag tag) {
        RhythmData data = new RhythmData();
        data.nightmare = tag.getBoolean("nightmare");
        CompoundTag m = tag.getCompound("morphs");
        for (String key : m.getAllKeys()) data.morphs.put(UUID.fromString(key), m.getString(key));
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("nightmare", nightmare);
        CompoundTag m = new CompoundTag();
        morphs.forEach((k, v) -> m.putString(k.toString(), v));
        tag.put("morphs", m);
        return tag;
    }
}
