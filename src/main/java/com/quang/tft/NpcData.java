package com.quang.tft;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.saveddata.SavedData;

/** Nhớ NPC đã được spawn trong thế giới này chưa. */
public class NpcData extends SavedData {
    public boolean spawned = false;

    public static NpcData load(CompoundTag tag) {
        NpcData data = new NpcData();
        data.spawned = tag.getBoolean("spawned");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("spawned", spawned);
        return tag;
    }
}
