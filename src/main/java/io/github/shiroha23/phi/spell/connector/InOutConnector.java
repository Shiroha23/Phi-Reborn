package io.github.shiroha23.phi.spell.connector;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.shiroha23.phi.Phi;
import io.github.shiroha23.phi.spell.Param;
import io.github.shiroha23.phi.util.ParamHelper;
import io.github.shiroha23.phi.util.RenderHelper;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import vazkii.psi.api.spell.*;
import vazkii.psi.api.spell.SpellParam.Any;
import vazkii.psi.api.spell.SpellParam.ArrowType;
import vazkii.psi.api.spell.SpellParam.Side;
import vazkii.psi.api.spell.param.ParamAny;

public class InOutConnector extends SpellPiece implements IGenericRedirector {
	
	public ParamAny from, bidir, to;
	
	public InOutConnector(Spell spell) {
		super(spell);
	}
	
	@Override
	public void addToMetadata(SpellMetadata meta) throws SpellCompilationException {
		meta.addStat(EnumSpellStat.COMPLEXITY, 1);
	}
	
	@Override
	public void initParams() {
		addParam(from = new ParamAny(Param.from.name, SpellParam.GRAY, false));
		addParam(bidir = new ParamAny(Param.fromTo.name, SpellParam.PURPLE, false));
		addParam(to = new ParamAny(Param.to.name, SpellParam.PURPLE, false, ArrowType.NONE));
	}
	
	@Override
	public Side remapSide(Side side) {
		if (side.getOpposite() == paramSides.get(bidir)) return paramSides.get(from);
		if (side.getOpposite() == paramSides.get(to)) return paramSides.get(bidir);
		return Side.OFF;
	}
	
	@Override
	public String getSortingName() {
		return "00000000000";
	}
	
	@Override
	public EnumPieceType getPieceType() {
		return EnumPieceType.CONNECTOR;
	}
	
	@Override
	public Class<?> getEvaluationType() {
		return Any.class;
	}
	
	@Override
	public Object evaluate() throws SpellCompilationException {
		return null;
	}
	
	@Override
	public Object execute(SpellContext context) throws SpellRuntimeException {
		return null;
	}
	
	@Override
	public boolean isInputSide(Side side) {
		return paramSides.get(from) == side || paramSides.get(bidir) == side;
	}
	
}
