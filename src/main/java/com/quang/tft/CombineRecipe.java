package com.quang.tft;

import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Công thức bàn rèn: 2 mảnh gốc (ô 2 và ô 3) -> đồ hoàn chỉnh.
 * Ô mẫu (template) phải để trống.
 */
public class CombineRecipe implements SmithingRecipe {
    private final ResourceLocation id;

    public CombineRecipe(ResourceLocation id) {
        this.id = id;
    }

    private static String idOf(ItemStack stack) {
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return key != null && key.getNamespace().equals(TftMod.MODID) ? key.getPath() : "";
    }

    private static RegistryObject<Item> result(Container c) {
        ItemStack base = c.getItem(1);
        ItemStack addition = c.getItem(2);
        if (base.isEmpty() || addition.isEmpty()) return null;
        return ModItems.COMBINATIONS.get(ModItems.key(idOf(base), idOf(addition)));
    }

    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return stack.isEmpty();
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        return ModItems.isComponent(idOf(stack));
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return ModItems.isComponent(idOf(stack));
    }

    @Override
    public boolean matches(Container container, Level level) {
        return container.getItem(0).isEmpty() && result(container) != null;
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess access) {
        RegistryObject<Item> r = result(container);
        return r == null ? ItemStack.EMPTY : new ItemStack(r.get());
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(RegistryAccess access) {
        return ItemStack.EMPTY;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.COMBINE.get();
    }

    public static class Serializer implements RecipeSerializer<CombineRecipe> {
        @Override
        public CombineRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new CombineRecipe(id);
        }

        @Override
        public CombineRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            return new CombineRecipe(id);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, CombineRecipe recipe) {
        }
    }
}
