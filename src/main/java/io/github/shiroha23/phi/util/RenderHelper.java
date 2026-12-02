package io.github.shiroha23.phi.util;

import net.minecraft.world.item.ItemStack;
import net.minecraft.core.HolderLookup;
import org.jetbrains.annotations.Nullable;
import vazkii.psi.api.cad.CADComponentLookup;
import vazkii.psi.api.cad.ICADColorizer;

public class RenderHelper {
	
	public static int getColorForColorizer(@Nullable HolderLookup.Provider registries, ItemStack colorizer) {
		if (colorizer.isEmpty()) return ICADColorizer.DEFAULT_SPELL_COLOR;
		return CADComponentLookup.color(registries, colorizer);
	}
	
	public static int r(int color) {
		return (color >> 16) & 0xFF;
	}
	
	public static int g(int color) {
		return (color >> 8) & 0xFF;
	}
	
	public static int b(int color) {
		return color & 0xFF;
	}
	
	public static int a(int color) {
		return (color >> 24) & 0xFF;
	}
	
}
