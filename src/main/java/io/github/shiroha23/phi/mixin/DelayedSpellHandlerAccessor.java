package io.github.shiroha23.phi.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.common.core.handler.DelayedSpellHandler;

import java.util.Set;

@Mixin(value = DelayedSpellHandler.class, remap = false)
public interface DelayedSpellHandlerAccessor {
	
	@Accessor("CONTEXTS")
	static Set<SpellContext> phi$getContexts() {
		throw new AssertionError();
	}
	
}
