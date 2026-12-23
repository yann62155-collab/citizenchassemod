package fr.citizen.chasse.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.citizen.chasse.CitizenChasse;
import fr.citizen.chasse.HuntLogic;
import fr.citizen.chasse.ModRegistry;
import fr.citizen.chasse.entity.CarcassEntity;
import fr.citizen.chasse.network.PickupCarcassPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = CitizenChasse.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    private static final double WEIGHT_VIEW_DISTANCE_SQR = 12.0 * 12.0;

    /** Touche Alt : ramasser la carcasse visée. */
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        while (ClientSetup.CARRY_KEY.consumeClick()) {
            if (mc.player == null || mc.screen != null) continue;
            if (mc.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof CarcassEntity carcass) {
                PacketDistributor.sendToServer(new PickupCarcassPayload(carcass.getId()));
            }
        }
    }

    /** Affiche le poids au-dessus des animaux vivants. */
    @SubscribeEvent
    public static void onRenderLiving(RenderLivingEvent.Post<?, ?> event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof Animal) || entity.isBaby() || entity.isInvisible()) return;
        if (!entity.hasData(ModRegistry.WEIGHT)) return;
        float weight = entity.getData(ModRegistry.WEIGHT);
        if (weight <= 0f) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        if (mc.getEntityRenderDispatcher().distanceToSqr(entity) > WEIGHT_VIEW_DISTANCE_SQR) return;

        PoseStack pose = event.getPoseStack();
        double y = entity.getBbHeight() + 0.5;
        if (entity.shouldShowName()) y += 0.3;
        LabelRenderer.draw(pose, event.getMultiBufferSource(), event.getPackedLight(), y,
                Component.literal(HuntLogic.formatWeight(weight)), 0xFFD27F);
    }

    private ClientEvents() {}
}
