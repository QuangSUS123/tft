package com.quang.tft;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.RegistryObject;

public class ShopMenu extends AbstractContainerMenu {
    // Giá (sửa tại đây)
    public static final int PRICE_CHEST = 40;
    public static final int PRICE_ESSENCE = 300;

    // Mã nút bấm gửi từ màn hình lên server
    public static final int BTN_CHEST = 1;
    public static final int BTN_ESSENCE = 3;
    public static final int BTN_CANCEL = 99;
    public static final int BTN_QUEST_BASE = 10;

    private final Player player;
    // Gói tin đồng bộ chỉ chứa số 16 bit nên coin được tách làm 2 phần
    private final DataSlot coinsLow = DataSlot.standalone();
    private final DataSlot coinsHigh = DataSlot.standalone();
    private final DataSlot quest = DataSlot.standalone();
    private final DataSlot progress = DataSlot.standalone();

    public ShopMenu(int id, Inventory inventory) {
        super(ModMenus.SHOP.get(), id);
        this.player = inventory.player;
        addDataSlot(coinsLow);
        addDataSlot(coinsHigh);
        addDataSlot(quest);
        addDataSlot(progress);
        refresh();
    }

    private void refresh() {
        if (player.level().isClientSide) return;
        int coins = TftData.getCoins(player);
        coinsLow.set(coins & 0xFFFF);
        coinsHigh.set(coins >>> 16);
        quest.set(TftData.getQuest(player));
        progress.set(TftData.getProgress(player));
    }

    public int coins() {
        return ((coinsHigh.get() & 0xFFFF) << 16) | (coinsLow.get() & 0xFFFF);
    }

    public int questId() {
        return quest.get();
    }

    public int progress() {
        return progress.get();
    }

    @Override
    public void broadcastChanges() {
        refresh();
        super.broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!(player instanceof ServerPlayer sp)) return false;
        if (id == BTN_CHEST) {
            buyRandomComponent(sp);
        } else if (id == BTN_ESSENCE) {
            buyEssence(sp);
        } else if (id == BTN_CANCEL) {
            Quests.cancel(sp);
        } else if (id >= BTN_QUEST_BASE && id < BTN_QUEST_BASE + Quests.ALL.size()) {
            Quests.start(sp, id - BTN_QUEST_BASE);
        }
        refresh();
        return true;
    }

    private void buyRandomComponent(ServerPlayer sp) {
        if (!TftData.spend(sp, PRICE_CHEST)) {
            sp.sendSystemMessage(Component.literal("Không đủ coin!"));
            return;
        }
        RegistryObject<Item> pick = ModItems.COMPONENTS.get(sp.getRandom().nextInt(ModItems.COMPONENTS.size()));
        give(sp, new ItemStack(pick.get()));
    }

    private void buyEssence(ServerPlayer sp) {
        if (!TftData.spend(sp, PRICE_ESSENCE)) {
            sp.sendSystemMessage(Component.literal("Không đủ coin!"));
            return;
        }
        give(sp, new ItemStack(ModItems.RADIANT_ESSENCE.get()));
    }

    private void give(ServerPlayer sp, ItemStack stack) {
        sp.sendSystemMessage(Component.literal("Bạn nhận được: ").append(stack.getHoverName()));
        if (!sp.getInventory().add(stack)) {
            sp.drop(stack, false);
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
