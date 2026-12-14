package com.quang.tft;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Hiệu ứng riêng của trang bị TFT. Người chơi lấy trang bị từ slot Curios,
 * quái lấy từ danh sách id lưu lúc xuất hiện. Đồ ánh sáng nhân con số hiệu ứng (không nhân hồi chiêu).
 */
public class GearEffects {
    public record Gear(String id, double mult) {}

    static class State {
        long lastCombat = -100000, lastHurt = -100000, lastAttack = -100000, lastAbility = -100000;
        long immuneUntil, damageBuffUntil, protectorUntil, quicksilverUntil, deathfireUntil,
                healCutUntil, thiefUntil, handUntil;
        double damageBuffPct, protectorArmor, healCutPct, thiefMult = 1;
        int titan, guinsoo, kraken, archangel, flailHits, shivHits, winterHits, guaranteedCrits,
                rfKills, thiefType, handMode;
        float pending;
        int pendingTicks;
        UUID deathfireTarget;
        boolean justStarted, adaptiveNear;
        long gearTick = -100000;
        List<Gear> gear = List.of();
        final Map<String, Long> ready = new HashMap<>();     // hồi chiêu hiệu ứng chủ động
        final Map<String, Long> periodic = new HashMap<>();  // chu kỳ lặp
    }

    private static final Map<UUID, State> STATES = new ConcurrentHashMap<>();

    static State state(LivingEntity e) {
        return STATES.computeIfAbsent(e.getUUID(), k -> new State());
    }

    public static void forget(LivingEntity e) {
        STATES.remove(e.getUUID());
    }

    private static long now(LivingEntity e) {
        return e.level().getGameTime();
    }

    /** Có cần xử lý thực thể này không (người chơi hoặc quái có trang bị). */
    public static boolean relevant(LivingEntity e) {
        return e instanceof Player || e.getPersistentData().contains(MobGear.IDS_KEY);
    }

    // ---------------------------------------------------------------- trang bị đang mang

    static List<Gear> gear(LivingEntity e) {
        State s = state(e);
        long now = now(e);
        if (now - s.gearTick < 5) return s.gear;
        s.gearTick = now;
        List<Gear> list = new ArrayList<>();
        if (e instanceof ServerPlayer player) {
            CuriosApi.getCuriosInventory(player).ifPresent(handler -> {
                ICurioStacksHandler stacks = handler.getCurios().get("tft_item");
                if (stacks == null) return;
                IDynamicStackHandler slots = stacks.getStacks();
                for (int i = 0; i < slots.getSlots(); i++) {
                    addStack(list, slots.getStackInSlot(i));
                }
            });
        } else if (e.getPersistentData().contains(MobGear.IDS_KEY)) {
            String ids = e.getPersistentData().getString(MobGear.IDS_KEY);
            if (!ids.isEmpty()) {
                for (String id : ids.split(",")) list.add(new Gear(id, 1.0));
            }
        }
        s.gear = list;
        return list;
    }

    private static void addStack(List<Gear> list, ItemStack stack) {
        if (stack.isEmpty()) return;
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (key == null || !key.getNamespace().equals(TftMod.MODID)) return;
        String path = key.getPath();
        if (path.endsWith("_radiant")) {
            list.add(new Gear(path.substring(0, path.length() - "_radiant".length()), ModItems.RADIANT_MULTIPLIER));
        } else {
            list.add(new Gear(path, 1.0));
        }
    }

    // ---------------------------------------------------------------- tiện ích

    private static double attr(LivingEntity e, RegistryObject<Attribute> attribute) {
        AttributeInstance instance = e.getAttribute(attribute.get());
        return instance == null ? 0 : instance.getValue();
    }

