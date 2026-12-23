package fr.citizen.chasse.client;

import fr.citizen.chasse.cooking.CookingLogic;
import fr.citizen.chasse.cooking.Doneness;
import fr.citizen.chasse.cooking.WoodOvenMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class WoodOvenScreen extends AbstractContainerScreen<WoodOvenMenu> {

    public WoodOvenScreen(WoodOvenMenu menu, Inventory inventory, Component title) {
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
        for (Slot slot : menu.slots) {
            int sx = x + slot.x - 1;
            int sy = y + slot.y - 1;
            g.fill(sx, sy, sx + 18, sy + 18, 0xFF373737);
            g.fill(sx + 1, sy + 1, sx + 18, sy + 18, 0xFFFFFFFF);
            g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF8B8B8B);
        }
        // flamme
        int fx = x + 57;
        int fy = y + 37;
        g.fill(fx, fy, fx + 14, fy + 14, 0xFF6B6B6B);
        int h = Math.round(14 * menu.burnRatio());
        if (h > 0) g.fill(fx, fy + 14 - h, fx + 14, fy + 14, 0xFFE07020);
        // flèche
        int ax = x + 79;
        int ay = y + 35;
        g.fill(ax, ay + 6, ax + 24, ay + 11, 0xFF6B6B6B);
        int w = Math.round(24 * menu.progressRatio());
        if (w > 0) g.fill(ax, ay + 6, ax + w, ay + 11, 0xFFFFFFFF);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        ItemStack in = menu.input();
        if (in.isEmpty()) return;
        ItemStack next = CookingLogic.ovenResult(in);
        Doneness d = CookingLogic.doneness(next);
        if (d != null) {
            Component label = Component.translatable("gui.citizenchasse.oven_next", CookingLogic.stageName(d.ordinal()));
            g.drawString(font, label, imageWidth - 8 - font.width(label), 60, 0x404040, false);
        }
    }
}
