package io.github.shiroha23.phi.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import vazkii.psi.api.spell.SpellParam;
import vazkii.psi.api.spell.SpellPiece;
import vazkii.psi.client.render.spell.SpellPieceRenderer;

import java.util.List;

@Mixin(value = SpellPieceRenderer.class, remap = false)
public interface SpellPieceRendererAccessor {

	@Invoker("drawParam")
	static void phi$drawParam(PoseStack ms, VertexConsumer buffer, int light, SpellParam.Side side, int color,
			SpellParam.ArrowType arrowType, float percent) {
		throw new AssertionError();
	}

	@Invoker("drawParam")
	static void phi$drawParam(SpellPiece piece, PoseStack ms, VertexConsumer buffer, int light,
			SpellParam<?> param) {
		throw new AssertionError();
	}

	@Invoker("addToTooltipAfterShift")
	static void phi$addToTooltipAfterShift(SpellPiece piece, List<Component> tooltip) {
		throw new AssertionError();
	}

}
