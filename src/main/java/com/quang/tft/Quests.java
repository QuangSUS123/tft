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

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class Quests {
    public static final int MAX_LEVEL = 10;

    /** Coin thưởng gốc theo cấp NPC (cấp 1 đến 10). Sửa tại đây. */
    public static final int[] REWARD_BASE = {6, 10, 16, 25, 40, 65, 100, 150, 230, 350};
    /** Giá nâng từ cấp 1 lên 2, 2 lên 3, ... 9 lên 10. */
    public static final int[] UPGRADE_COST = {50, 110, 220, 420, 700, 1200, 2000, 3200, 5000};
    /** Chờ sau khi hủy quest: 5 phút. */
    public static final int CANCEL_COOLDOWN_TICKS = 5 * 60 * 20;

    public record Template(String name, String target, boolean mining, int minLevel, int baseGoal,
                           boolean scales, double rewardMult,
                           Supplier<MobEffect> debuff, String debuffName,
                           Predicate<LivingEntity> kill, Predicate<BlockState> mine) {
        public String description(int level) {
            return (mining ? "Đào " : "Hạ ") + goal(level, this) + " " + target;
        }
    }

    private static Template kill(String name, String target, int minLevel, int baseGoal, boolean scales,
                                 double mult, Supplier<MobEffect> debuff, String debuffName,
                                 EntityType<?>... types) {
        List<EntityType<?>> list = Arrays.asList(types);
        return new Template(name, target, false, minLevel, baseGoal, scales, mult, debuff, debuffName,
                e -> list.contains(e.getType()), null);
    }

    private static Template mine(String name, String target, int minLevel, int baseGoal, double mult,
                                 Supplier<MobEffect> debuff, String debuffName,
                                 Predicate<BlockState> blocks) {
        return new Template(name, target, true, minLevel, baseGoal, true, mult, debuff, debuffName,
                null, blocks);
    }

    /** Toàn bộ mẫu quest. Mỗi lần làm mới bảng sẽ bốc ngẫu nhiên 5 mẫu hợp với cấp NPC. */
    public static final List<Template> TEMPLATES = List.of(
            kill("Săn Zombie", "Zombie", 1, 12, true, 1.0,
                    () -> MobEffects.MOVEMENT_SLOWDOWN, "Chậm I", EntityType.ZOMBIE, EntityType.HUSK),
            kill("Diệt Xương", "Skeleton", 1, 10, true, 1.0,
                    () -> MobEffects.DIG_SLOWDOWN, "Đào chậm I", EntityType.SKELETON, EntityType.STRAY),
            kill("Dọn Creeper", "Creeper", 1, 6, true, 1.1,
                    () -> MobEffects.HUNGER, "Đói I", EntityType.CREEPER),
            kill("Diệt Nhện", "Nhện", 1, 10, true, 1.0,
                    () -> MOVEMENT(), "Chậm I", EntityType.SPIDER, EntityType.CAVE_SPIDER),
            mine("Thợ Mỏ", "khối quặng", 1, 12, 1.0,
                    () -> MobEffects.DIG_SLOWDOWN, "Đào chậm I", s -> s.is(Tags.Blocks.ORES)),
            kill("Săn Enderman", "Enderman", 3, 4, true, 1.5,
                    () -> MobEffects.HUNGER, "Đói I", EntityType.ENDERMAN),
            kill("Diệt Phù Thủy", "Witch", 3, 3, true, 1.5,
                    () -> MobEffects.DIG_SLOWDOWN, "Đào chậm I", EntityType.WITCH),
            kill("Chống Cướp", "Pillager", 4, 6, true, 1.3,
                    () -> MOVEMENT(), "Chậm I", EntityType.PILLAGER, EntityType.VINDICATOR),
            mine("Thợ Kim Cương", "kim cương", 4, 4, 1.6,
                    () -> MobEffects.DIG_SLOWDOWN, "Đào chậm I", s -> s.is(Tags.Blocks.ORES_DIAMOND)),
            kill("Hạ Blaze", "Blaze", 5, 6, true, 1.5,
                    () -> MobEffects.HUNGER, "Đói I", EntityType.BLAZE),
            kill("Xương Héo", "Wither Skeleton", 5, 5, true, 1.6,
                    () -> MOVEMENT(), "Chậm I", EntityType.WITHER_SKELETON),
            kill("Hạ Ghast", "Ghast", 6, 3, true, 1.8,
                    () -> MOVEMENT(), "Chậm I", EntityType.GHAST),
            kill("Thủy Quái", "Guardian", 7, 5, true, 1.4,
                    () -> MobEffects.HUNGER, "Đói I", EntityType.GUARDIAN),
            kill("Diệt Evoker", "Evoker", 7, 2, true, 2.0,
                    () -> MobEffects.HUNGER, "Đói I", EntityType.EVOKER),
            kill("Hạ Ravager", "Ravager", 8, 2, true, 2.5,
                    () -> MobEffects.DIG_SLOWDOWN, "Đào chậm I", EntityType.RAVAGER),
            kill("Elder Guardian", "Elder Guardian", 9, 1, false, 5.0,
                    () -> MOVEMENT(), "Chậm I", EntityType.ELDER_GUARDIAN),
            kill("Săn Warden", "Warden", 9, 1, false, 6.0,
                    () -> MobEffects.HUNGER, "Đói I", EntityType.WARDEN),
            kill("Hạ Wither", "Wither", 10, 1, false, 8.0,
                    () -> MobEffects.HUNGER, "Đói I", EntityType.WITHER),
            kill("Rồng Ender", "Ender Dragon", 10, 1, false, 8.0,
                    () -> MOVEMENT(), "Chậm I", EntityType.ENDER_DRAGON)
    );

    private static MobEffect MOVEMENT() {
        return MobEffects.MOVEMENT_SLOWDOWN;
    }

    public static Template template(int index) {
        return index >= 0 && index < TEMPLATES.size() ? TEMPLATES.get(index) : null;
    }

    private static int clampLevel(int level) {
        return Math.max(1, Math.min(MAX_LEVEL, level));
    }

    /** Số lượng cần làm, tăng theo cấp NPC. */
    public static int goal(int level, Template t) {
        if (!t.scales()) return t.baseGoal();
        return Math.max(1, (int) Math.round(t.baseGoal() * (1 + 0.25 * (clampLevel(level) - 1))));
    }

    public static int reward(int level, Template t) {
        return Math.max(1, (int) Math.round(REWARD_BASE[clampLevel(level) - 1] * t.rewardMult()));
    }

    /** Giá nâng lên cấp tiếp theo, -1 nếu đã tối đa. */
    public static int upgradeCost(int level) {
        return level >= MAX_LEVEL ? -1 : UPGRADE_COST[level - 1];
    }

    /** Giá làm mới bảng ngay lập tức. */
    public static int resetCost(int level) {
        return 20 * clampLevel(level);
    }

    // ---------- Logic cho người chơi ----------

    public static void start(ServerPlayer p, int slot) {
        validate(p);
        QuestBoardData board = QuestBoardData.get(p.server);
        if (TftData.getQuest(p) >= 0) {
            p.sendSystemMessage(Component.literal("Bạn đang làm một quest rồi, hãy hoàn thành hoặc hủy nó."));
            return;
        }
        if (slot < 0 || slot >= QuestBoardData.SLOTS || board.done[slot]) return;

        long now = p.server.overworld().getGameTime();
        long until = TftData.getCooldownUntil(p);
        if (now < until) {
            long seconds = (until - now + 19) / 20;
            p.sendSystemMessage(Component.literal("Bạn vừa hủy quest, phải chờ " + seconds + " giây nữa."));
            return;
        }

        int templateIndex = board.templates[slot];
        Template t = template(templateIndex);
        if (t == null) return;
        TftData.setQuest(p, slot);
        TftData.setQuestVersion(p, board.version);
        TftData.setQuestTemplate(p, templateIndex);
        TftData.setQuestGoal(p, goal(board.level, t));
        TftData.setQuestReward(p, reward(board.level, t));
        TftData.setProgress(p, 0);
        p.sendSystemMessage(Component.literal("Đã nhận quest: " + t.name()
                + " (debuff: " + t.debuffName() + ")"));
    }

    /** Hủy quest để chọn quest khác: phải chờ 5 phút. */
    public static void cancel(ServerPlayer p) {
        if (TftData.getQuest(p) < 0) return;
        clear(p);
        TftData.setCooldownUntil(p, p.server.overworld().getGameTime() + CANCEL_COOLDOWN_TICKS);
        p.sendSystemMessage(Component.literal("Đã hủy quest. Bạn phải chờ 5 phút mới nhận quest mới."));
    }

    private static void clear(ServerPlayer p) {
        Template t = template(TftData.getQuestTemplate(p));
        if (t != null) p.removeEffect(t.debuff().get());
        TftData.setQuest(p, -1);
        TftData.setProgress(p, 0);
    }

    /** Quest không còn hiệu lực nếu có người khác làm xong hoặc bảng đã làm mới. */
    public static void validate(ServerPlayer p) {
        int slot = TftData.getQuest(p);
        if (slot < 0) return;
        QuestBoardData board = QuestBoardData.get(p.server);
        if (slot >= QuestBoardData.SLOTS
                || TftData.getQuestVersion(p) != board.version
                || board.done[slot]) {
            clear(p);
            p.sendSystemMessage(Component.literal(
                    "Quest của bạn không còn hiệu lực (đã có người hoàn thành hoặc bảng được làm mới)."));
        }
    }

    private static Template active(ServerPlayer p) {
        return TftData.getQuest(p) >= 0 ? template(TftData.getQuestTemplate(p)) : null;
    }

    public static void onKill(ServerPlayer p, LivingEntity victim) {
        validate(p);
        Template t = active(p);
        if (t != null && t.kill() != null && t.kill().test(victim)) addProgress(p, t);
    }

    public static void onMine(ServerPlayer p, BlockState state) {
        validate(p);
        Template t = active(p);
        if (t != null && t.mine() != null && t.mine().test(state)) addProgress(p, t);
    }

    /** Đủ yêu cầu thì chỉ báo "chờ nhận thưởng"; phải về NPC bấm nhận mới tính là hoàn thành. */
    private static void addProgress(ServerPlayer p, Template t) {
        int goal = TftData.getQuestGoal(p);
        int progress = TftData.getProgress(p);
        if (progress >= goal) return; // đã đủ, chỉ còn chờ nhận thưởng
        progress++;
        TftData.setProgress(p, progress);
        if (progress >= goal) {
            p.removeEffect(t.debuff().get());
            p.sendSystemMessage(Component.literal("Bạn đã đủ yêu cầu quest " + t.name()
                    + "! Hãy quay về NPC để nhận thưởng."));
        }
    }

    public static boolean isReady(ServerPlayer p) {
        return TftData.getQuest(p) >= 0 && TftData.getProgress(p) >= TftData.getQuestGoal(p);
    }

    /** Nhận thưởng khi đứng ở NPC (gọi từ nút trong shop). */
    public static void claim(ServerPlayer p) {
        validate(p);
        Template t = active(p);
        if (t == null) return;
        if (!isReady(p)) {
            p.sendSystemMessage(Component.literal("Quest chưa đủ yêu cầu."));
            return;
        }
        complete(p, t);
    }

    /** Lệnh /tftquest: xem tiến độ quest của mình. */
    public static void showProgress(ServerPlayer p) {
        validate(p);
        Template t = active(p);
        if (t == null) {
            p.sendSystemMessage(Component.literal("Bạn chưa nhận quest nào. Hãy đến NPC để nhận quest."));
            long remain = TftData.getCooldownUntil(p) - p.server.overworld().getGameTime();
            if (remain > 0) {
                p.sendSystemMessage(Component.literal("Bạn phải chờ " + ((remain + 19) / 20)
                        + " giây nữa mới nhận được quest mới (do đã hủy quest)."));
            }
            return;
        }
        int level = QuestBoardData.get(p.server).level;
        int goal = TftData.getQuestGoal(p);
        int progress = Math.min(goal, TftData.getProgress(p));
        p.sendSystemMessage(Component.literal("Quest: " + t.name() + " - " + t.description(level)));
        p.sendSystemMessage(Component.literal("Tiến độ: " + progress + "/" + goal
                + " | Thưởng: " + TftData.getQuestReward(p) + " coin"));
        if (progress >= goal) {
            p.sendSystemMessage(Component.literal("Đã đủ yêu cầu! Hãy quay về NPC để nhận thưởng."));
        } else {
            p.sendSystemMessage(Component.literal("Debuff đang chịu: " + t.debuffName()));
        }
    }

    private static void complete(ServerPlayer p, Template t) {
        QuestBoardData board = QuestBoardData.get(p.server);
        int slot = TftData.getQuest(p);
        int reward = TftData.getQuestReward(p);
        clear(p);
        board.done[slot] = true;
        board.setDirty();
        TftData.addCoins(p, reward);
        p.sendSystemMessage(Component.literal("Hoàn thành quest " + t.name() + "! +" + reward + " coin"));
        p.server.getPlayerList().broadcastSystemMessage(Component.literal(
                p.getName().getString() + " đã hoàn thành quest " + t.name() + "."), false);
        if (board.allDone()) {
            board.regenerate();
            p.server.getPlayerList().broadcastSystemMessage(Component.literal(
                    "Tất cả quest đã hoàn thành, bảng quest được làm mới!"), false);
        }
    }

    /** Gọi mỗi 2 giây: kiểm tra quest còn hiệu lực và duy trì debuff. */
    public static void tick(ServerPlayer p) {
        validate(p);
        Template t = active(p);
        if (t != null && TftData.getProgress(p) < TftData.getQuestGoal(p)) {
            p.addEffect(new MobEffectInstance(t.debuff().get(), 100, 0, true, false));
        }
    }
}
