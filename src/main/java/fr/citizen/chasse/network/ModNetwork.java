package fr.citizen.chasse.network;

import fr.citizen.chasse.ModRegistry;
import fr.citizen.chasse.entity.CarcassEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetwork {

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(WeightSyncPayload.TYPE, WeightSyncPayload.STREAM_CODEC, ModNetwork::onWeightSync);
        registrar.playToServer(PickupCarcassPayload.TYPE, PickupCarcassPayload.STREAM_CODEC, ModNetwork::onPickup);
    }

    /** Côté client : on range le poids sur l'animal pour l'afficher au-dessus de lui. */
    private static void onWeightSync(WeightSyncPayload payload, IPayloadContext context) {
        Entity e = context.player().level().getEntity(payload.entityId());
        if (e != null) e.setData(ModRegistry.WEIGHT, payload.weight());
    }

    /** Côté serveur : on vérifie puis on met la carcasse dans l'inventaire. */
    private static void onPickup(PickupCarcassPayload payload, IPayloadContext context) {
        Player player = context.player();
        Entity e = player.level().getEntity(payload.entityId());
        if (!(e instanceof CarcassEntity carcass) || carcass.isRemoved() || carcass.getCarcass() == null) return;
        if (player.isSpectator() || player.distanceToSqr(carcass) > 36.0) return;

        ItemStack stack = carcass.toItem();
        if (!player.getInventory().add(stack)) {
            player.displayClientMessage(Component.translatable("message.citizenchasse.inventory_full"), true);
            return;
        }
        carcass.discard();
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 1f, 0.6f);
        player.displayClientMessage(Component.translatable("message.citizenchasse.picked_up",
                carcass.getCarcass().speciesName()), true);
    }

    private ModNetwork() {}
}
