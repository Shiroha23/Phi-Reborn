package io.github.shiroha23.phi.util;

import io.github.shiroha23.phi.Phi;
import net.minecraft.resources.ResourceLocation;

public enum RedstoneMode {
	
	always, enable, disable, pulse;
	
	public static final ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(Phi.modId, "textures/gui/redstone_mode.png");
	
	public boolean isActive(boolean prev, boolean cur) {
		if (this == always) return true;
		if (this == pulse) return cur && !prev;
		return cur == (this == enable);
	}
	
}
