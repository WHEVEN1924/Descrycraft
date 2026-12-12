package dev.descrycraft.descrycraft.network;

import dev.descrycraft.descrycraft.Descrycraft;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record SmokePayload(List<BlockPos> cells, int ticks) implements CustomPacketPayload {
    public static final int VOLUME = (int) Math.round(4 * Math.PI * 15 * 15 * 15 / 3);

    public static final CustomPacketPayload.Type<SmokePayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(Descrycraft.MOD_ID, "smoke_cloud"));

    public static final StreamCodec<ByteBuf, SmokePayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list(VOLUME)), SmokePayload::cells,
                    ByteBufCodecs.VAR_INT, SmokePayload::ticks,
                    SmokePayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
