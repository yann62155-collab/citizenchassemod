package fr.citizen.chasse.item;

import fr.citizen.chasse.ModRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.function.IntSupplier;

/** Bloc qui s'use (filet de pêche, piège à lapin) : affiche son usure comme un outil. */
public class WearableBlockItem extends BlockItem {
    private final IntSupplier maxUses;
    private final int fallbackMax;
    private final String hintKey;

    public WearableBlockItem(Block block, Properties properties, IntSupplier maxUses, int fallbackMax, String hintKey) {
        super(block, properties);
        this.maxUses = maxUses;
        this.fallbackMax = fallbackMax;
        this.hintKey = hintKey;
    }

    private int max() {
        try {
            return maxUses.getAsInt();
        } catch (IllegalStateException e) {
            return fallbackMax; // config serveur pas encore chargée (menu principal)
        }
    }

    private int left(ItemStack stack) {
        Integer uses = stack.get(ModRegistry.NET_USES.get());
        return uses == null ? max() : uses;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return stack.has(ModRegistry.NET_USES.get()) && left(stack) < max();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0f * left(stack) / Math.max(1, max()));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        float f = Math.max(0f, (float) left(stack) / Math.max(1, max()));
        return Mth.hsvToRgb(f / 3.0f, 1.0f, 1.0f);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.citizenchasse.wear", left(stack), max()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(hintKey).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }
}
