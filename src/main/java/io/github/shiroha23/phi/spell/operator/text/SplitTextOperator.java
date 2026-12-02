package io.github.shiroha23.phi.spell.operator.text;

import io.github.shiroha23.phi.spell.ITooltipPiece;
import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.shiroha23.phi.Phi;
import io.github.shiroha23.phi.spell.Errors;
import io.github.shiroha23.phi.spell.Param;
import io.github.shiroha23.phi.spell.param.ReferenceParam;
import io.github.shiroha23.phi.spell.param.TextParam;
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

public class SplitTextOperator extends PieceOperator implements ITooltipPiece {
	
	public SpellParam<String> text;
	public SpellParam<Number> position;
	public ReferenceParam before, after;
	
	public SplitTextOperator(Spell spell) {
		super(spell);
	}
	
	@Override
	public void initParams() {
		addParam(text = new TextParam(Param.text.name, SpellParam.GRAY, false, false));
		addParam(position = new ParamNumber(SpellParam.GENERIC_NAME_POSITION, SpellParam.BLUE, false, false));
		addParam(before = new ReferenceParam(Param.before.name, SpellParam.RED, true, true, ArrowType.NONE));
		addParam(after = new ReferenceParam(Param.after.name, SpellParam.GREEN, true, true, ArrowType.NONE));
	}
	
	@Override
	public void addToTooltipAfterShift(List<Component> tooltip, Consumer<List<Component>> defaultTooltip) {
		ParamHelper.outputTooltip(this, defaultTooltip, tooltip);
	}
	
	@Override
	public Class<?> getEvaluationType() {
		return String.class;
	}
	
	@Override
	public boolean isInputSide(Side side) {
		return paramSides.get(text) == side || paramSides.get(position) == side;
	}
	
	@Override
	public Object execute(SpellContext context) throws SpellRuntimeException {
		String str = getParamValue(context, text);
		int pos = Math.min(str.length(), Math.max(0, getParamValue(context, position).intValue() - 1));
		return new Result(str, pos, paramSides.get(before), paramSides.get(after));
	}
	
	public static class Result implements ISidedResult {
		
		public final String before, after;
		public final SpellParam.Side sbefore, safter;
		
		public Result(String str, int pos, Side sbefore, Side safter) {
			before = str.substring(0, pos);
			after = str.substring(pos);
			this.sbefore = sbefore;
			this.safter = safter;
		}
		
		@Override
		public Object get(Side side) throws SpellRuntimeException {
			if (side == sbefore) return before;
			if (side == safter) return after;
			Errors.runtime(SpellCompilationException.INVALID_PARAM);
			return null;
		}
		
	}
	
}
