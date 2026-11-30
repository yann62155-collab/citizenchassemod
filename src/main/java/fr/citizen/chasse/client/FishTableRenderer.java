package fr.citizen.chasse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fr.citizen.chasse.fishing.FishTableBlock;
import fr.citizen.chasse.fishing.FishTableBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Dessine les poissons posés à plat sur la table (jusqu'à 3 visibles). */
public class FishTableRenderer implements BlockEntityRenderer<FishTableBlockEntity> {

    public FishTableRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(FishTableBlockEntity table, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        ItemStack fish = table.getFish();
        if (fish.isEmpty()) return;
        float yaw = table.getBlockState().getValue(FishTableBlock.FACING).toYRot();
        int shown = Math.min(3, fish.getCount());
        for (int i = 0; i < shown; i++) {
            pose.pushPose();
            pose.translate(0.5, 1.01 + i * 0.03, 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(-yaw + i * 25f));
            pose.mulPose(Axis.XP.rotationDegrees(90f));
            pose.translate((i - 1) * 0.08, 0, 0);
            pose.scale(0.7f, 0.7f, 0.7f);
            Minecraft.getInstance().getItemRenderer().renderStatic(fish.copyWithCount(1), ItemDisplayContext.FIXED,
                    light, overlay, pose, buffers, table.getLevel(), (int) table.getBlockPos().asLong() + i);
            pose.popPose();
        }
    }
}
