package io.github.shiroha23.phi.capability;

import net.minecraft.world.item.ItemStack;
import vazkii.psi.api.cad.ICADData;
import vazkii.psi.api.cad.ISocketable;
import vazkii.psi.api.internal.Vector3;
import vazkii.psi.common.item.base.ModDataComponents;
import vazkii.psi.common.item.data.CADDataValue;

import java.util.List;

/**
 * CAD data of the virtual CAD used by MPUs. Stored in Psi's CAD data component
 * on the stack.
 */
public class MPUCADData implements ICADData, ISocketable {

	public final ItemStack stack;

	public MPUCADData(ItemStack stack) {
		this.stack = stack;
	}

	CADDataValue data() {
		return stack.getOrDefault(ModDataComponents.CAD_DATA.get(), CADDataValue.EMPTY);
	}

	void setData(CADDataValue data) {
		stack.set(ModDataComponents.CAD_DATA.get(), data);
	}

	@Override
	public boolean isSocketSlotAvailable(int slot) {
		return false;
	}

	@Override
	public ItemStack getBulletInSocket(int slot) {
		return ItemStack.EMPTY;
	}

	@Override
	public void setBulletInSocket(int slot, ItemStack bullet) {}

	@Override
	public int getSelectedSlot() {
		return 0;
	}

	@Override
	public void setSelectedSlot(int slot) {}

	@Override
	public int getTime() {
		return data().time();
	}

	@Override
	public void setTime(int time) {
		setData(data().withTime(time));
	}

	@Override
	public int getBattery() {
		return 0;
	}

	@Override
	public void setBattery(int battery) {}

	@Override
	public Vector3 getSavedVector(int memorySlot) {
		List<Vector3> vectors = data().vectors();
		if (memorySlot < 0 || memorySlot >= vectors.size()) return Vector3.zero.copy();
		return vectors.get(memorySlot).copy();
	}

	@Override
	public void setSavedVector(int memorySlot, Vector3 value) {
		setData(data().withSavedVector(memorySlot, value));
	}

}
