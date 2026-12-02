package io.github.shiroha23.phi.spell.operator.vector;

import io.github.shiroha23.phi.spell.ITooltipPiece;
import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.shiroha23.phi.Phi;
import io.github.shiroha23.phi.spell.Errors;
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
import vazkii.psi.api.internal.Vector3;
import vazkii.psi.api.spell.*;
import vazkii.psi.api.spell.SpellParam.ArrowType;
import vazkii.psi.api.spell.SpellParam.Side;
import vazkii.psi.api.spell.param.ParamVector;

import java.util.List;

public class SplitVectorOperator extends SpellPiece implements ITooltipPiece {
	
	public SpellParam<Vector3> vector;
	public ReferenceParam outX, outY, outZ;
	
	public SplitVectorOperator(Spell spell) {
		super(spell);
	}
	
	@Override
	public void initParams() {
		addParam(vector = new ParamVector(SpellParam.GENERIC_NAME_VECTOR, SpellParam.GRAY, false, false));
		addParam(outX = new ReferenceParam(SpellParam.GENERIC_NAME_X, SpellParam.RED, true, true, ArrowType.NONE));
		addParam(outY = new ReferenceParam(SpellParam.GENERIC_NAME_Y, SpellParam.GREEN, true, true, ArrowType.NONE));
		addParam(outZ = new ReferenceParam(SpellParam.GENERIC_NAME_Z, SpellParam.BLUE, true, true, ArrowType.NONE));
	}
	
	@Override
	public void addToTooltipAfterShift(List<Component> tooltip, Consumer<List<Component>> defaultTooltip) {
		ParamHelper.outputTooltip(this, defaultTooltip, tooltip);
	}
	
	@Override
	public void addToMetadata(SpellMetadata meta) throws SpellCompilationException {
		int components = 0;
		if (paramSides.get(outX).isEnabled()) components++;
		if (paramSides.get(outY).isEnabled()) components++;
		if (paramSides.get(outZ).isEnabled()) components++;
		meta.addStat(EnumSpellStat.COMPLEXITY, components);
		if (components > 1) meta.addStat(EnumSpellStat.COMPLEXITY, 1);
	}
	
	@Override
	public EnumPieceType getPieceType() {
		return EnumPieceType.OPERATOR;
	}
	
	@Override
	public Class<?> getEvaluationType() {
		return Double.class;
	}
	
	@Override
	public Object evaluate() throws SpellCompilationException {
		return null;
	}
	
	@Override
	public Object execute(SpellContext context) throws SpellRuntimeException {
		return new Result(getNotNullParamValue(context, vector), paramSides.get(outX), paramSides.get(outY),
				paramSides.get(outZ));
	}
	
	public static class Result implements ISidedResult {
		
		public final Vector3 value;
		public final SpellParam.Side x, y, z;
		
		public Result(Vector3 value, SpellParam.Side x, SpellParam.Side y, SpellParam.Side z) {
			this.value = value;
			this.x = x;
			this.y = y;
			this.z = z;
		}
		
		@Override
		public Object get(Side side) throws SpellRuntimeException {
			if (side == x) return value.x;
			if (side == y) return value.y;
			if (side == z) return value.z;
			Errors.runtime(SpellCompilationException.INVALID_PARAM);
			return null;
		}
		
	}
	
	@Override
	public boolean isInputSide(Side side) {
		return paramSides.get(vector) == side;
	}
	
}
