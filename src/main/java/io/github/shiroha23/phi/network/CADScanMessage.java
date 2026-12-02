package io.github.shiroha23.phi.network;

import io.github.shiroha23.phi.block.tile.CADHolderTile;
import io.github.shiroha23.phi.block.tile.CADHolderTile.ScanType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class CADScanMessage implements Message {
	
	final BlockPos pos;
	final ScanType type;
	
	public CADScanMessage(BlockPos pos, ScanType type) {
		this.pos = pos;
		this.type = type;
	}
	
	public CADScanMessage(RegistryFriendlyByteBuf buf) {
		pos = buf.readBlockPos();
		type = buf.readEnum(ScanType.class);
	}
	
	@Override
	public void encode(RegistryFriendlyByteBuf buf) {
		buf.writeBlockPos(pos);
		buf.writeEnum(type);
	}
	
	@Override
	public void receive(IPayloadContext context) {
		BlockEntity tile = context.player().level().getBlockEntity(pos);
		if (!(tile instanceof CADHolderTile)) return;
		((CADHolderTile) tile).setScanType(type);
	}
	
}
