package com.quang.tft;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.Objects;

public class ShopScreen extends AbstractContainerScreen<ShopMenu> {
    private static final String[] TABS = {"Quest", "Mảnh đồ", "Ornn", "Vật liệu"};

    private int tab = 0;
    private int lastState = Integer.MIN_VALUE;

    public ShopScreen(ShopMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 244;
        this.imageHeight = 214;
    }

    @Override
    protected void init() {
        super.init();
        rebuild();
    }

    /** Mã đại diện trạng thái; đổi thì dựng lại nút. */
    private int stateKey() {
        return Objects.hash(menu.level(), menu.activeSlot(), menu.progress(), menu.cooldownSeconds() > 0,
                menu.isDone(0), menu.isDone(1), menu.isDone(2), menu.isDone(3), menu.isDone(4),
                menu.template(0), menu.template(1), menu.template(2), menu.template(3), menu.template(4));
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (stateKey() != lastState) rebuild();
    }

    private void click(int buttonId) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, buttonId);
        }
    }

    private void rebuild() {
        lastState = stateKey();
        clearWidgets();

        for (int i = 0; i < TABS.length; i++) {
            final int index = i;
            Button b = Button.builder(Component.literal(TABS[i]), btn -> {
                tab = index;
                rebuild();
            }).bounds(leftPos + 8 + i * 58, topPos + 8, 56, 18).build();
            b.active = tab != i;
            addRenderableWidget(b);
        }

        int x = leftPos + 10;
        if (tab == 0) {
            buildQuestTab(x);
        } else if (tab == 1) {
            int y = topPos + 36;
            addRenderableWidget(Button.builder(
                    Component.literal("Rương mảnh đồ ngẫu nhiên  -" + ShopMenu.PRICE_CHEST + " coin"),
                    btn -> click(ShopMenu.BTN_CHEST))
                    .bounds(x, y, 224, 20)
                    .tooltip(Tooltip.create(Component.literal("Nhận ngẫu nhiên 1 trong 8 mảnh gốc")))
                    .build());
        } else if (tab == 2) {
            addRenderableWidget(Button.builder(
                    Component.literal("Đồ Ornn ngẫu nhiên  -" + ShopMenu.PRICE_ORNN + " coin"),
                    btn -> click(ShopMenu.BTN_ORNN))
                    .bounds(x, topPos + 36, 224, 20)
                    .tooltip(Tooltip.create(Component.literal("Nhận ngẫu nhiên 1 trong 12 đồ Ornn")))
                    .build());
        } else {
            boolean unlocked = menu.level() >= Quests.MAX_LEVEL;
            Button b = Button.builder(
                    Component.literal(unlocked
                            ? "Radiant Essence  -" + ShopMenu.PRICE_ESSENCE + " coin"
                            : "Radiant Essence (cần NPC cấp " + Quests.MAX_LEVEL + ")"),
                    btn -> click(ShopMenu.BTN_ESSENCE))
                    .bounds(x, topPos + 36, 224, 20)
                    .tooltip(Tooltip.create(Component.literal(unlocked
                            ? "Vật liệu nâng đồ hoàn chỉnh lên đồ ánh sáng"
                            : "NPC đang cấp " + menu.level() + "/" + Quests.MAX_LEVEL
                                + ". Nâng cấp NPC ở tab Quest để mở khóa")))
                    .build();
            b.active = unlocked;
            addRenderableWidget(b);
        }
    }

    private void buildQuestTab(int x) {
        int level = menu.level();
        boolean busy = menu.activeSlot() >= 0;
        boolean waiting = menu.cooldownSeconds() > 0;

        for (int i = 0; i < QuestBoardData.SLOTS; i++) {
            final int slot = i;
            Quests.Template t = Quests.template(menu.template(i));
            String label;
            Tooltip tip = null;
            boolean ready = false;
            if (t == null) {
                label = "?";
            } else {
                int goal = Quests.goal(level, t);
                label = t.name() + " (" + goal + ")  +" + Quests.reward(level, t) + " coin";
                tip = Tooltip.create(Component.literal(t.description(level) + " | Debuff: " + t.debuffName()));
                if (menu.isDone(i)) {
                    label = "[Xong] " + t.name();
                } else if (menu.activeSlot() == i) {
                    ready = menu.progress() >= goal;
                    label = ready
                            ? "[Nhận thưởng] " + t.name() + "  +" + Quests.reward(level, t) + " coin"
                            : "[Đang làm] " + t.name() + " (" + menu.progress() + "/" + goal + ")";
                }
            }
            final boolean claim = ready;
            Button b = Button.builder(Component.literal(label),
                    btn -> click(claim ? ShopMenu.BTN_CLAIM : ShopMenu.BTN_QUEST_BASE + slot))
                    .bounds(x, topPos + 42 + i * 22, 224, 20)
                    .tooltip(tip)
                    .build();
            b.active = claim || (t != null && !menu.isDone(i) && !busy && !waiting);
            addRenderableWidget(b);
        }

        int y = topPos + 154;
        Button cancel = Button.builder(Component.literal("Hủy quest"), btn -> click(ShopMenu.BTN_CANCEL))
                .bounds(x, y, 72, 20)
                .tooltip(Tooltip.create(Component.literal("Hủy quest đang làm, phải chờ 5 phút mới nhận quest mới")))
                .build();
        cancel.active = busy;
        addRenderableWidget(cancel);

        int upCost = Quests.upgradeCost(level);
        Button upgrade = Button.builder(
                Component.literal(upCost < 0 ? "NPC tối đa" : "Nâng NPC -" + upCost),
                btn -> click(ShopMenu.BTN_UPGRADE))
                .bounds(x + 76, y, 72, 20)
                .tooltip(Tooltip.create(Component.literal(
                        "Nâng cấp NPC để có quest khó hơn, thưởng coin nhiều hơn (làm mới bảng ngay)")))
                .build();
        upgrade.active = upCost >= 0;
        addRenderableWidget(upgrade);

        addRenderableWidget(Button.builder(
                Component.literal("Làm mới -" + Quests.resetCost(level)),
                btn -> click(ShopMenu.BTN_RESET))
                .bounds(x + 152, y, 72, 20)
                .tooltip(Tooltip.create(Component.literal(
                        "Làm mới bảng ngay. Bảng cũng tự làm mới khi hoàn thành hết quest")))
                .build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.fill(leftPos - 1, topPos - 1, leftPos + imageWidth + 1, topPos + imageHeight + 1, 0xFF000000);
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFF3A3A3A);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        if (tab == 0) {
            g.drawString(font, "NPC cấp " + menu.level() + "/" + Quests.MAX_LEVEL, 10, 30, 0xFFFFFF, false);
        }
        int slot = menu.activeSlot();
        if (menu.cooldownSeconds() > 0) {
            g.drawString(font, "Chờ " + menu.cooldownSeconds() + " giây mới nhận quest mới",
                    10, imageHeight - 30, 0xFF5555, false);
        } else if (slot >= 0 && slot < QuestBoardData.SLOTS) {
            Quests.Template t = Quests.template(menu.template(slot));
            if (t != null) {
                int goal = Quests.goal(menu.level(), t);
                String text = menu.progress() >= goal
                        ? "Đã đủ yêu cầu: " + t.name() + " - bấm Nhận thưởng"
                        : "Đang làm: " + t.name() + " (" + menu.progress() + "/" + goal + ")";
                g.drawString(font, text, 10, imageHeight - 30, 0x55FF55, false);
            }
        }
        g.drawString(font, "Coin: " + menu.coins(), 10, imageHeight - 16, 0xFFD700, false);
    }
}
