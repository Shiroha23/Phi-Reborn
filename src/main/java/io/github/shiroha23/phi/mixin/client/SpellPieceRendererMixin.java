package io.github.shiroha23.phi.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.shiroha23.phi.client.piece.PieceRenderer;
import io.github.shiroha23.phi.client.piece.PieceRenderers;
import io.github.shiroha23.phi.spell.ITooltipPiece;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.psi.api.spell.SpellPiece;
import vazkii.psi.client.render.spell.SpellPieceRenderer;

import java.util.List;

@Mixin(value = SpellPieceRenderer.class, remap = false)
public class SpellPieceRendererMixin {

	@Unique
	private static boolean phi$defaultTooltip;

	@Inject(method = "drawAdditional", at = @At("HEAD"))
	private static void phi$drawAdditional(SpellPiece piece, PoseStack ms, MultiBufferSource buffers, int light,
			CallbackInfo callback) {
		PieceRenderer<SpellPiece> renderer = PieceRenderers.get(piece);
		if (renderer != null) renderer.drawAdditional(piece, ms, buffers, light);
	}

	@Inject(method = "drawParams", at = @At("HEAD"), cancellable = true)
	private static void phi$drawParams(SpellPiece piece, PoseStack ms, MultiBufferSource buffers, int light,
			CallbackInfo callback) {
		PieceRenderer<SpellPiece> renderer = PieceRenderers.get(piece);
		if (renderer != null && renderer.drawParams(piece, ms, buffers, light)) callback.cancel();
	}

	@Inject(method = "addToTooltipAfterShift", at = @At("HEAD"), cancellable = true)
	private static void phi$addToTooltipAfterShift(SpellPiece piece, List<Component> tooltip,
			CallbackInfo callback) {
		if (phi$defaultTooltip || !(piece instanceof ITooltipPiece custom)) return;
		callback.cancel();
		custom.addToTooltipAfterShift(tooltip, list -> {
			phi$defaultTooltip = true;
			try {
				SpellPieceRendererAccessor.phi$addToTooltipAfterShift(piece, list);
			} finally {
				phi$defaultTooltip = false;
			}
		});
	}

}
