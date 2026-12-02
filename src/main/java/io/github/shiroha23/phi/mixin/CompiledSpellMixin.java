package io.github.shiroha23.phi.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.shiroha23.phi.block.tile.MPUTile.MPUCaster;
import io.github.shiroha23.phi.spell.error.PropagatingSpellRuntimeException;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.psi.api.internal.IInternalMethodHandler;
import vazkii.psi.api.internal.IPlayerData;
import vazkii.psi.api.spell.CompiledSpell;
import vazkii.psi.api.spell.CompiledSpell.Action;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.api.spell.SpellPiece;
import vazkii.psi.api.spell.SpellRuntimeException;

@Mixin(value = CompiledSpell.class, remap = false)
public class CompiledSpellMixin {
	
	private static final ThreadLocal<SpellRuntimeException> phi$exception = new ThreadLocal<>();
	
	@Redirect(method = "safeExecute", at = @At(value = "INVOKE", target = "Lvazkii/psi/api/internal/IInternalMethodHandler;sendSpellError(Lnet/minecraft/world/entity/player/Player;II)V"))
	private void phi$errorPos(IInternalMethodHandler handler, Player player, int x, int y) {
		if (phi$exception.get() instanceof PropagatingSpellRuntimeException e) {
			x = e.x + 1;
			y = e.y + 1;
		}
		phi$exception.remove();
		handler.sendSpellError(player, x, y);
	}
	
	@Inject(method = "safeExecute", at = @At(value = "INVOKE", target = "Lvazkii/psi/api/spell/SpellContext;shouldSuppressErrors()Z"))
	private void phi$failExecute(SpellContext context, CallbackInfo callback, @Local SpellRuntimeException e) {
		// assume this is called if and only if an error occurs
		phi$exception.set(e);
		if (context.caster instanceof MPUCaster caster) {
			caster.fail();
		}
	}
	
	@Redirect(method = "execute", at = @At(value = "INVOKE", target = "Lvazkii/psi/api/spell/CompiledSpell$Action;execute(Lvazkii/psi/api/internal/IPlayerData;Lvazkii/psi/api/spell/SpellContext;)V"))
	private void phi$executeAction(Action action, IPlayerData data, SpellContext context)
			throws SpellRuntimeException {
		try {
			action.execute(data, context);
		} catch (SpellRuntimeException e) {
			SpellPiece piece = action.piece;
			boolean suppress = context.cspell.metadata.getFlag(PropagatingSpellRuntimeException.suppressFlag(piece));
			PropagatingSpellRuntimeException pe = e instanceof PropagatingSpellRuntimeException p ? p : null;
			if (pe != null && pe.rethrown) throw e;
			if (pe != null && (pe.propagate || suppress)) context.evaluatedObjects[piece.x][piece.y] = e;
			else if (suppress) context.evaluatedObjects[piece.x][piece.y] = new PropagatingSpellRuntimeException(
					e.getMessage(), piece.x, piece.y, false, false);
			else throw e;
		}
	}
	
}
