package io.github.shiroha23.phi.block.tile;

import io.github.shiroha23.phi.cable.ICableConnected;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import vazkii.psi.api.internal.Vector3;

public class VSUTile extends BlockEntity implements ICableConnected {
	
	public static BlockEntityType<VSUTile> type;
	
	public static final String tagVector = "vector";
	
	private Vector3 vector = Vector3.zero;
	
	public VSUTile(BlockPos pos, BlockState state) {
		super(type, pos, state);
	}
	
	public Vector3 getVector() {
		return vector.copy();
	}
	
	public void setVector(Vector3 value) {
		vector = value;
		setChanged();
	}
	
	@Override
	protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
		super.loadAdditional(nbt, registries);
		ListTag list = nbt.getList(tagVector, CompoundTag.TAG_DOUBLE);
		vector = new Vector3(list.getDouble(0), list.getDouble(1), list.getDouble(2));
	}
	
	@Override
	protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
		super.saveAdditional(nbt, registries);
		ListTag list = new ListTag();
		list.add(DoubleTag.valueOf(vector.x));
		list.add(DoubleTag.valueOf(vector.y));
		list.add(DoubleTag.valueOf(vector.z));
		nbt.put(tagVector, list);
	}
	
	@Override
	public boolean isController() {
		return true;
	}
	
}
