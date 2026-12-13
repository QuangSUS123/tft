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
 * Bàn rèn: đồ hoàn chỉnh (ô 2) + Radiant Essence (ô 3) -> đồ ánh sáng.
 * Đồ ra có nhãn "chờ xác nhận"; khi vào túi người chơi sẽ tung 50%:
 * thành công thì giữ đồ ánh sáng, thất bại thì đồ bị phá hủy.
 */
public class RadiantRecipe implements SmithingRecipe {
    public static final String PENDING_TAG = "TftPending";
    public static final float SUCCESS_CHANCE = 0.5f;

    private final ResourceLocation id;

    public RadiantRecipe(ResourceLocation id) {
        this.id = id;
    }

    private static String idOf(ItemStack stack) {
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return key != null && key.getNamespace().equals(TftMod.MODID) ? key.getPath() : "";
    }

    @Override
    public boolean isTemplateIngredient(ItemStack stack) {
        return stack.isEmpty();
    }

    @Override
    public boolean isBaseIngredient(ItemStack stack) {
        return ModItems.RADIANT.containsKey(idOf(stack));
    }

    @Override
    public boolean isAdditionIngredient(ItemStack stack) {
        return stack.is(ModItems.RADIANT_ESSENCE.get());
    }

    @Override
    public boolean matches(Container container, Level level) {
        return container.getItem(0).isEmpty()
                && isBaseIngredient(container.getItem(1))
                && isAdditionIngredient(container.getItem(2));
    }

    @Override
    public ItemStack assemble(Container container, RegistryAccess access) {
        RegistryObject<Item> radiant = ModItems.RADIANT.get(idOf(container.getItem(1)));
        if (radiant == null) return ItemStack.EMPTY;
        ItemStack out = new ItemStack(radiant.get());
        out.getOrCreateTag().putBoolean(PENDING_TAG, true);
        return out;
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
        return ModRecipes.RADIANT.get();
    }

    public static class Serializer implements RecipeSerializer<RadiantRecipe> {
        @Override
        public RadiantRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new RadiantRecipe(id);
        }

        @Override
        public RadiantRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            return new RadiantRecipe(id);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, RadiantRecipe recipe) {
        }
    }
}
