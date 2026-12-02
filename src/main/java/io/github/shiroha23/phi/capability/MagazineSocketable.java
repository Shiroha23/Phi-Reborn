package io.github.shiroha23.phi.capability;

import io.github.shiroha23.phi.item.PhiDataComponents;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import vazkii.psi.api.cad.ISocketable;
import vazkii.psi.api.spell.ISpellAcceptor;

public class MagazineSocketable implements ISocketable {

	final ItemStack item;

	public int slots;

	public MagazineSocketable(ItemStack item, int slots) {
		this.item = item;
		this.slots = slots;
	}

	@Override
	public boolean isSocketSlotAvailable(int slot) {
		return slot >= 0 && slot < slots;
	}

	@Override
	public ItemStack getBulletInSocket(int slot) {
		if (!isSocketSlotAvailable(slot)) return ItemStack.EMPTY;
		ItemContainerContents contents = item.getOrDefault(PhiDataComponents.magazineBullets.get(),
				ItemContainerContents.EMPTY);
		if (slot >= contents.getSlots()) return ItemStack.EMPTY;
		return contents.getStackInSlot(slot).copy();
	}

	@Override
	public void setBulletInSocket(int slot, ItemStack bullet) {
		if (!isSocketSlotAvailable(slot)) return;
		ItemContainerContents contents = item.getOrDefault(PhiDataComponents.magazineBullets.get(),
				ItemContainerContents.EMPTY);
		NonNullList<ItemStack> list = NonNullList.withSize(slots, ItemStack.EMPTY);
		contents.copyInto(list);
		list.set(slot, bullet.copy());
		item.set(PhiDataComponents.magazineBullets.get(), ItemContainerContents.fromItems(list));
	}

	// TODO consider allowing selecting slots and using programmer

	@Override
	public int getSelectedSlot() {
		// not applicable
		return 0;
	}

	@Override
	public void setSelectedSlot(int slot) {
		// not applicable
	}

	@Override
	public int getLastSlot() {
		return slots - 1;
	}

	@Override
	public boolean isItemValid(int slot, ItemStack bullet) {
		return isSocketSlotAvailable(slot) && ISpellAcceptor.isContainer(bullet);
	}

}
