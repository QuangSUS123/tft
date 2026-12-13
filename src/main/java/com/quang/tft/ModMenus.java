package com.quang.tft;

import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, TftMod.MODID);

    public static final RegistryObject<MenuType<ShopMenu>> SHOP = MENUS.register("shop",
            () -> IForgeMenuType.create((id, inv, data) -> new ShopMenu(id, inv)));
}
