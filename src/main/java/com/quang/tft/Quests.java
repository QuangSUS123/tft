package com.quang.tft;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;

import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class Quests {
    public record Quest(String name, String description, int goal, int reward,
                        Supplier<MobEffect> debuff, String debuffName,
                        Predicate<LivingEntity> killTarget, Predicate<BlockState> mineTarget) {}

    /** Danh sách quest. Sửa số lượng, thưởng, debuff ở đây. */
    public static final List<Quest> ALL = List.of(
            new Quest("Săn Zombie", "Hạ 10 Zombie", 10, 40,
                    () -> MobEffects.MOVEMENT_SLOWDOWN, "Chậm I",
                    e -> e.getType() == EntityType.ZOMBIE, null),
            new Quest("Diệt Xương", "Hạ 8 Skeleton", 8, 40,
                    () -> MobEffects.DIG_SLOWDOWN, "Đào chậm I",
                    e -> e.getType() == EntityType.SKELETON, null),
            new Quest("Dọn Creeper", "Hạ 5 Creeper", 5, 50,
                    () -> MobEffects.HUNGER, "Đói I",
                    e -> e.getType() == EntityType.CREEPER, null),
            new Quest("Thợ Mỏ", "Đào 10 khối quặng", 10, 60,
                    () -> MobEffects.DIG_SLOWDOWN, "Đào chậm I",
                    null, state -> state.is(Tags.Blocks.ORES))
    );

    public static void start(ServerPlayer p, int index) {
        if (TftData.getQuest(p) >= 0) {
            p.sendSystemMessage(Component.literal("Bạn đang làm một quest rồi, hãy hoàn thành hoặc hủy nó."));
            return;
        }
        if (index < 0 || index >= ALL.size()) return;
        TftData.setQuest(p, index);
        TftData.setProgress(p, 0);
        p.sendSystemMessage(Component.literal("Đã nhận quest: " + ALL.get(index).name()
                + " (debuff: " + ALL.get(index).debuffName() + ")"));
    }

    public static void cancel(ServerPlayer p) {
        Quest q = current(p);
        if (q != null) p.removeEffect(q.debuff().get());
        TftData.setQuest(p, -1);
        TftData.setProgress(p, 0);
    }

    public static Quest current(ServerPlayer p) {
        int i = TftData.getQuest(p);
        return i >= 0 && i < ALL.size() ? ALL.get(i) : null;
    }

    public static void onKill(ServerPlayer p, LivingEntity victim) {
        Quest q = current(p);
        if (q != null && q.killTarget() != null && q.killTarget().test(victim)) addProgress(p, q);
    }

    public static void onMine(ServerPlayer p, BlockState state) {
        Quest q = current(p);
        if (q != null && q.mineTarget() != null && q.mineTarget().test(state)) addProgress(p, q);
    }

    private static void addProgress(ServerPlayer p, Quest q) {
        int progress = TftData.getProgress(p) + 1;
        if (progress >= q.goal()) {
            TftData.addCoins(p, q.reward());
            p.removeEffect(q.debuff().get());
            TftData.setQuest(p, -1);
            TftData.setProgress(p, 0);
            p.sendSystemMessage(Component.literal("Hoàn thành quest " + q.name() + "! +" + q.reward() + " coin"));
        } else {
            TftData.setProgress(p, progress);
        }
    }

    /** Gọi mỗi 2 giây: duy trì debuff của quest đang làm. */
    public static void applyDebuff(ServerPlayer p) {
        Quest q = current(p);
        if (q == null) return;
        p.addEffect(new MobEffectInstance(q.debuff().get(), 100, 0, true, false));
    }
}
