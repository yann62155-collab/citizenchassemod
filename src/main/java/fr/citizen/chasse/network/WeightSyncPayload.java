package fr.citizen.chasse.network;

import fr.citizen.chasse.CitizenChasse;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Serveur -> client : poids d'un animal visible. */
public record WeightSyncPayload(int entityId, float weight) implements CustomPacketPayload {
    public static final Type<WeightSyncPayload> TYPE = new Type<>(CitizenChasse.id("weight_sync"));
    public static final StreamCodec<ByteBuf, WeightSyncPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, WeightSyncPayload::entityId,
            ByteBufCodecs.FLOAT, WeightSyncPayload::weight,
            WeightSyncPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
