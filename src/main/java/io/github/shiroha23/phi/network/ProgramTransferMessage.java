package io.github.shiroha23.phi.network;

import io.github.shiroha23.phi.util.IProgramTransferTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import vazkii.psi.api.internal.VanillaPacketDispatcher;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.common.block.tile.TileProgrammer;

import java.util.UUID;

public class ProgramTransferMessage implements Message {
	
	final BlockPos pos;
	final Direction dir;
	
	public ProgramTransferMessage(BlockPos pos, Direction dir) {
		this.pos = pos;
		this.dir = dir;
	}
	
	public ProgramTransferMessage(RegistryFriendlyByteBuf buf) {
		pos = buf.readBlockPos();
		dir = Direction.from3DDataValue(buf.readInt());
	}
	
	@Override
	public void encode(RegistryFriendlyByteBuf buf) {
		buf.writeBlockPos(pos);
		buf.writeInt(dir.get3DDataValue());
	}
	
	@Override
	public void receive(IPayloadContext context) {
		Player player = context.player();
		if (!player.level().isLoaded(pos) || player.distanceToSqr(Vec3.atCenterOf(pos)) > 64) return;
		BlockEntity a = player.level().getBlockEntity(pos);
		BlockEntity b = player.level().getBlockEntity(pos.relative(dir));
		Spell spell;
		if (a instanceof TileProgrammer) {
			Spell tmp = ((TileProgrammer) a).spell;
			if (tmp != null) spell = tmp.copy();
			else spell = null;
		} else if (a instanceof IProgramTransferTarget) {
			spell = ((IProgramTransferTarget) a).getSpell();
		} else return;
		if (spell != null) spell.uuid = UUID.randomUUID(); // Ensure we don't accidentally cause a cache collision
		if (b instanceof TileProgrammer) {
			((TileProgrammer) b).spell = spell;
			((TileProgrammer) b).onSpellChanged();
			VanillaPacketDispatcher.dispatchTEToNearbyPlayers(b);
		} else if (b instanceof IProgramTransferTarget) {
			((IProgramTransferTarget) b).setSpell(player, spell);
		}
	}
	
}
