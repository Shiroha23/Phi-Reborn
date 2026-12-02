package io.github.shiroha23.phi.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public interface Message extends CustomPacketPayload {
	
	// constructor(RegistryFriendlyByteBuf buf);
	
	void encode(RegistryFriendlyByteBuf buf);
	
	/**
	 * Called on the main thread of the receiving side.
	 */
	void receive(IPayloadContext context);
	
	@Override
	default Type<? extends CustomPacketPayload> type() {
		return Messages.type(getClass());
	}
	
}
