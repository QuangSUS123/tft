package com.quang.tft;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TftMod.MODID);

    public static final RegistryObject<CreativeModeTab> TFT = TABS.register("tft",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.tft"))
                    .icon(() -> new ItemStack(ModItems.BF_SWORD.get()))
                    .displayItems((params, output) ->
                            ModItems.ITEMS.getEntries().forEach(item -> output.accept(item.get())))
                    .build());
}
