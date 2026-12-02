package io.github.shiroha23.phi.block.tile;

import com.mojang.authlib.GameProfile;
import io.github.shiroha23.phi.block.MPUBlock;
import io.github.shiroha23.phi.cable.ICableConnected;
import io.github.shiroha23.phi.item.MPUCAD;
import io.github.shiroha23.phi.spell.trick.evaluation.ReevaluateTrick;
import io.github.shiroha23.phi.spell.trick.marker.MoveMarkerTrick;
import io.github.shiroha23.phi.spell.trick.mpu.PsiTransferTrick;
import io.github.shiroha23.phi.util.IProgramTransferTarget;
import io.github.shiroha23.phi.util.IPsiAcceptor;
import io.github.shiroha23.phi.util.IWaveImpacted;
import io.github.shiroha23.phi.util.RedstoneMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import vazkii.psi.api.spell.*;
import vazkii.psi.common.item.base.ModDataComponents;
import vazkii.psi.common.item.data.CADDataValue;
import io.github.shiroha23.phi.mixin.DelayedSpellHandlerAccessor;

import java.lang.ref.WeakReference;
import java.util.Set;
import java.util.UUID;

public class MPUTile extends BlockEntity implements ICableConnected, IProgramTransferTarget, IWaveImpacted, IPsiAcceptor {
	
	public static BlockEntityType<MPUTile> type;
	
	public static final int complexityPerTick = 5;
	
	public static final Component statError = Component.translatable("psimisc.weak_cad");
	
	public static final String tagSpell = "spell";
	public static final String tagPsi = "psi";
	public static final String tagMessage = "message";
	public static final String tagNearbySpeech = "nearby_speech";
	public static final String tagComparatorSignal = "comparator_signal";
	public static final String tagSuccessCount = "success_count";
	public static final String tagRedstoneMode = "redstoneMode";
	public static final String tagCad = "cad";
	
	public Spell spell;
	public int psi;
	public Component message;
	public String nearbySpeech = "";
	public int comparatorSignal;
	public int successCount;
	public RedstoneMode redstoneMode = RedstoneMode.always;
	public boolean prevRedstoneSignal, redstoneSignal;
	
	public MPUCaster caster;
	public ItemStack cad = new ItemStack(MPUCAD.instance);
	
	public WeakReference<SpellContext> context;
	public int castDelay;
	
	public int prevPsi;
	
	public MPUTile(BlockPos pos, BlockState state) {
		super(type, pos, state);
	}
	
	@Override
	public BlockPos getPosition() {
		return worldPosition;
	}
	
	@Override
	public Spell getSpell() {
		return spell;
	}
	
