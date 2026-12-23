package fr.citizen.chasse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import org.joml.Matrix4f;

/** Petit texte flottant tourné vers la caméra (comme un nom d'entité). */
public final class LabelRenderer {

    public static void draw(PoseStack pose, MultiBufferSource buffers, int light, double y, Component text, int color) {
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        pose.pushPose();
        pose.translate(0.0, y, 0.0);
        pose.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        pose.scale(0.025f, -0.025f, 0.025f);
        Matrix4f matrix = pose.last().pose();
        float x = -font.width(text) / 2f;
        int background = (int) (mc.options.getBackgroundOpacity(0.25f) * 255.0f) << 24;
        font.drawInBatch(text, x, 0, color, false, matrix, buffers, Font.DisplayMode.NORMAL, background, light);
        pose.popPose();
    }

    private LabelRenderer() {}
}
