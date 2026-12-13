package com.quang.tft;

import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TftMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModEvents {
    @SubscribeEvent
    public static void addAttributes(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, ModAttributes.ABILITY_POWER.get());
        event.add(EntityType.PLAYER, ModAttributes.COOLDOWN_REDUCTION.get());
        event.add(EntityType.PLAYER, ModAttributes.MAGIC_RESISTANCE.get());
        event.add(EntityType.PLAYER, ModAttributes.CRIT_CHANCE.get());
    }
}
