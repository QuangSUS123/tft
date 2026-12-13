package com.quang.tft;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;

/** Dữ liệu từng người chơi (coin, quest đang làm, hồi hủy quest). Không mất khi chết. */
public class TftData {
    private static CompoundTag root(Player player) {
        CompoundTag data = player.getPersistentData();
        if (!data.contains(Player.PERSISTED_NBT_TAG, Tag.TAG_COMPOUND)) {
            data.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        }
        CompoundTag persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        if (!persisted.contains("tft", Tag.TAG_COMPOUND)) {
            persisted.put("tft", new CompoundTag());
        }
        return persisted.getCompound("tft");
    }

    public static int getCoins(Player p) {
        return root(p).getInt("coins");
    }

    public static void addCoins(Player p, int amount) {
        long value = (long) getCoins(p) + amount;
        root(p).putInt("coins", (int) Math.max(0, Math.min(value, 2_000_000_000L)));
    }

    public static boolean spend(Player p, int amount) {
        if (getCoins(p) < amount) return false;
        addCoins(p, -amount);
        return true;
    }

    /** Ô quest đang làm (0 đến 4), -1 nếu không có. */
    public static int getQuest(Player p) {
        CompoundTag r = root(p);
        return r.contains("quest") ? r.getInt("quest") : -1;
    }

    public static void setQuest(Player p, int slot) {
        root(p).putInt("quest", slot);
    }

    public static int getProgress(Player p) {
        return root(p).getInt("progress");
    }

    public static void setProgress(Player p, int value) {
        root(p).putInt("progress", value);
    }

    public static int getQuestVersion(Player p) {
        return root(p).getInt("questVersion");
    }

    public static void setQuestVersion(Player p, int v) {
        root(p).putInt("questVersion", v);
    }

    public static int getQuestTemplate(Player p) {
        return root(p).getInt("questTemplate");
    }

    public static void setQuestTemplate(Player p, int v) {
        root(p).putInt("questTemplate", v);
    }

    public static int getQuestGoal(Player p) {
        return root(p).getInt("questGoal");
    }

    public static void setQuestGoal(Player p, int v) {
        root(p).putInt("questGoal", v);
    }

    public static int getQuestReward(Player p) {
        return root(p).getInt("questReward");
    }

    public static void setQuestReward(Player p, int v) {
        root(p).putInt("questReward", v);
    }

    /** Thời điểm (game tick) được phép nhận quest mới sau khi hủy. */
    public static long getCooldownUntil(Player p) {
        return root(p).getLong("cooldownUntil");
    }

    public static void setCooldownUntil(Player p, long tick) {
        root(p).putLong("cooldownUntil", tick);
    }
}
