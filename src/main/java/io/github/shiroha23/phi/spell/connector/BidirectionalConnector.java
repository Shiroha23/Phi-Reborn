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
import vazkii.psi.api.spell.SpellParam.Side;
import vazkii.psi.api.spell.param.ParamAny;

public class BidirectionalConnector extends SpellPiece implements IGenericRedirector {
	
public static final ResourceLocation hintTexture = ResourceLocation.fromNamespaceAndPath(Phi.modId,
			"spell/connector_bidirectional_hint");
	
	public ParamAny a, b;
	
	public BidirectionalConnector(Spell spell) {
		super(spell);
	}
	
	@Override
	public void initParams() {
		addParam(a = new ParamAny(Param.fromTo.name, SpellParam.GRAY, false));
		addParam(b = new ParamAny(Param.toFrom.name, SpellParam.PURPLE, false));
	}
	
	@Override
	public Side remapSide(Side side) {
		if (side.getOpposite() == paramSides.get(a)) return paramSides.get(b);
		if (side.getOpposite() == paramSides.get(b)) return paramSides.get(a);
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
	
}
