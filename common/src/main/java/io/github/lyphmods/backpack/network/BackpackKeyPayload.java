package io.github.lyphmods.backpack.network;

import io.github.lyphmods.backpack.LyphBackpack;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Client to server: the backpack key was pressed. It carries nothing: the server reads the
 * player's sneaking state itself to decide between opening and taking off (WornBackpackActions).
 */
public final class BackpackKeyPayload implements CustomPacketPayload {
	public static final BackpackKeyPayload INSTANCE = new BackpackKeyPayload();
	public static final Type<BackpackKeyPayload> TYPE = new Type<>(LyphBackpack.id("backpack_key"));
	public static final StreamCodec<ByteBuf, BackpackKeyPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

	private BackpackKeyPayload() {
	}

	@Override
	public Type<BackpackKeyPayload> type() {
		return TYPE;
	}
}
