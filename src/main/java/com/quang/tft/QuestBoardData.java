package com.quang.tft;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Bảng quest dùng chung cho cả server + cấp của NPC. */
public class QuestBoardData extends SavedData {
    public static final int SLOTS = 5;

    public int level = 1;
    /** Tăng mỗi khi bảng được làm mới; quest cũ của người chơi tự hết hiệu lực. */
    public int version = 0;
    public int[] templates = new int[SLOTS];
    public boolean[] done = new boolean[SLOTS];

    public static QuestBoardData get(MinecraftServer server) {
        QuestBoardData data = server.overworld().getDataStorage()
                .computeIfAbsent(QuestBoardData::load, QuestBoardData::new, "tft_board");
        boolean invalid = data.version == 0;
        for (int t : data.templates) {
            if (Quests.template(t) == null) invalid = true;
        }
        if (invalid) data.regenerate();
        return data;
    }

    /** Tạo bảng quest mới theo cấp NPC hiện tại. */
    public void regenerate() {
        List<Integer> eligible = new ArrayList<>();
        for (int i = 0; i < Quests.TEMPLATES.size(); i++) {
            if (Quests.TEMPLATES.get(i).minLevel() <= level) eligible.add(i);
        }
        Collections.shuffle(eligible);
        for (int s = 0; s < SLOTS; s++) {
            templates[s] = eligible.get(s % eligible.size());
            done[s] = false;
        }
        version++;
        setDirty();
    }

    public boolean allDone() {
        for (boolean d : done) {
            if (!d) return false;
        }
        return true;
    }

    public static QuestBoardData load(CompoundTag tag) {
        QuestBoardData d = new QuestBoardData();
        d.level = Math.max(1, Math.min(Quests.MAX_LEVEL, tag.getInt("level")));
        d.version = tag.getInt("version");
        int[] t = tag.getIntArray("templates");
        byte[] dn = tag.getByteArray("done");
        for (int i = 0; i < SLOTS; i++) {
            if (i < t.length) d.templates[i] = t[i];
            d.done[i] = i < dn.length && dn[i] != 0;
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("level", level);
        tag.putInt("version", version);
        tag.putIntArray("templates", templates);
        byte[] dn = new byte[SLOTS];
        for (int i = 0; i < SLOTS; i++) dn[i] = (byte) (done[i] ? 1 : 0);
        tag.putByteArray("done", dn);
        return tag;
    }
}
