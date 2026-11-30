package fr.citizen.chasse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.citizen.chasse.block.ButcherTableBlock;
import fr.citizen.chasse.block.ButcherTableBlockEntity;
import fr.citizen.chasse.data.CarcassData;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.entity.Entity;

/** Dessine la bête posée sur la table (réduite si elle est trop grande). */
public class ButcherTableRenderer implements BlockEntityRenderer<ButcherTableBlockEntity> {

    public ButcherTableRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(ButcherTableBlockEntity table, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        CarcassData data = table.getCarcass();
        if (data == null || table.getLevel() == null) return;
        Entity dummy = DummyRenderer.getDummy(data, table.getLevel(), table.renderDummy, table.renderDummyKey,
                (d, k) -> { table.renderDummy = d; table.renderDummyKey = k; });
        if (dummy == null) return;

        float size = Math.max(data.width(), data.height());
        float scale = Math.min(1f, 1.1f / Math.max(size, 0.1f));
        float yaw = table.getBlockState().getValue(ButcherTableBlock.FACING).toYRot();
        int topLight = LevelRenderer.getLightColor(table.getLevel(), table.getBlockPos().above());

        pose.pushPose();
        pose.translate(0.5, 1.0, 0.5);
        pose.scale(scale, scale, scale);
        DummyRenderer.renderLying(dummy, data, yaw + 90f, partialTick, pose, buffers, topLight);
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(ButcherTableBlockEntity table) {
        return true;
    }
}
