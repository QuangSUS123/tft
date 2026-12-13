package com.quang.tft;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TftMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEvents {
    /** Gắn 4 thuộc tính tự tạo cho mọi sinh vật (người chơi và quái đều dùng được). */
    @SubscribeEvent
    public static void addAttributes(EntityAttributeModificationEvent event) {
        for (EntityType<? extends LivingEntity> type : event.getTypes()) {
            add(event, type, ModAttributes.ABILITY_POWER.get());
            add(event, type, ModAttributes.COOLDOWN_REDUCTION.get());
            add(event, type, ModAttributes.MAGIC_RESISTANCE.get());
            add(event, type, ModAttributes.CRIT_CHANCE.get());
        }
    }

    private static void add(EntityAttributeModificationEvent event,
                            EntityType<? extends LivingEntity> type, Attribute attribute) {
        if (!event.has(type, attribute)) event.add(type, attribute);
    }
}
