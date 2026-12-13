package com.quang.tft;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, TftMod.MODID);

    public static final RegistryObject<RecipeSerializer<CombineRecipe>> COMBINE =
            SERIALIZERS.register("combine", CombineRecipe.Serializer::new);

    public static final RegistryObject<RecipeSerializer<RadiantRecipe>> RADIANT =
            SERIALIZERS.register("radiant_upgrade", RadiantRecipe.Serializer::new);
}