	@Override
	public void setSpell(Player player, Spell to) {
		if (to == null) {
			spell = null;
		} else {
			spell = to.copy();
			spell.uuid = UUID.randomUUID();
		}
		message = null;
		successCount = 0;
		setChanged();
		level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 18);
	}
	
	@Override
	public void addPsi(int amount) {
		if (amount == 0) return;
		psi = Math.max(0, Math.min(getPsiCapacity(), psi + amount));
		setChanged();
		level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 18);
	}
	
	public int getPsiCapacity() {
		return 1000;
	}
	
	public void setTime(int time) {
		MPUCAD.instance.setTime(cad, time);
		setChanged();
	}
	
	@Override
	public void waveImpact(Float frequency, float focus) {
		addPsi(-Math.round(frequency * focus * 4));
		castDelay = Math.round(frequency * focus * 4);
	}
	
	public void setNearbySpeech(String to) {
		nearbySpeech = to;
		setChanged();
	}
	
	public void tick() {
		if (level.isClientSide) {
			if (psi < prevPsi) prevPsi = Math.max(psi, prevPsi - 25);
			else prevPsi = psi;
			return;
		}
		// TODO save CAD data changes when not casting
		MPUCAD.instance.incrementTime(cad);
		prevRedstoneSignal = redstoneSignal;
		redstoneSignal = level.hasNeighborSignal(getBlockPos());
		if (spell == null) return;
		if (caster == null) caster = new MPUCaster();
		caster.fix();
		if (castDelay > 0) {
			castDelay--;
			return;
		}
		if (!redstoneMode.isActive(prevRedstoneSignal, redstoneSignal)) return;
		boolean recast = context == null || context.get() == null
				|| !DelayedSpellHandlerAccessor.phi$getContexts().contains(context.get());
		if (recast) {
			SpellContext ctx = new SpellContext().setPlayer(caster).setSpell(spell);
			context = new WeakReference<>(ctx);
			if (!ctx.isValid()) return;
			if (!ctx.cspell.metadata.evaluateAgainst(cad)) {
				if (message != statError) {
					message = statError;
					setChanged();
					level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 18);
				}
				return;
			}
			int cost = ctx.cspell.metadata.getStat(EnumSpellStat.COST);
			if (cost == 0 && minCostFix(spell)) cost = 1;
			if (psi < cost) return;
			addPsi(-cost);
			castDelay = ctx.cspell.metadata.getStat(EnumSpellStat.COMPLEXITY) / complexityPerTick;
			if (ctx.cspell.metadata.getFlag(PsiTransferTrick.flag)) castDelay = Math.max(castDelay, 4);
			ctx.cspell.safeExecute(ctx);
			successCount++;
			setChanged();
		}
	}
	
	public boolean minCostFix(Spell spell) {
		for (SpellPiece[] pieces : spell.grid.gridData) {
			for (SpellPiece piece : pieces) {
				if (piece == null || piece.getPieceType() != EnumPieceType.TRICK) continue;
				try {
					SpellMetadata meta = new SpellMetadata();
					piece.addToMetadata(meta);
					if (meta.getStat(EnumSpellStat.PROJECTION) != 0) {
						String name = piece.getClass().getName();
						if (!name.equals("vazkii.psi.common.spell.trick.PieceTrickParticleTrail")
								&& !name.equals("vazkii.psi.common.spell.trick.PieceTrickPlaySound")
								&& !(piece instanceof MoveMarkerTrick) && !(piece instanceof ReevaluateTrick))
							return true;
					}
				} catch (SpellCompilationException e) {
				}
			}
		}
		return false;
	}
	
	@Override
	protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
		super.loadAdditional(nbt, registries);
		if (spell == null) spell = Spell.createFromNBT(nbt.getCompound(tagSpell));
		else spell.readFromNBT(nbt.getCompound(tagSpell));
		psi = nbt.getInt(tagPsi);
		cad = new ItemStack(MPUCAD.instance);
		if (nbt.contains(tagCad, CompoundTag.TAG_COMPOUND)) {
			CADDataValue.CODEC.parse(NbtOps.INSTANCE, nbt.getCompound(tagCad)).result()
					.ifPresent(data -> cad.set(ModDataComponents.CAD_DATA.get(), data));
		}
		if (caster != null) caster.getInventory().items.set(0, cad);
		message = null;
		if (nbt.contains(tagMessage, CompoundTag.TAG_STRING) && !nbt.getString(tagMessage).isEmpty()) {
			try {
				message = Component.Serializer.fromJson(nbt.getString(tagMessage), registries);
			} catch (Exception e) {
				message = null;
			}
		}
		nearbySpeech = nbt.getString(tagNearbySpeech);
		comparatorSignal = nbt.getInt(tagComparatorSignal);
		successCount = nbt.getInt(tagSuccessCount);
		int mode = nbt.getInt(tagRedstoneMode);
		redstoneMode = RedstoneMode.values()[mode >= 0 && mode < RedstoneMode.values().length ? mode : 0];
	}
	
	@Override
	protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
		super.saveAdditional(nbt, registries);
		CompoundTag spellNbt = new CompoundTag();
		if (spell != null) spell.writeToNBT(spellNbt);
		nbt.put(tagSpell, spellNbt);
		nbt.putInt(tagPsi, psi);
		CADDataValue.CODEC.encodeStart(NbtOps.INSTANCE,
				cad.getOrDefault(ModDataComponents.CAD_DATA.get(), CADDataValue.EMPTY)).result()
				.ifPresent(data -> nbt.put(tagCad, data));
		if (message != null) nbt.putString(tagMessage, Component.Serializer.toJson(message, registries));
		nbt.putString(tagNearbySpeech, nearbySpeech);
		nbt.putInt(tagComparatorSignal, comparatorSignal);
		nbt.putInt(tagSuccessCount, successCount);
		nbt.putInt(tagRedstoneMode, redstoneMode.ordinal());
	}
	
	@Override
	public ClientboundBlockEntityDataPacket getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}
	
	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		var nbt = new CompoundTag();
		saveAdditional(nbt, registries);
		return nbt;
	}
	
	@Override
	public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket packet, HolderLookup.Provider registries) {
		loadAdditional(packet.getTag(), registries);
	}
	
	@Override
	public boolean isController() {
		return false;
	}
	
	public class MPUCaster extends FakePlayer {
		
		private MPUCaster() {
			super((ServerLevel) MPUTile.this.level, new GameProfile(UUID.randomUUID(), "MPU"));
			getInventory().items.set(0, cad);
			refreshDimensions();
		}
		
		@Override
		public EntityDimensions getDefaultDimensions(Pose pose) {
			return super.getDefaultDimensions(pose).withEyeHeight(0);
		}
		
		@Override
		public Vec3 position() {
			return new Vec3(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5);
		}
		
		@Override
		public BlockPos blockPosition() {
			return worldPosition;
		}
		
		@Override
		public Vec3 getLookAngle() {
			return Vec3.atLowerCornerOf(MPUTile.this.getBlockState().getValue(MPUBlock.FACING).getNormal());
		}
		
		public void fix() {
			// MPU can't blink
			float yaw = MPUTile.this.getBlockState().getValue(MPUBlock.FACING).toYRot();
			absMoveTo(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, yaw, 0);
			yHeadRot = getYRot();
		}
		
		@Override
		public void sendSystemMessage(Component component, boolean bypassHidden) {
			sendMessage(component);
		}
		
		@Override
		public void sendSystemMessage(Component component) {
			sendMessage(component);
		}
		
		@Override
		public void sendChatMessage(OutgoingChatMessage message, boolean filter, ChatType.Bound bound) {
			sendMessage(message.content());
		}
		
		private void sendMessage(Component component) {
			message = component;
			setChanged();
			MPUTile.this.level.sendBlockUpdated(worldPosition, MPUTile.this.getBlockState(), MPUTile.this.getBlockState(), 18);
		}
		
		public void deductPsi(int amount, int cd) {
			addPsi(-amount);
			castDelay += cd;
		}
		
		public int getPsi() {
			return psi;
		}
		
		public int getMaxPsi() {
			return getPsiCapacity();
		}
		
		public void setComparatorSignal(int value) {
			comparatorSignal = Math.max(Math.min(value, 15), 0);
			setChanged();
			MPUTile.this.level.sendBlockUpdated(worldPosition, MPUTile.this.getBlockState(), MPUTile.this.getBlockState(), 3);
		}
		
		public void setTime(int time) {
			MPUTile.this.setTime(time);
		}
		
		public int getSuccessCount() {
			return successCount;
		}
		
		public String getNearbySpeech() {
			return nearbySpeech;
		}
		
		public void fail() {
			successCount = 0;
			setChanged();
		}
		
	}
	
}
