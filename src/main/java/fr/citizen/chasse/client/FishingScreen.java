package fr.citizen.chasse.client;

import fr.citizen.chasse.fishing.CatchBlockEntity;
import fr.citizen.chasse.fishing.FishingMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** Menu du filet, des supports de canne et du piège à lapin, dessiné sans texture (style coffre vanilla). */
public class FishingScreen extends AbstractContainerScreen<FishingMenu> {

    public FishingScreen(FishingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF000000);
        g.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFFFFFFFF);
        g.fill(x + 2, y + 2, x + imageWidth - 1, y + imageHeight - 1, 0xFF555555);
        g.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFFC6C6C6);
        int toolColor = menu.kind() == FishingMenu.KIND_ROD ? 0xFF6F8FA8 : 0xFFA88F6F;
        for (int i = 0; i < menu.slots.size(); i++) {
            Slot slot = menu.slots.get(i);
            drawSlot(g, x + slot.x - 1, y + slot.y - 1, i < menu.toolSlots() ? toolColor : 0xFF8B8B8B);
        }
    }

    private static void drawSlot(GuiGraphics g, int x, int y, int inner) {
        g.fill(x, y, x + 18, y + 18, 0xFF373737);
        g.fill(x + 1, y + 1, x + 18, y + 18, 0xFFFFFFFF);
        g.fill(x + 1, y + 1, x + 17, y + 17, inner);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        g.drawString(font, Component.translatable("gui.citizenchasse.catches"), 8, FishingMenu.OUTPUT_ROW_Y - 10, 0x404040, false);

        if (menu.kind() != FishingMenu.KIND_ROD) {
            g.drawString(font, Component.translatable("gui.citizenchasse.bait"), 30, 20, 0x404040, false);
            if (menu.usesLeft() >= 0) {
                g.drawString(font, Component.translatable("gui.citizenchasse.wear", menu.usesLeft(), menu.maxUses()),
                        30, 30, 0x404040, false);
            }
        }

        Component status;
        int color;
        switch (menu.status()) {
            case CatchBlockEntity.STATUS_NO_WATER -> { status = Component.translatable("gui.citizenchasse.status.no_water"); color = 0xA02020; }
            case CatchBlockEntity.STATUS_FULL -> {
                status = Component.translatable(menu.kind() == FishingMenu.KIND_RABBIT_BAIT
                        ? "gui.citizenchasse.status.caught" : "gui.citizenchasse.status.full");
                color = 0x2060A0;
            }
            case CatchBlockEntity.STATUS_NO_ROD -> { status = Component.translatable("gui.citizenchasse.status.no_rod"); color = 0x806000; }
            case CatchBlockEntity.STATUS_NO_BAIT -> { status = Component.translatable("gui.citizenchasse.status.no_bait"); color = 0x806000; }
            case CatchBlockEntity.STATUS_NOISE -> { status = Component.translatable("gui.citizenchasse.status.noise"); color = 0x806000; }
            case CatchBlockEntity.STATUS_BAD_GROUND -> { status = Component.translatable("gui.citizenchasse.status.bad_ground"); color = 0xA02020; }
            default -> {
                status = Component.translatable(menu.kind() == FishingMenu.KIND_RABBIT_BAIT
                        ? "gui.citizenchasse.status.waiting" : "gui.citizenchasse.status.ok");
                color = 0x2E7D32;
            }
        }
        g.drawString(font, status, imageWidth - 8 - font.width(status), FishingMenu.OUTPUT_ROW_Y - 10, color, false);
    }
}
