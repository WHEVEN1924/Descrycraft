package dev.descrycraft.descrycraft.network;

import dev.descrycraft.descrycraft.Descrycraft;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record FitRequest(int slot, int flag) implements CustomPacketPayload {
    public static final Type<FitRequest> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Descrycraft.MOD_ID, "fit_request"));
    public static final StreamCodec<ByteBuf, FitRequest> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, FitRequest::slot,
            ByteBufCodecs.VAR_INT, FitRequest::flag, FitRequest::new);

    @Override
    public Type<FitRequest> type() {
        return TYPE;
    }
}
