package io.github.shiroha23.phi.client.piece;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import vazkii.psi.api.spell.SpellPiece;

/**
 * Client-side rendering hooks for Phi spell pieces. Psi's renderer no longer
 * delegates to the piece, so these are invoked through a mixin into Psi's
 * SpellPieceRenderer.
 */
public interface PieceRenderer<T extends SpellPiece> {

	/**
	 * Draws on top of the piece background, before the parameter arrows.
	 */
	default void drawAdditional(T piece, PoseStack ms, MultiBufferSource buffers, int light) {}

	/**
	 * Draws the parameter arrows.
	 *
	 * @return true if the default parameter rendering should be skipped
	 */
	default boolean drawParams(T piece, PoseStack ms, MultiBufferSource buffers, int light) {
		return false;
	}

}
