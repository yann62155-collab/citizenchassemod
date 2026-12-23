package fr.citizen.chasse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fr.citizen.chasse.cooking.CookingLogic;
import fr.citizen.chasse.cooking.WoodGrillBlock;
import fr.citizen.chasse.cooking.WoodGrillBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;

public class WoodGrillRenderer implements BlockEntityRenderer<WoodGrillBlockEntity> {

    public WoodGrillRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(WoodGrillBlockEntity grill, float partialTick, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        int looked = -1;
        if (mc.hitResult instanceof BlockHitResult hit && hit.getBlockPos().equals(grill.getBlockPos())) {
            looked = WoodGrillBlock.spotAt(grill.getBlockPos(), hit.getLocation());
        }
        for (int i = 0; i < WoodGrillBlockEntity.SPOTS; i++) {
            ItemStack raw = grill.meat(i);
            if (raw.isEmpty()) continue;
            double cx = (i % 2 == 0) ? 0.27 : 0.73;
            double cz = (i < 2) ? 0.27 : 0.73;
            int ticks = grill.cookTicks(i);

            pose.pushPose();
            pose.translate(cx, 11.2 / 16.0, cz);
            pose.mulPose(Axis.XP.rotationDegrees(90f));
            pose.mulPose(Axis.ZP.rotationDegrees(i * 37f));
            pose.scale(0.42f, 0.42f, 0.42f);
            mc.getItemRenderer().renderStatic(CookingLogic.grillDisplay(raw, ticks), ItemDisplayContext.FIXED,
                    light, overlay, pose, buffers, grill.getLevel(), (int) grill.getBlockPos().asLong() + i);
            pose.popPose();

            if (i == looked || (looked >= 0 && grill.meat(looked).isEmpty() && i == firstMeat(grill))) {
                pose.pushPose();
                pose.translate(cx, 0, cz);
                Component stage = CookingLogic.stageName(CookingLogic.grillStage(raw, ticks));
                LabelRenderer.draw(pose, buffers, light, 1.15, stage, 0xFFFFFF);
                LabelRenderer.draw(pose, buffers, light, 0.95,
                        Component.translatable("label.citizenchasse.grill_take").withStyle(ChatFormatting.GRAY), 0xDDDDDD);
                pose.popPose();
            }
        }
    }

    private static int firstMeat(WoodGrillBlockEntity grill) {
        for (int i = 0; i < WoodGrillBlockEntity.SPOTS; i++) if (!grill.meat(i).isEmpty()) return i;
        return -1;
    }
}
