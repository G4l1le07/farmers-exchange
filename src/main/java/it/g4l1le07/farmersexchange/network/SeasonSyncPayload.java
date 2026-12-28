package it.g4l1le07.farmersexchange.network;

import it.g4l1le07.farmersexchange.FarmersExchange;
import it.g4l1le07.farmersexchange.api.FarmSubSeason;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client, at login and when it changes: the sub-season of the Overworld, the one prices
 * follow in every dimension. Serene Seasons sends each client the season of the dimension it is
 * in, which outside the Overworld always is early spring.
 */
public record SeasonSyncPayload(FarmSubSeason subSeason) implements CustomPacketPayload {
    public static final Type<SeasonSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(FarmersExchange.MOD_ID, "season_sync"));

    public static final StreamCodec<FriendlyByteBuf, SeasonSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buffer, payload) -> buffer.writeEnum(payload.subSeason()),
            buffer -> new SeasonSyncPayload(buffer.readEnum(FarmSubSeason.class)));

    @Override
    public Type<SeasonSyncPayload> type() {
        return TYPE;
    }
}
