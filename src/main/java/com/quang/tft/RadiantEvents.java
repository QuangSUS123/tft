package com.quang.tft;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Tung 50% cho đồ ánh sáng vừa lấy ra từ bàn rèn. */
@Mod.EventBusSubscriber(modid = TftMod.MODID)
public class RadiantEvents {
    private static boolean isPending(ItemStack stack) {
        return !stack.isEmpty() && stack.hasTag() && stack.getTag().getBoolean(RadiantRecipe.PENDING_TAG);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;

        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!isPending(stack)) continue;
            if (roll(player, stack)) {
                stack.removeTagKey(RadiantRecipe.PENDING_TAG);
            } else {
                inventory.setItem(i, ItemStack.EMPTY);
            }
        }

        // Đồ đang cầm trên con trỏ chuột (khi bấm lấy từ bàn rèn)
        ItemStack carried = player.containerMenu.getCarried();
        if (isPending(carried)) {
            if (roll(player, carried)) {
                carried.removeTagKey(RadiantRecipe.PENDING_TAG);
            } else {
                player.containerMenu.setCarried(ItemStack.EMPTY);
            }
        }
    }

    /** true nếu thành công; gửi thông báo cho người chơi. */
    private static boolean roll(ServerPlayer player, ItemStack stack) {
        boolean success = player.getRandom().nextFloat() < RadiantRecipe.SUCCESS_CHANCE;
        Component name = stack.getHoverName();
        if (success) {
            player.sendSystemMessage(Component.literal("Nâng cấp thành công: ").append(name));
        } else {
            player.sendSystemMessage(Component.literal("Nâng cấp thất bại! Đã mất: ").append(name));
        }
        return success;
    }
}
