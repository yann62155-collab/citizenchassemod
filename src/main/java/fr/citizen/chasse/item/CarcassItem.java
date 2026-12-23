package fr.citizen.chasse.item;

import fr.citizen.chasse.HuntLogic;
import fr.citizen.chasse.ModRegistry;
import fr.citizen.chasse.data.CarcassData;
import fr.citizen.chasse.entity.CarcassEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Carcasse portée dans l'inventaire. Clic droit sur le sol pour la reposer. */
public class CarcassItem extends Item {
    public CarcassItem(Properties properties) {
        super(properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        CarcassData d = stack.get(ModRegistry.CARCASS_DATA.get());
        if (d == null) return super.getName(stack);
        return Component.translatable(d.gutted() ? "item.citizenchasse.carcass.gutted" : "item.citizenchasse.carcass.named",
                d.speciesName());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        CarcassData d = stack.get(ModRegistry.CARCASS_DATA.get());
        if (d == null) {
            tooltip.add(Component.translatable("tooltip.citizenchasse.carcass.unknown").withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        tooltip.add(Component.translatable("tooltip.citizenchasse.carcass.species", d.speciesName()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.citizenchasse.carcass.weight",
                Component.literal(HuntLogic.formatWeight(d.weight())).withStyle(ChatFormatting.GOLD)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(d.gutted() ? "tooltip.citizenchasse.carcass.state_gutted" : "tooltip.citizenchasse.carcass.state_whole")
                .withStyle(d.gutted() ? ChatFormatting.DARK_RED : ChatFormatting.GREEN));
        try {
            tooltip.add(Component.translatable("tooltip.citizenchasse.carcass.meat",
                    HuntLogic.meatPieces(d.weight()), d.meat().getDescription()).withStyle(ChatFormatting.GRAY));
        } catch (IllegalStateException ignored) {
            // configuration serveur pas encore chargée (menu principal)
        }
        tooltip.add(Component.translatable("tooltip.citizenchasse.carcass.hint").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        CarcassData d = stack.get(ModRegistry.CARCASS_DATA.get());
        if (d == null) return InteractionResult.PASS;
        Level level = context.getLevel();
        if (!level.isClientSide) {
            Vec3 pos = context.getClickLocation();
            Player player = context.getPlayer();
            float yaw = player != null ? player.getYRot() : 0f;
            level.addFreshEntity(CarcassEntity.create(level, d, pos, yaw));
            level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 1f, 0.7f);
            stack.shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
