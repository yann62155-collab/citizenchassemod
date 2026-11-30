package fr.citizen.chasse.network;

import fr.citizen.chasse.CitizenChasse;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client -> serveur : le joueur a appuyé sur Alt en visant une carcasse. */
public record PickupCarcassPayload(int entityId) implements CustomPacketPayload {
    public static final Type<PickupCarcassPayload> TYPE = new Type<>(CitizenChasse.id("pickup_carcass"));
    public static final StreamCodec<ByteBuf, PickupCarcassPayload> STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(PickupCarcassPayload::new, PickupCarcassPayload::entityId);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
