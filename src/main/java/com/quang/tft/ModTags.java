package com.quang.tft;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public class ModTags {
    /** Thực thể được mang trang bị dù không phải quái thù địch (ví dụ boss của mod khác). */
    public static final TagKey<EntityType<?>> GEAR_WEARERS =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(TftMod.MODID, "gear_wearers"));
}
