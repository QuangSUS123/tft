package com.quang.tft;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ShopScreen extends AbstractContainerScreen<ShopMenu> {
    private static final String[] TABS = {"Quest", "Mảnh đồ", "Ornn", "Vật liệu"};

    private int tab = 0;
    private int lastQuest = Integer.MIN_VALUE;
    private int lastProgress = Integer.MIN_VALUE;

    public ShopScreen(ShopMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 244;
        this.imageHeight = 190;
    }

    @Override
    protected void init() {
        super.init();
        rebuild();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        // Dựng lại nút khi trạng thái quest đổi (để bật/tắt nút cho đúng)
        if (menu.questId() != lastQuest || menu.progress() != lastProgress) {
            rebuild();
        }
    }

    private void click(int buttonId) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, buttonId);
        }
    }

    private void rebuild() {
        lastQuest = menu.questId();
        lastProgress = menu.progress();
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
        int y = topPos + 36;
        if (tab == 0) {
            boolean busy = menu.questId() >= 0;
            for (int i = 0; i < Quests.ALL.size(); i++) {
                final int index = i;
                Quests.Quest q = Quests.ALL.get(i);
                Button b = Button.builder(
                        Component.literal(q.name() + "  +" + q.reward() + " coin"),
                        btn -> click(ShopMenu.BTN_QUEST_BASE + index))
                        .bounds(x, y + i * 24, 224, 20)
                        .tooltip(Tooltip.create(Component.literal(
                                q.description() + " | Debuff: " + q.debuffName())))
                        .build();
                b.active = !busy;
                addRenderableWidget(b);
            }
            if (busy) {
                addRenderableWidget(Button.builder(Component.literal("Hủy quest đang làm"),
                        btn -> click(ShopMenu.BTN_CANCEL))
                        .bounds(x, y + Quests.ALL.size() * 24 + 4, 224, 20).build());
            }
        } else if (tab == 1) {
            addRenderableWidget(Button.builder(
                    Component.literal("Rương mảnh đồ ngẫu nhiên  -" + ShopMenu.PRICE_CHEST + " coin"),
                    btn -> click(ShopMenu.BTN_CHEST))
                    .bounds(x, y, 224, 20)
                    .tooltip(Tooltip.create(Component.literal("Nhận ngẫu nhiên 1 trong 8 mảnh gốc")))
                    .build());
        } else if (tab == 2) {
            Button b = Button.builder(Component.literal("Đồ Ornn ngẫu nhiên  (sắp có)"), btn -> { })
                    .bounds(x, y, 224, 20).build();
            b.active = false;
            addRenderableWidget(b);
        } else {
            addRenderableWidget(Button.builder(
                    Component.literal("Radiant Essence  -" + ShopMenu.PRICE_ESSENCE + " coin"),
                    btn -> click(ShopMenu.BTN_ESSENCE))
                    .bounds(x, y, 224, 20)
                    .tooltip(Tooltip.create(Component.literal("Vật liệu nâng đồ hoàn chỉnh lên đồ ánh sáng")))
                    .build());
        }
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
        g.drawString(font, "Coin: " + menu.coins(), 10, imageHeight - 18, 0xFFD700, false);
        if (menu.questId() >= 0 && menu.questId() < Quests.ALL.size()) {
            Quests.Quest q = Quests.ALL.get(menu.questId());
            g.drawString(font, "Đang làm: " + q.name() + " (" + menu.progress() + "/" + q.goal() + ")",
                    10, imageHeight - 32, 0x55FF55, false);
        }
    }
}
