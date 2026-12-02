package io.github.shiroha23.phi.network;

import io.github.shiroha23.phi.capability.PhiAttachments;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import vazkii.psi.api.internal.Vector3;


public class AccelerationMessage implements Message {
	
	final double x, y, z;
	final int duration;
	
	public AccelerationMessage(Vector3 vec, int duration) {
		x = vec.x;
		y = vec.y;
		z = vec.z;
		this.duration = duration;
	}
	
	public AccelerationMessage(RegistryFriendlyByteBuf buf) {
		x = buf.readDouble();
		y = buf.readDouble();
		z = buf.readDouble();
		duration = buf.readInt();
	}
	
	@Override
	public void encode(RegistryFriendlyByteBuf buf) {
		buf.writeDouble(x);
		buf.writeDouble(y);
		buf.writeDouble(z);
		buf.writeInt(duration);
	}
	
	@Override
	public void receive(IPayloadContext context) {
		context.player().getData(PhiAttachments.acceleration).addAcceleration(new Vector3(x, y, z), duration);
	}
	
}
