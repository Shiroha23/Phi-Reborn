package io.github.shiroha23.phi.block.tile;

import io.github.shiroha23.phi.Phi;
import io.github.shiroha23.phi.network.CADScanMessage;
import io.github.shiroha23.phi.network.Messages;
import io.github.shiroha23.phi.util.IProgramTransferTarget;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import vazkii.psi.api.capability.PsiCapabilities;
import vazkii.psi.api.cad.ISocketable;
import vazkii.psi.api.spell.ISpellAcceptor;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.common.item.ItemSpellDrive;

public class CADHolderTile extends BlockEntity implements IProgramTransferTarget {
	
	public static BlockEntityType<CADHolderTile> type;
	
	public static final String tagItem = "item";
	
	public ItemStack item = ItemStack.EMPTY;
	
	public ScanType scan = ScanType.none;
	public long scanTime;
	
	// Consider adding per-side selected slots and adding magazine compat
	
	public CADHolderTile(BlockPos pos, BlockState state) {
		super(type, pos, state);
	}
	
	public boolean hasItem() {
		return !item.isEmpty();
	}
	
	public void setItem(ItemStack stack) {
		item = stack;
		setChanged();
		level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 18);
	}
	
	public void removeItem() {
		setItem(ItemStack.EMPTY);
	}
	
	@Override
	public BlockPos getPosition() {
		return worldPosition;
	}
	
	@Override
	public Spell getSpell() {
		setScanType(ScanType.scan);
		if (item.getItem() instanceof ItemSpellDrive) return ItemSpellDrive.getSpell(item);
		ISpellAcceptor acceptor = PsiCapabilities.spellAcceptor(item);
		Spell spell = acceptor == null ? null : acceptor.getSpell();
		if (spell == null) {
			ISocketable socketable = PsiCapabilities.socketable(item);
			if (socketable != null) {
				acceptor = PsiCapabilities.spellAcceptor(socketable.getSelectedBullet());
				spell = acceptor == null ? null : acceptor.getSpell();
			}
		}
		return spell;
	}
	
	@Override
	public void setSpell(Player player, Spell spell) {
		setScanType(ScanType.reprogram);
		if (item.getItem() instanceof ItemSpellDrive) {
			ItemSpellDrive.setSpell(item, spell);
			setChanged();
			return;
		}
		ISpellAcceptor acceptor = PsiCapabilities.spellAcceptor(item);
		if (acceptor != null) {
			acceptor.setSpell(player, spell);
			setChanged();
		}
	}
	
	@Override
	public boolean hasSlots() {
		return ISocketable.isSocketable(item);
	}
	
	@Override
	public List<Integer> getSlots() {
		ISocketable socketable = PsiCapabilities.socketable(item);
		if (socketable == null) return null;
		return socketable.getRadialMenuSlots();
	}
	
	@Override
	public List<ResourceLocation> getSlotIcons() {
		ISocketable socketable = PsiCapabilities.socketable(item);
		if (socketable == null) return null;
		return socketable.getRadialMenuIcons();
	}
	
	@Override
	public void selectSlot(int id) {
		ISocketable socketable = PsiCapabilities.socketable(item);
		if (socketable != null) {
			socketable.setSelectedSlot(id);
			setChanged();
		}
	}
	
	public void setScanType(ScanType type) {
		if (level.isClientSide) {
			if (scan.ordinal() > type.ordinal()) return;
			if (scan == ScanType.none) {
				scanTime = System.currentTimeMillis();
			} else if (System.currentTimeMillis() > scanTime + 1000) {
				scanTime = 2 * System.currentTimeMillis() - scanTime - 2000;
			}
			scan = type;
		} else {
			CADScanMessage message = new CADScanMessage(worldPosition, type);
			Messages.sendToTracking(message, (net.minecraft.server.level.ServerLevel) level, new net.minecraft.world.level.ChunkPos(worldPosition));
		}
	}
	
	@Override
	protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
		super.loadAdditional(nbt, registries);
		item = ItemStack.parseOptional(registries, nbt.getCompound(tagItem));
	}
	
	@Override
	protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
		super.saveAdditional(nbt, registries);
		nbt.put(tagItem, item.saveOptional(registries));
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
	
	public enum ScanType {
		
		none(null), scan(ResourceLocation.fromNamespaceAndPath(Phi.modId, "textures/block/cad_holder_scan.png")),
		reprogram(ResourceLocation.fromNamespaceAndPath(Phi.modId, "textures/block/cad_holder_reprogram.png"));
		
		public final ResourceLocation texture;
		
		ScanType(ResourceLocation texture) {
			this.texture = texture;
		}
		
	}
	
}
