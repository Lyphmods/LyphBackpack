package io.github.lyphmods.backpack.network;

import io.github.lyphmods.backpack.LyphBackpack;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: the spyglass zoom started or stopped. The zoom itself stays client-side; this
 * only lets the server play the spyglass sounds to the players around (SPEC.md §13, ZoomSounds).
 */
public record ZoomPayload(boolean zooming) implements CustomPacketPayload {
	public static final Type<ZoomPayload> TYPE = new Type<>(LyphBackpack.id("zoom"));
	public static final StreamCodec<ByteBuf, ZoomPayload> STREAM_CODEC = ByteBufCodecs.BOOL.map(ZoomPayload::new, ZoomPayload::zooming);

	@Override
	public Type<ZoomPayload> type() {
		return TYPE;
	}
}
