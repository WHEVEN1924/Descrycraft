package dev.descrycraft.descrycraft.network;

import dev.descrycraft.descrycraft.Descrycraft;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record FitProgress(int flag, int ticks) implements CustomPacketPayload {
    public static final Type<FitProgress> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Descrycraft.MOD_ID, "fit_progress"));
    public static final StreamCodec<ByteBuf, FitProgress> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, FitProgress::flag,
            ByteBufCodecs.VAR_INT, FitProgress::ticks, FitProgress::new);

    @Override
    public Type<FitProgress> type() {
        return TYPE;
    }
}
