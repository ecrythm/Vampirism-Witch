package com.vampirismwitch.broom;

import com.vampirismwitch.VampirismWitch;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Client to server: what the rider is pressing. Sent every tick while sitting on a broom.
 * strafe is positive to the left. dismount is true for the tick Right Shift was pressed.
 */
public record BroomControlPayload(float forward, float strafe, boolean ascend,
                                  boolean descend, boolean dismount) implements CustomPacketPayload {
    public static final Type<BroomControlPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(VampirismWitch.MOD_ID, "broom_control"));

    public static final StreamCodec<ByteBuf, BroomControlPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, BroomControlPayload::forward,
            ByteBufCodecs.FLOAT, BroomControlPayload::strafe,
            ByteBufCodecs.BOOL, BroomControlPayload::ascend,
            ByteBufCodecs.BOOL, BroomControlPayload::descend,
            ByteBufCodecs.BOOL, BroomControlPayload::dismount,
            BroomControlPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
