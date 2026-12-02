package io.github.shiroha23.phi.network;

import io.github.shiroha23.phi.capability.PhiAttachments;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import vazkii.psi.api.internal.Vector3;


public class GravityMessage implements Message {
	
	final double x, y, z, power;
	final int duration;
	
	public GravityMessage(Vector3 vec, double power, int duration) {
		x = vec.x;
		y = vec.y;
		z = vec.z;
		this.power = power;
		this.duration = duration;
	}
	
	public GravityMessage(RegistryFriendlyByteBuf buf) {
		x = buf.readDouble();
		y = buf.readDouble();
		z = buf.readDouble();
		power = buf.readDouble();
		duration = buf.readInt();
	}
	
	@Override
	public void encode(RegistryFriendlyByteBuf buf) {
		buf.writeDouble(x);
		buf.writeDouble(y);
		buf.writeDouble(z);
		buf.writeDouble(power);
		buf.writeInt(duration);
	}
	
	@Override
	public void receive(IPayloadContext context) {
		context.player().getData(PhiAttachments.acceleration).addAccelerationTowardsPoint(new Vector3(x, y, z), power, duration);
	}
	
}
