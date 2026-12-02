package io.github.shiroha23.phi.network;

import io.github.shiroha23.phi.util.IProgramTransferTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;


public class ProgramTransferSlotMessage implements Message {
	
	final BlockPos pos;
	final int slot;
	
	public ProgramTransferSlotMessage(BlockPos pos, int slot) {
		this.pos = pos;
		this.slot = slot;
	}
	
	public ProgramTransferSlotMessage(RegistryFriendlyByteBuf buf) {
		pos = buf.readBlockPos();
		slot = buf.readInt();
	}
	
	@Override
	public void encode(RegistryFriendlyByteBuf buf) {
		buf.writeBlockPos(pos);
		buf.writeInt(slot);
	}
	
	@Override
	public void receive(IPayloadContext context) {
		Player player = context.player();
		if (!player.level().isLoaded(pos) || player.distanceToSqr(Vec3.atCenterOf(pos)) > 64) return;
		BlockEntity tile = player.level().getBlockEntity(pos);
		if (tile instanceof IProgramTransferTarget) {
			((IProgramTransferTarget) tile).selectSlot(slot);
		}
	}
	
}
