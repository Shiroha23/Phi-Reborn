package io.github.shiroha23.phi.spell.operator.number;

import io.github.shiroha23.phi.spell.ITooltipPiece;
import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.shiroha23.phi.Phi;
import io.github.shiroha23.phi.spell.Errors;
import io.github.shiroha23.phi.spell.Param;
import io.github.shiroha23.phi.spell.param.ReferenceParam;
import io.github.shiroha23.phi.util.ISidedResult;
import io.github.shiroha23.phi.util.ParamHelper;
import io.github.shiroha23.phi.util.RenderHelper;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import vazkii.psi.api.spell.*;
import vazkii.psi.api.spell.SpellParam.ArrowType;
import vazkii.psi.api.spell.SpellParam.Side;
import vazkii.psi.api.spell.param.ParamNumber;
import vazkii.psi.api.spell.piece.PieceOperator;

import java.util.List;

public class DivModOperator extends PieceOperator implements ITooltipPiece {
	
	public SpellParam<Number> a, b;
	public ReferenceParam div, mod;
	
	public DivModOperator(Spell spell) {
		super(spell);
	}
	
	@Override
	public void initParams() {
		addParam(a = new ParamNumber(SpellParam.GENERIC_NAME_NUMBER1, SpellParam.RED, false, false));
		addParam(b = new ParamNumber(SpellParam.GENERIC_NAME_NUMBER2, SpellParam.GREEN, false, false));
		addParam(div = new ReferenceParam(Param.div.name, SpellParam.RED, true, true, ArrowType.NONE));
		addParam(mod = new ReferenceParam(Param.mod.name, SpellParam.GREEN, true, true, ArrowType.NONE));
	}
	
	@Override
	public void addToTooltipAfterShift(List<Component> tooltip, Consumer<List<Component>> defaultTooltip) {
		ParamHelper.outputTooltip(this, defaultTooltip, tooltip);
	}
	
	@Override
	public Class<?> getEvaluationType() {
		return Double.class;
	}
	
	@Override
	public boolean isInputSide(Side side) {
		return paramSides.get(a) == side || paramSides.get(b) == side;
	}
	
	@Override
	public Object execute(SpellContext context) throws SpellRuntimeException {
		Double av = getParamValue(context, a).doubleValue();
		Double bv = getParamValue(context, b).doubleValue();
		if (bv == 0) Errors.runtime(SpellRuntimeException.DIVIDE_BY_ZERO);
		return new Result(av, bv, paramSides.get(div), paramSides.get(mod));
	}
	
	public static class Result implements ISidedResult {
		
		public final Double div, mod;
		public final SpellParam.Side sdiv, smod;
		
		public Result(double a, double b, Side sdiv, Side smod) {
			div = Math.floor(a / b);
			mod = a % b;
			this.sdiv = sdiv;
			this.smod = smod;
		}
		
		@Override
		public Object get(Side side) throws SpellRuntimeException {
			if (side == sdiv) return div;
			if (side == smod) return mod;
			Errors.runtime(SpellCompilationException.INVALID_PARAM);
			return null;
		}
		
	}
	
}