    /** Dùng hiệu ứng chủ động có hồi chiêu (giảm theo thuộc tính giảm hồi chiêu). */
    private static boolean ready(LivingEntity e, State s, String key, int cooldownTicks) {
        long now = now(e);
        if (now < s.ready.getOrDefault(key, 0L)) return false;
        double cdr = Math.min(0.8, attr(e, ModAttributes.COOLDOWN_REDUCTION));
        s.ready.put(key, now + Math.max(1, (long) (cooldownTicks * (1 - cdr))));
        s.lastAbility = now;
        return true;
    }

    /** Chu kỳ lặp, không tính hồi chiêu. */
    private static boolean due(LivingEntity e, State s, String key, int intervalTicks) {
        long now = now(e);
        if (now < s.periodic.getOrDefault(key, 0L)) return false;
        s.periodic.put(key, now + intervalTicks);
        return true;
    }

    private static void setMod(LivingEntity e, Attribute attribute, String key, double amount,
                               AttributeModifier.Operation op) {
        AttributeInstance instance = e.getAttribute(attribute);
        if (instance == null) return;
        UUID id = UUID.nameUUIDFromBytes(("tft_fx/" + key).getBytes(StandardCharsets.UTF_8));
        AttributeModifier old = instance.getModifier(id);
        if (amount == 0) {
            if (old != null) instance.removeModifier(id);
            return;
        }
        if (old != null && old.getAmount() == amount) return;
        if (old != null) instance.removeModifier(id);
        instance.addTransientModifier(new AttributeModifier(id, "tft_fx_" + key, amount, op));
    }

    private static List<LivingEntity> enemiesAround(LivingEntity owner, Entity center, double radius) {
        AABB box = center.getBoundingBox().inflate(radius);
        List<LivingEntity> out = new ArrayList<>();
        if (owner instanceof Player) {
            for (LivingEntity t : owner.level().getEntitiesOfClass(LivingEntity.class, box)) {
                if (t != owner && t.isAlive() && t instanceof Enemy && t.distanceTo(center) <= radius) out.add(t);
            }
        } else {
            for (Player p : owner.level().getEntitiesOfClass(Player.class, box)) {
                if (p.isAlive() && !p.isCreative() && !p.isSpectator() && p.distanceTo(center) <= radius) out.add(p);
            }
        }
        return out;
    }

    private static List<LivingEntity> enemies(LivingEntity e, double radius) {
        return enemiesAround(e, e, radius);
    }

    private static List<LivingEntity> allies(LivingEntity e, double radius) {
        AABB box = e.getBoundingBox().inflate(radius);
        List<LivingEntity> out = new ArrayList<>();
        if (e instanceof Player) {
            for (Player p : e.level().getEntitiesOfClass(Player.class, box)) {
                if (p != e && p.isAlive() && !p.isSpectator()) out.add(p);
            }
        } else {
            for (Mob m : e.level().getEntitiesOfClass(Mob.class, box, t -> t instanceof Enemy)) {
                if (m != e && m.isAlive()) out.add(m);
            }
        }
        return out;
    }

    private static double frac(LivingEntity e) {
        return e.getHealth() / Math.max(1f, e.getMaxHealth());
    }

    /** Sát thương phép từ hiệu ứng (tăng theo AP), chạy ở tick kế tiếp để tránh lồng sự kiện. */
    static void ability(LivingEntity source, LivingEntity target, double base) {
        double dmg = base * (1 + attr(source, ModAttributes.ABILITY_POWER));
        for (Gear g : gear(source)) {
            if (g.id().equals("ionic_spark") && source.distanceTo(target) < 6) dmg *= 1 + 0.15 * g.mult();
        }
        final float amount = (float) dmg;
        Timed.runLater(1, () -> {
            if (!target.isAlive()) return;
            target.invulnerableTime = 0;
            target.hurt(source.damageSources().indirectMagic(source, source), amount);
        });
    }

    private static void cleanse(LivingEntity e) {
        for (MobEffectInstance instance : new ArrayList<>(e.getActiveEffects())) {
            if (instance.getEffect().getCategory() == MobEffectCategory.HARMFUL) e.removeEffect(instance.getEffect());
        }
    }

