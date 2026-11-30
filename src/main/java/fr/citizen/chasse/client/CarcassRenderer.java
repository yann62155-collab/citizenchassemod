package fr.citizen.chasse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.citizen.chasse.HuntLogic;
import fr.citizen.chasse.data.CarcassData;
import fr.citizen.chasse.entity.CarcassEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class CarcassRenderer extends EntityRenderer<CarcassEntity> {

    public CarcassRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.6f;
    }

    @Override
    public void render(CarcassEntity entity, float entityYaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light) {
        CarcassData data = entity.getCarcass();
        if (data == null) return;

        Entity dummy = DummyRenderer.getDummy(data, entity.level(), entity.renderDummy, entity.renderDummyKey,
                (d, k) -> { entity.renderDummy = d; entity.renderDummyKey = k; });
        if (dummy != null) {
            DummyRenderer.renderLying(dummy, data, entity.getYRot(), partialTick, pose, buffers, light);
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || entityRenderDispatcher.distanceToSqr(entity) > 12 * 12) return;
        Component label = Component.empty()
                .append(data.speciesName())
                .append(" - " + HuntLogic.formatWeight(data.weight()));
        if (data.gutted()) {
            label = Component.empty().append(label).append(Component.translatable("label.citizenchasse.gutted"));
        }
        double y = entity.getBbHeight() + 0.4;
        LabelRenderer.draw(pose, buffers, light, y, label, 0xFFD27F);
        if (mc.crosshairPickEntity == entity) {
            Component hint = Component.translatable("label.citizenchasse.pickup",
                    ClientSetup.CARRY_KEY.getTranslatedKeyMessage()).withStyle(ChatFormatting.GRAY);
            LabelRenderer.draw(pose, buffers, light, y + 0.28, hint, 0xDDDDDD);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(CarcassEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
