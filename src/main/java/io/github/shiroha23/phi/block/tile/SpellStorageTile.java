package io.github.shiroha23.phi.block.tile;

import io.github.shiroha23.phi.Phi;
import io.github.shiroha23.phi.util.IProgramTransferTarget;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import java.util.Arrays;
import java.util.Objects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import vazkii.psi.api.spell.Spell;

public class SpellStorageTile extends BlockEntity implements IProgramTransferTarget {
	
	public static BlockEntityType<SpellStorageTile> type;
	
	public static final String tagSpell = "spell_";
	public static final String tagSelectedSlot = "selected_slot";
	
	public static final int slots = 15;
	
	public Spell[] spells = new Spell[slots];
	
	public int selectedSlot = 0;
	
	public SpellStorageTile(BlockPos pos, BlockState state) {
		super(type, pos, state);
	}
	
	@Override
	public BlockPos getPosition() {
		return worldPosition;
	}
	
	@Override
	public Spell getSpell() {
		return spells[selectedSlot];
	}
	
	@Override
	public void setSpell(Player player, Spell spell) {
		spells[selectedSlot] = spell;
		setChanged();
	}
	
	@Override
	public boolean hasSlots() {
		return true;
	}
	
	@Override
	public List<Integer> getSlots() {
		return Stream.iterate(0, x -> x + 1).limit(slots).collect(Collectors.toList());
	}
	
	@Override
	public List<ResourceLocation> getSlotIcons() {
		return Stream.iterate(0, x -> x + 1).limit(slots)
				.map(x -> ResourceLocation.fromNamespaceAndPath(Phi.modId, "textures/gui/signs/spell_storage_" + x + ".png"))
				.collect(Collectors.toList());
	}
	
	@Override
	public void selectSlot(int id) {
		if (id < 0 || id >= slots) return;
		selectedSlot = id;
		setChanged();
	}
	
	@Override
	protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
		super.loadAdditional(nbt, registries);
		for (int i = 0; i < slots; i++) {
			spells[i] = Spell.createFromNBT(nbt.getCompound(tagSpell + i));
		}
		selectedSlot = nbt.getInt(tagSelectedSlot);
	}
	
	@Override
	protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
		super.saveAdditional(nbt, registries);
		for (int i = 0; i < slots; i++) {
			CompoundTag spellNbt = new CompoundTag();
			if (spells[i] != null) spells[i].writeToNBT(spellNbt);
			nbt.put(tagSpell + i, spellNbt);
		}
		nbt.putInt(tagSelectedSlot, selectedSlot);
	}
	
	/**
	 * Stores the spells on the dropped item, so breaking the block keeps them.
	 */
	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder components) {
		super.collectImplicitComponents(components);
		if (level == null || (selectedSlot == 0 && Arrays.stream(spells).allMatch(Objects::isNull))) return;
		CompoundTag nbt = new CompoundTag();
		saveAdditional(nbt, level.registryAccess());
		BlockEntity.addEntityType(nbt, getType());
		components.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(nbt));
	}
	
}
