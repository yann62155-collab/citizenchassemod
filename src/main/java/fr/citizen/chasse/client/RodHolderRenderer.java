package fr.citizen.chasse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fr.citizen.chasse.fishing.RodHolderBlock;
import fr.citizen.chasse.fishing.RodHolderBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Dessine les cannes posées, inclinées vers l'eau. */
public class RodHolderRenderer implements BlockEntityRenderer<RodHolderBlockEntity> {

    public RodHolderRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(RodHolderBlockEntity holder, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        Direction facing = holder.getBlockState().getValue(RodHolderBlock.FACING);
        int n = holder.toolSlots();
        float spacing = n <= 2 ? 0.44f : 0.24f;
        for (int i = 0; i < n; i++) {
            ItemStack rod = holder.getRod(i);
            if (rod.isEmpty()) continue;
            float offset = (i - (n - 1) / 2f) * spacing;
            pose.pushPose();
            pose.translate(0.5, 0.0, 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));   // +Z = vers l'eau
            pose.translate(offset, 0.75, -0.05);
            pose.mulPose(Axis.YP.rotationDegrees(-90f));               // pointe de la canne vers l'eau
            pose.scale(1.3f, 1.3f, 1.3f);
            Minecraft.getInstance().getItemRenderer().renderStatic(rod, ItemDisplayContext.FIXED, light, overlay,
                    pose, buffers, holder.getLevel(), (int) holder.getBlockPos().asLong() + i);
            pose.popPose();
        }
    }
}