    public static boolean isMelee(DamageSource source, LivingEntity attacker) {
        return source.getDirectEntity() == attacker
                && !source.is(DamageTypes.MAGIC)
                && !source.is(DamageTypes.INDIRECT_MAGIC)
                && !source.is(DamageTypes.THORNS);
    }

    // ---------------------------------------------------------------- giao tranh

    private static void markCombat(LivingEntity e) {
        State s = state(e);
        long now = now(e);
        boolean started = now - s.lastCombat > 200;
        s.lastCombat = now;
        s.justStarted = started;
        if (!started) return;
        for (Gear g : gear(e)) {
            final double m = g.mult();
            switch (g.id()) {
                case "quicksilver" -> {
                    if (ready(e, s, "quicksilver", 900)) {
                        s.quicksilverUntil = now + (long) (160 * m);
                        cleanse(e);
                    }
                }
                case "zekes_bleak_herald" -> {
                    for (LivingEntity t : enemies(e, 5)) {
                        t.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, (int) (160 * m), 1));
                    }
                }
                default -> { }
            }
        }
    }

    /** Sát thương nhận vào: trả về lượng sau chỉnh, 0 nghĩa là hủy đòn đánh. */
    public static float incoming(LivingEntity victim, DamageSource source, float amount) {
        State s = state(victim);
        long now = now(victim);
        if (now < s.immuneUntil) return 0;

        markCombat(victim);
        s.lastHurt = now;
        float hpAfter = (victim.getHealth() - amount) / Math.max(1f, victim.getMaxHealth());

        for (Gear g : gear(victim)) {
            final double m = g.mult();
            switch (g.id()) {
                case "edge_of_night" -> {
                    if (hpAfter < 0.6 && ready(victim, s, "edge_of_night", 600)) {
                        s.immuneUntil = now + (long) (30 * m);
                        return 0;
                    }
                }
                case "diamond_hands" -> {
                    if (hpAfter < 0.5 && ready(victim, s, "diamond_hands", 2400)) {
                        s.immuneUntil = now + 30;
                        if (victim instanceof Player p) TftData.addCoins(p, 5);
                        return 0;
                    }
                }
                case "steadfast_heart" -> {
                    if (frac(victim) > 0.5) amount *= (float) (1 - 0.08 * m);
                }
                case "steraks_gage" -> {
                    if (hpAfter < 0.5 && ready(victim, s, "steraks_gage", 800)) {
                        victim.setAbsorptionAmount(victim.getAbsorptionAmount() + (float) (6 * m));
                        s.damageBuffUntil = now + 160;
                        s.damageBuffPct = 0.10 * m;
                    }
                }
                case "bloodthirster" -> {
                    if (hpAfter < 0.3 && ready(victim, s, "bloodthirster", 1200)) {
                        victim.setAbsorptionAmount(victim.getAbsorptionAmount() + (float) (4 * m));
                    }
                }
                case "protectors_vow" -> {
                    if (hpAfter < 0.4 && ready(victim, s, "protectors_vow", 1200)) {
                        victim.setAbsorptionAmount(victim.getAbsorptionAmount() + (float) (6 * m));
                        s.protectorUntil = now + (long) (120 * m);
                        s.protectorArmor = 3 * m;
                    }
                }
                case "deaths_defiance" -> {
                    s.pending += amount * 0.5f;
                    amount *= 0.5f;
                    s.pendingTicks = 80;
                }
                default -> { }
            }
        }
        return amount;
    }

    /** Sát thương gây ra bằng đòn đánh trực tiếp: nhân các hệ số tăng sát thương. */
    public static float outgoing(LivingEntity attacker, LivingEntity victim, DamageSource source, float amount) {
        State s = state(attacker);
        long now = now(attacker);
        markCombat(attacker);
        final boolean started = s.justStarted;
        s.lastAttack = now;

        double mul = 1.0;
        double armorFactor = 1.0;
        if (now < s.damageBuffUntil) mul += s.damageBuffPct;
        double dist = attacker.distanceTo(victim);

        for (Gear g : gear(attacker)) {
            final double m = g.mult();
            switch (g.id()) {
                case "deathblade" -> mul += 0.15 * m;
                case "giant_slayer" -> {
                    if (victim.getMaxHealth() >= 40) mul += 0.25 * m;
                }
                case "evenshroud" -> {
                    if (dist < 6) mul += 0.10 * m;
                }
                case "titans_resolve" -> mul += 0.01 * s.titan * m;
                case "krakens_fury" -> mul += 0.02 * s.kraken * m;
                case "adaptive_helm" -> {
                    if (!s.adaptiveNear) mul += 0.10 * m;
                }
                case "red_buff" -> {
                    if (victim.isOnFire()) mul += 0.10 * m;
                }
                case "hand_of_justice" -> {
                    if (now < s.handUntil && s.handMode == 0) mul += 0.20 * m;
                }
                case "deathfire_grasp" -> {
                    if (started) {
                        ability(attacker, victim, Math.min(15.0, victim.getMaxHealth() * 0.2));
                        s.deathfireUntil = now + 200;
                        s.deathfireTarget = victim.getUUID();
                    }
                    if (now < s.deathfireUntil) {
                        mul += victim.getUUID().equals(s.deathfireTarget) ? 0.35 : 0.25;
                    }
                }
                case "void_staff" -> {
                    double r = Math.min(20, victim.getArmorValue()) / 25.0;
                    if (r > 0 && r < 1) armorFactor *= (1 - r * (1 - 0.2 * m)) / (1 - r);
                }
                default -> { }
            }
        }
        return (float) (amount * mul * armorFactor);
    }

    public static double critBonus(LivingEntity attacker) {
        double bonus = 0;
        for (Gear g : gear(attacker)) {
            if (g.id().equals("infinity_edge")) bonus += 0.40 * g.mult();
            if (g.id().equals("jeweled_gauntlet")) bonus += 0.25 * g.mult();
        }
        return bonus;
    }

    public static boolean consumeGuaranteedCrit(LivingEntity attacker) {
        State s = state(attacker);
        if (s.guaranteedCrits > 0) {
            s.guaranteedCrits--;
            return true;
        }
        return false;
    }

    public static void onCrit(LivingEntity attacker, LivingEntity victim) {
        for (Gear g : gear(attacker)) {
            if (g.id().equals("last_whisper")) {
                setMod(victim, Attributes.ARMOR, "shred", -0.2 * g.mult(), AttributeModifier.Operation.MULTIPLY_TOTAL);
                Timed.runLater(100, () -> setMod(victim, Attributes.ARMOR, "shred", 0,
                        AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        }
    }

    /** Sau khi sát thương đã tính xong (dealt là lượng thật sự mất). */
    public static void afterDamage(LivingEntity victim, DamageSource source, float dealt) {
        if (dealt <= 0) return;
        long now = now(victim);
        LivingEntity attacker = source.getEntity() instanceof LivingEntity a ? a : null;
        boolean melee = attacker != null && isMelee(source, attacker);

        // ----- phía người bị đánh -----
        State vs = state(victim);
        for (Gear g : gear(victim)) {
            final double m = g.mult();
            switch (g.id()) {
                case "titans_resolve" -> vs.titan = Math.min(20, vs.titan + 1);
                case "bramble_vest" -> {
                    if (melee) {
                        final LivingEntity target = attacker;
                        final float reflected = (float) (dealt * 0.25 * m);
                        Timed.runLater(1, () -> target.hurt(victim.damageSources().thorns(victim), reflected));
                    }
                }
                case "eternal_winter" -> {
                    if (melee) {
                        attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 0));
                        vs.winterHits++;
                        if (vs.winterHits >= 7 && ready(victim, vs, "eternal_winter", 300)) {
                            vs.winterHits = 0;
                            attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 6));
                        }
                    }
                }
                default -> { }
            }
        }

        // ----- phía người đánh -----
        if (!melee) return;
        State as = state(attacker);
        State target = state(victim);
        for (Gear g : gear(attacker)) {
            final double m = g.mult();
            switch (g.id()) {
                case "bloodthirster" -> attacker.heal((float) (dealt * 0.15 * m));
                case "hand_of_justice" -> {
                    if (now < as.handUntil && as.handMode == 1) attacker.heal((float) (dealt * 0.20 * m));
                }
                case "spear_of_shojin" -> as.ready.replaceAll((k, v) -> v > now ? Math.max(now, v - 10) : v);
                case "morellonomicon" -> {
                    victim.setSecondsOnFire((int) (4 * m));
                    target.healCutUntil = now + 80;
                    target.healCutPct = 0.33;
                }
                case "red_buff" -> {
                    victim.setSecondsOnFire((int) (3 * m));
                    target.healCutUntil = now + 60;
                    target.healCutPct = 0.20;
                }
                case "strikers_flail" -> {
                    as.flailHits++;
                    if (as.flailHits % 5 == 0) {
                        for (LivingEntity t : enemiesAround(attacker, victim, 2)) ability(attacker, t, 3 * m);
                    }
                }
                case "statikk_shiv" -> {
                    as.shivHits++;
                    if (as.shivHits % 3 == 0) {
                        int count = 0;
                        for (LivingEntity t : enemiesAround(attacker, victim, 6)) {
                            if (count++ >= 4) break;
                            ability(attacker, t, 3 * m);
                        }
                    }
                }
                case "wits_end" -> {
                    ability(attacker, victim, 2);
                    attacker.heal((float) (2 * 0.3 * (1 + attr(attacker, ModAttributes.ABILITY_POWER))));
                }
                case "guinsoos_rageblade" -> as.guinsoo = Math.min(20, as.guinsoo + 1);
                case "krakens_fury" -> as.kraken = Math.min(15, as.kraken + 1);
                default -> { }
            }
        }
    }

    public static void onKill(LivingEntity killer, LivingEntity victim) {
        State s = state(killer);
        long now = now(killer);
        for (Gear g : gear(killer)) {
            switch (g.id()) {
                case "prowlers_claw" -> {
                    cleanse(killer);
                    s.guaranteedCrits = 2;
                    LivingEntity far = null;
                    for (LivingEntity t : enemies(killer, 8)) {
                        if (t != victim && (far == null || t.distanceTo(killer) > far.distanceTo(killer))) far = t;
                    }
                    if (far != null) {
                        Vec3 dir = far.position().subtract(killer.position()).normalize().scale(1.2);
                        killer.setDeltaMovement(dir.x, 0.25, dir.z);
                        killer.hurtMarked = true;
                    }
                }
                case "rapid_firecannon" -> s.rfKills = Math.min(6, s.rfKills + 1);
                case "blue_buff" -> s.ready.replaceAll((k, v) -> v > now ? now + (v - now) / 2 : v);
                default -> { }
            }
        }
    }

    public static float onHeal(LivingEntity e, float amount) {
        State s = state(e);
        long now = now(e);
        boolean mittens = false;
        for (Gear g : gear(e)) {
            if (g.id().equals("spirit_visage")) amount *= (float) (1 + 0.25 * g.mult());
            if (g.id().equals("mittens")) mittens = true;
        }
        if (!mittens && now < s.healCutUntil) amount *= (float) (1 - s.healCutPct);
        return amount;
    }

    public static boolean blocksEffect(LivingEntity e, MobEffectInstance instance) {
        State s = state(e);
        MobEffect effect = instance.getEffect();
        if (now(e) < s.quicksilverUntil && effect.getCategory() == MobEffectCategory.HARMFUL) return true;
        for (Gear g : gear(e)) {
            if (g.id().equals("mittens") && effect == MobEffects.MOVEMENT_SLOWDOWN) return true;
        }
        return false;
    }

    // ---------------------------------------------------------------- mỗi 10 tick

    public static void tick(LivingEntity e) {
        long now = now(e);
        State s = state(e);
        List<Gear> gear = gear(e);

        double dmgAdd = 0, apAdd = 0, apMul = 0, armorAdd = 0, armorMul = 0, mrAdd = 0, hpMul = 0, hpAdd = 0,
                asAdd = 0, asMul = 0, speedMul = 0, critAdd = 0, reach = 0;

        if (now - s.lastCombat > 160) {
            s.titan = 0;
            s.archangel = 0;
        }
        if (now - s.lastCombat > 200) s.rfKills = 0;
        if (now - s.lastAttack > 100) {
            s.guinsoo = 0;
            s.kraken = 0;
        }
        if (now < s.protectorUntil) armorAdd += s.protectorArmor;
        if (now < s.thiefUntil) {
            double t = s.thiefMult;
            switch (s.thiefType) {
                case 0 -> dmgAdd += 2 * t;
                case 1 -> armorAdd += 3 * t;
                case 2 -> hpAdd += 4 * t;
                case 3 -> asAdd += 0.3 * t;
                case 4 -> mrAdd += 0.1 * t;
                default -> critAdd += 0.1 * t;
            }
        }
        s.adaptiveNear = false;

        for (Gear g : gear) {
            final double m = g.mult();
            switch (g.id()) {
                case "titans_resolve" -> armorAdd += 0.1 * s.titan * m;
                case "guinsoos_rageblade" -> asMul += 0.04 * s.guinsoo * m;
                case "archangels_staff" -> {
                    if (now - s.lastCombat < 100 && due(e, s, "archangel", 100)) s.archangel = Math.min(10, s.archangel + 1);
                    apAdd += 0.02 * s.archangel * m;
                }
                case "rabadons_deathcap" -> apMul += 0.25 * m;
                case "warmogs_armor" -> {
                    hpMul += 0.2 * m;
                    if (now - s.lastHurt >= 100 && due(e, s, "warmogs_armor", 20)) e.heal((float) (0.5 * m));
                }
                case "gargoyle_stoneplate" -> {
                    int n = Math.min(5, enemies(e, 8).size());
                    armorAdd += n * m;
                    mrAdd += 0.03 * n * m;
                }
                case "nashors_tooth" -> {
                    if (now - s.lastAbility < 80) asAdd += 0.3 * m;
                }
                case "adaptive_helm" -> {
                    if (!enemies(e, 3).isEmpty()) {
                        s.adaptiveNear = true;
                        armorMul += 0.1 * m;
                        mrAdd += 0.1 * m;
                    }
                }
                case "mittens" -> {
                    speedMul += 0.15;
                    if (e.isOnFire()) e.clearFire();
                }
                case "rapid_firecannon" -> reach += 1.0 + Math.min(3.0, 0.5 * s.rfKills);
                case "sunfire_cape" -> {
                    if (due(e, s, "sunfire_cape", 40)) {
                        for (LivingEntity t : enemies(e, 3)) ability(e, t, 1.0 * m);
                    }
                }
                case "crownguard" -> {
                    if (now - s.lastHurt >= 200 && due(e, s, "crownguard", 200)) {
                        e.setAbsorptionAmount(Math.max(e.getAbsorptionAmount(), (float) (4 * m)));
                    }
                }
                case "spirit_visage" -> {
                    if (due(e, s, "spirit_visage", 20)) e.heal((float) (0.3 * m));
                }
                case "dragons_claw" -> {
                    if (due(e, s, "dragons_claw", 40)) {
                        int n = Math.min(4, enemies(e, 8).size());
                        if (n > 0) e.heal((float) (e.getMaxHealth() * 0.01 * n * m));
                    }
                }
                case "lightshield_crest" -> {
                    if (due(e, s, "lightshield_crest", 60)) {
                        LivingEntity best = e;
                        double bestFrac = frac(e);
                        for (LivingEntity a : allies(e, 12)) {
                            double f = frac(a);
                            if (f < bestFrac) {
                                best = a;
                                bestFrac = f;
                            }
                        }
                        best.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 0, true, false));
                    }
                }
                case "aegis_of_dawn" -> {
                    if (due(e, s, "aegis_of_dawn", 50)) {
                        for (LivingEntity t : enemies(e, 3)) {
                            setMod(t, Attributes.ARMOR, "aegis_shred", -3, AttributeModifier.Operation.ADDITION);
                            Timed.runLater(50, () -> setMod(t, Attributes.ARMOR, "aegis_shred", 0,
                                    AttributeModifier.Operation.ADDITION));
                        }
                        e.heal((float) (1 + 0.1 * e.getArmorValue()));
                    }
                }
                case "hand_of_justice" -> {
                    if (due(e, s, "hand_of_justice", 400)) {
                        s.handMode = 1 - s.handMode;
                        s.handUntil = now + (long) (200 * m);
                    }
                }
                case "thiefs_gloves" -> {
                    if (due(e, s, "thiefs_gloves", 600)) {
                        s.thiefType = e.getRandom().nextInt(6);
                        s.thiefUntil = now + 300;
                        s.thiefMult = m;
                    }
                }
                default -> { }
            }
        }

        // Sát thương bị hoãn của Death's Defiance, trả dần và không gây chết
        if (s.pendingTicks > 0 && due(e, s, "pending", 20)) {
            double seconds = Math.max(1, s.pendingTicks / 20.0);
            float portion = (float) (s.pending / seconds);
            s.pending -= portion;
            s.pendingTicks -= 20;
            e.setHealth(Math.max(1f, e.getHealth() - portion));
            if (s.pendingTicks <= 0) s.pending = 0;
        }

        AttributeModifier.Operation add = AttributeModifier.Operation.ADDITION;
        AttributeModifier.Operation mulBase = AttributeModifier.Operation.MULTIPLY_BASE;
        AttributeModifier.Operation mulTotal = AttributeModifier.Operation.MULTIPLY_TOTAL;
        setMod(e, Attributes.ATTACK_DAMAGE, "dmg", dmgAdd, add);
        setMod(e, ModAttributes.ABILITY_POWER.get(), "ap_add", apAdd, add);
        setMod(e, ModAttributes.ABILITY_POWER.get(), "ap_mul", apMul, mulTotal);
        setMod(e, Attributes.ARMOR, "armor_add", armorAdd, add);
        setMod(e, Attributes.ARMOR, "armor_mul", armorMul, mulTotal);
        setMod(e, ModAttributes.MAGIC_RESISTANCE.get(), "mr_add", mrAdd, add);
        setMod(e, Attributes.MAX_HEALTH, "hp_mul", hpMul, mulBase);
        setMod(e, Attributes.MAX_HEALTH, "hp_add", hpAdd, add);
        setMod(e, Attributes.ATTACK_SPEED, "as_add", asAdd, add);
        setMod(e, Attributes.ATTACK_SPEED, "as_mul", asMul, mulTotal);
        setMod(e, Attributes.MOVEMENT_SPEED, "speed", speedMul, mulBase);
        setMod(e, ModAttributes.CRIT_CHANCE.get(), "crit_add", critAdd, add);
        setMod(e, ForgeMod.ENTITY_REACH.get(), "reach", reach, add);
        if (e.getHealth() > e.getMaxHealth()) e.setHealth(e.getMaxHealth());
    }
}
