package com.quang.tft;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TftMod.MODID)
public class CombatEvents {
    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide) return;
        DamageSource source = event.getSource();

        // Hiệu ứng phía người bị đánh (có thể hủy đòn đánh)
        float amount = GearEffects.incoming(victim, source, event.getAmount());
        if (amount <= 0) {
            event.setCanceled(true);
            return;
        }

        // Phía người đánh: tăng sát thương theo trang bị, rồi chí mạng
        if (source.getEntity() instanceof LivingEntity attacker && GearEffects.isMelee(source, attacker)) {
            amount = GearEffects.outgoing(attacker, victim, source, amount);
            AttributeInstance crit = attacker.getAttribute(ModAttributes.CRIT_CHANCE.get());
            boolean guaranteed = GearEffects.consumeGuaranteedCrit(attacker);
            if (guaranteed || (crit != null && attacker.getRandom().nextDouble() < crit.getValue())) {
                amount *= (float) (1.5 + GearEffects.critBonus(attacker));
                GearEffects.onCrit(attacker, victim);
            }
        }

        // Kháng phép: phép, thuốc, nổ, tên bắn
        AttributeInstance mr = victim.getAttribute(ModAttributes.MAGIC_RESISTANCE.get());
        if (mr != null && isMagic(source)) {
            amount *= (float) (1.0 - mr.getValue());
        }
        event.setAmount(amount);
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent event) {
        if (event.getEntity().level().isClientSide) return;
        GearEffects.afterDamage(event.getEntity(), event.getSource(), event.getAmount());
    }

    @SubscribeEvent
    public static void onHeal(LivingHealEvent event) {
        if (event.getEntity().level().isClientSide) return;
        event.setAmount(GearEffects.onHeal(event.getEntity(), event.getAmount()));
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide) return;
        if (event.getSource().getEntity() instanceof LivingEntity killer) {
            GearEffects.onKill(killer, victim);
        }
        GearEffects.forget(victim);
    }

    @SubscribeEvent
    public static void onLeave(EntityLeaveLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof LivingEntity living
                && !(living instanceof net.minecraft.world.entity.player.Player)) {
            GearEffects.forget(living);
        }
    }

    @SubscribeEvent
    public static void onEffect(MobEffectEvent.Applicable event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) return;
        if (GearEffects.blocksEffect(entity, event.getEffectInstance())) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void onTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide || entity.tickCount % 10 != 0) return;
        if (GearEffects.relevant(entity)) GearEffects.tick(entity);
    }

    private static boolean isMagic(DamageSource source) {
        return source.is(DamageTypes.MAGIC)
                || source.is(DamageTypes.INDIRECT_MAGIC)
                || source.is(DamageTypeTags.IS_EXPLOSION)
                || source.is(DamageTypeTags.IS_PROJECTILE);
    }
}
