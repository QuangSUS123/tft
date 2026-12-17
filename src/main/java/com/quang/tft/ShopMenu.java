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
    public static final int PRICE_ESSENCE = 500;
    public static final int PRICE_ORNN = 300;

    // Mã nút bấm gửi từ màn hình lên server
    public static final int BTN_CHEST = 1;
    public static final int BTN_ORNN = 2;
    public static final int BTN_ESSENCE = 3;
    public static final int BTN_QUEST_BASE = 10; // 10 đến 14 là 5 ô quest
    public static final int BTN_UPGRADE = 50;
    public static final int BTN_RESET = 51;
    public static final int BTN_CLAIM = 98;
    public static final int BTN_CANCEL = 99;

    private final Player player;
    // Gói tin đồng bộ chỉ chứa số 16 bit nên coin được tách làm 2 phần
    private final DataSlot coinsLow = DataSlot.standalone();
    private final DataSlot coinsHigh = DataSlot.standalone();
    private final DataSlot level = DataSlot.standalone();
    private final DataSlot doneMask = DataSlot.standalone();
    private final DataSlot active = DataSlot.standalone();
    private final DataSlot progress = DataSlot.standalone();
    private final DataSlot cooldown = DataSlot.standalone();
    private final DataSlot[] templates = new DataSlot[QuestBoardData.SLOTS];

    public ShopMenu(int id, Inventory inventory) {
        super(ModMenus.SHOP.get(), id);
        this.player = inventory.player;
        addDataSlot(coinsLow);
        addDataSlot(coinsHigh);
        addDataSlot(level);
        addDataSlot(doneMask);
        addDataSlot(active);
        addDataSlot(progress);
        addDataSlot(cooldown);
        for (int i = 0; i < templates.length; i++) {
            templates[i] = DataSlot.standalone();
            addDataSlot(templates[i]);
        }
        active.set(-1);
        refresh();
    }

    private void refresh() {
        if (!(player instanceof ServerPlayer sp)) return;
        Quests.validate(sp);
        QuestBoardData board = QuestBoardData.get(sp.server);
        int coins = TftData.getCoins(sp);
        coinsLow.set(coins & 0xFFFF);
        coinsHigh.set(coins >>> 16);
        level.set(board.level);
        int mask = 0;
        for (int i = 0; i < templates.length; i++) {
            templates[i].set(board.templates[i]);
            if (board.done[i]) mask |= 1 << i;
        }
        doneMask.set(mask);
        active.set(TftData.getQuest(sp));
        progress.set(TftData.getProgress(sp));
        long remain = TftData.getCooldownUntil(sp) - sp.server.overworld().getGameTime();
        cooldown.set((int) Math.max(0, (remain + 19) / 20));
    }

    // ----- Dữ liệu cho màn hình -----
    public int coins() {
        return ((coinsHigh.get() & 0xFFFF) << 16) | (coinsLow.get() & 0xFFFF);
    }

    public int level() {
        return Math.max(1, level.get());
    }

    public int template(int slot) {
        return templates[slot].get();
    }

    public boolean isDone(int slot) {
        return (doneMask.get() & (1 << slot)) != 0;
    }

    public int activeSlot() {
        return active.get();
    }

    public int progress() {
        return progress.get();
    }

    public int cooldownSeconds() {
        return cooldown.get();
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
        } else if (id == BTN_ORNN) {
            buyOrnn(sp);
        } else if (id == BTN_ESSENCE) {
            buyEssence(sp);
        } else if (id == BTN_UPGRADE) {
            upgradeNpc(sp);
        } else if (id == BTN_RESET) {
            resetBoard(sp);
        } else if (id == BTN_CLAIM) {
            Quests.claim(sp);
        } else if (id == BTN_CANCEL) {
            Quests.cancel(sp);
        } else if (id >= BTN_QUEST_BASE && id < BTN_QUEST_BASE + QuestBoardData.SLOTS) {
            Quests.start(sp, id - BTN_QUEST_BASE);
        }
        refresh();
        return true;
    }

    private void upgradeNpc(ServerPlayer sp) {
        QuestBoardData board = QuestBoardData.get(sp.server);
        int cost = Quests.upgradeCost(board.level);
        if (cost < 0) {
            sp.sendSystemMessage(Component.literal("NPC đã đạt cấp tối đa."));
            return;
        }
        if (!TftData.spend(sp, cost)) {
            sp.sendSystemMessage(Component.literal("Không đủ coin! Cần " + cost + " coin."));
            return;
        }
        board.level++;
        board.regenerate();
        sp.server.getPlayerList().broadcastSystemMessage(Component.literal(
                sp.getName().getString() + " đã nâng cấp NPC lên cấp " + board.level
                        + "! Bảng quest được làm mới."), false);
    }

    private void resetBoard(ServerPlayer sp) {
        QuestBoardData board = QuestBoardData.get(sp.server);
        int cost = Quests.resetCost(board.level);
        if (!TftData.spend(sp, cost)) {
            sp.sendSystemMessage(Component.literal("Không đủ coin! Cần " + cost + " coin."));
            return;
        }
        board.regenerate();
        sp.server.getPlayerList().broadcastSystemMessage(Component.literal(
                sp.getName().getString() + " đã làm mới bảng quest."), false);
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
        if (QuestBoardData.get(sp.server).level < Quests.MAX_LEVEL) {
            sp.sendSystemMessage(Component.literal("Cần nâng NPC lên cấp " + Quests.MAX_LEVEL
                    + " mới mua được Radiant Essence."));
            return;
        }
        if (!TftData.spend(sp, PRICE_ESSENCE)) {
            sp.sendSystemMessage(Component.literal("Không đủ coin!"));
            return;
        }
        give(sp, new ItemStack(ModItems.RADIANT_ESSENCE.get()));
    }

    private void buyOrnn(ServerPlayer sp) {
        if (!TftData.spend(sp, PRICE_ORNN)) {
            sp.sendSystemMessage(Component.literal("Không đủ coin!"));
            return;
        }
        RegistryObject<Item> pick = ModItems.ORNN.get(sp.getRandom().nextInt(ModItems.ORNN.size()));
        give(sp, new ItemStack(pick.get()));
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
