package com.quang.tft;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TftMod.MODID)
public class CombatEvents {
    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        DamageSource source = event.getSource();
        LivingEntity victim = event.getEntity();
        float amount = event.getAmount();

        // Chí mạng: chỉ tính đòn cận chiến trực tiếp, nhân 1,5 sát thương
        if (source.getEntity() instanceof LivingEntity attacker
                && source.getDirectEntity() == attacker) {
            AttributeInstance crit = attacker.getAttribute(ModAttributes.CRIT_CHANCE.get());
            if (crit != null && attacker.getRandom().nextDouble() < crit.getValue()) {
                amount *= 1.5f;
            }
        }

        // Kháng phép: phép, thuốc, nổ, tên bắn
        AttributeInstance mr = victim.getAttribute(ModAttributes.MAGIC_RESISTANCE.get());
        if (mr != null && isMagic(source)) {
            amount *= (float) (1.0 - mr.getValue());
        }

        event.setAmount(amount);
    }

    private static boolean isMagic(DamageSource source) {
        return source.is(DamageTypes.MAGIC)
                || source.is(DamageTypes.INDIRECT_MAGIC)
                || source.is(DamageTypeTags.IS_EXPLOSION)
                || source.is(DamageTypeTags.IS_PROJECTILE);
    }
}
