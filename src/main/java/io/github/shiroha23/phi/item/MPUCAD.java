package io.github.shiroha23.phi.item;

import io.github.shiroha23.phi.block.MPUBlock;
import io.github.shiroha23.phi.capability.MPUCADData;
import io.github.shiroha23.phi.spell.Errors;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import vazkii.psi.api.PsiAPI;
import vazkii.psi.api.cad.EnumCADComponent;
import vazkii.psi.api.cad.EnumCADStat;
import vazkii.psi.api.cad.ICAD;
import vazkii.psi.api.cad.ICADColorizer;
import vazkii.psi.api.cad.ICADData;
import vazkii.psi.api.internal.Vector3;
import vazkii.psi.api.spell.SpellRuntimeException;
import vazkii.psi.api.spell.piece.PieceCraftingTrick;


public class MPUCAD extends Item implements ICAD {
	
	public static final String id = MPUBlock.id + ".cad";
	public static MPUCAD instance;
	
	public static int savedVectors = 1;
	
	MPUCAD() {
		super(new Properties());
	}
	
	public MPUCADData getData(ItemStack stack) {
		return new MPUCADData(stack);
	}
	
	@Override
	public ItemStack getComponentInSlot(ItemStack stack, EnumCADComponent type) {
		return ItemStack.EMPTY;
	}
	
	@Override
	public int getStatValue(ItemStack stack, EnumCADStat stat) {
		if (stat == EnumCADStat.EFFICIENCY) return 100;
		if (stat == EnumCADStat.POTENCY) return 80;
		if (stat == EnumCADStat.COMPLEXITY) return 40;
		if (stat == EnumCADStat.PROJECTION) return 3;
		if (stat == EnumCADStat.BANDWIDTH) return 9;
		if (stat == EnumCADStat.SAVED_VECTORS) return savedVectors;
		return 0;
	}
	
	@Override
	public int getStoredPsi(ItemStack stack) {
		return 0;
	}
	
	@Override
	public void regenPsi(ItemStack stack, int psi) {
	}
	
	@Override
	public int consumePsi(ItemStack stack, int psi) {
		return psi;
	}
	
	@Override
	public int getMemorySize(ItemStack stack) {
		return savedVectors;
	}
	
	@Override
	public void setStoredVector(ItemStack stack, int memorySlot, Vector3 vec) throws SpellRuntimeException {
		if (memorySlot < 0 || memorySlot >= savedVectors) {
			Errors.runtime(SpellRuntimeException.MEMORY_OUT_OF_BOUNDS);
		}
		getData(stack).setSavedVector(memorySlot, vec);
	}
	
	@Override
	public Vector3 getStoredVector(ItemStack stack, int memorySlot) throws SpellRuntimeException {
		if (memorySlot < 0 || memorySlot >= savedVectors) {
			Errors.runtime(SpellRuntimeException.MEMORY_OUT_OF_BOUNDS);
		}
		return getData(stack).getSavedVector(memorySlot);
	}
	
	@Override
	public int getTime(ItemStack stack) {
		return getData(stack).getTime();
	}
	
	public void setTime(ItemStack stack, int time) {
		ICADData data = getData(stack);
		data.setTime(time);
	}
	
	@Override
	public void incrementTime(ItemStack stack) {
		ICADData data = getData(stack);
		data.setTime(data.getTime() + 1);
	}
	
	@Override
	public int getSpellColor(ItemStack stack) {
		return ICADColorizer.DEFAULT_SPELL_COLOR;
	}
	
	@Override
	public boolean craft(ItemStack cad, Player entity, PieceCraftingTrick trick) {
		// MPUs can't craft
		return false;
	}
	
}
