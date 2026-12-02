package io.github.shiroha23.phi.client.piece;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.shiroha23.phi.Phi;
import io.github.shiroha23.phi.spell.operator.number.DivModOperator;
import io.github.shiroha23.phi.spell.operator.text.SplitTextAtOperator;
import io.github.shiroha23.phi.spell.operator.text.SplitTextOperator;
import io.github.shiroha23.phi.spell.operator.vector.SplitVectorOperator;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import vazkii.psi.api.spell.SpellParam;
import vazkii.psi.api.spell.SpellParam.Side;
import vazkii.psi.api.spell.SpellPiece;

import java.util.function.BiConsumer;

/**
 * Renderers for operators that draw lines connecting their inputs and outputs.
 */
public class OperatorRenderers {

	public static void register() {
		PieceRenderers.register(DivModOperator.class, lines(Phi.location("spell/operator_div_mod_lines"),
				(piece, line) -> {
					line.accept(piece.a, 0xFFFFFF);
					line.accept(piece.b, 0xFFFFFF);
					line.accept(piece.div, piece.div.color);
					line.accept(piece.mod, piece.mod.color);
				}));
		PieceRenderers.register(SplitTextOperator.class, lines(Phi.location("spell/operator_split_text_lines"),
				(piece, line) -> {
					line.accept(piece.text, 0xFFFFFF);
					line.accept(piece.position, 0xFFFFFF);
					line.accept(piece.before, piece.before.color);
					line.accept(piece.after, piece.after.color);
				}));
		PieceRenderers.register(SplitTextAtOperator.class, lines(Phi.location("spell/operator_split_text_at_lines"),
				(piece, line) -> {
					line.accept(piece.text, 0xFFFFFF);
					line.accept(piece.at, 0xFFFFFF);
					line.accept(piece.before, piece.before.color);
					line.accept(piece.after, piece.after.color);
				}));
		PieceRenderers.register(SplitVectorOperator.class, lines(Phi.location("spell/operator_split_vector_lines"),
				(piece, line) -> {
					line.accept(piece.vector, 0xFFFFFF);
					line.accept(piece.outX, piece.outX.color);
					line.accept(piece.outY, piece.outY.color);
					line.accept(piece.outZ, piece.outZ.color);
				}));
	}

	interface LineSource<T extends SpellPiece> {

		void lines(T piece, BiConsumer<SpellParam<?>, Integer> line);

	}

	static <T extends SpellPiece> PieceRenderer<T> lines(ResourceLocation texture, LineSource<T> source) {
		return new PieceRenderer<>() {

			@Override
			public void drawAdditional(T piece, PoseStack ms, MultiBufferSource buffers, int light) {
				source.lines(piece, (param, color) -> drawLine(ms, buffers, light, texture, color,
						piece.paramSides.get(param)));
			}

		};
	}

	static void drawLine(PoseStack ms, MultiBufferSource buffers, int light, ResourceLocation texture, int color,
			Side side) {
		if (side == null || !side.isEnabled()) return;
		float minU = (side == Side.LEFT || side == Side.BOTTOM) ? 0.5f : 0;
		float minV = (side == Side.TOP || side == Side.BOTTOM) ? 0.5f : 0;
		PieceRenderers.quad(PieceRenderers.atlasBuffer(buffers, texture), ms, minU, minV, minU + 0.5f, minV + 0.5f,
				color, light);
	}

}
