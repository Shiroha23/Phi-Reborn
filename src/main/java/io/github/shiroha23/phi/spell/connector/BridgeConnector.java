package io.github.shiroha23.phi.spell.connector;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.shiroha23.phi.Phi;
import io.github.shiroha23.phi.util.IWarpRedirector;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderStateShard.ShaderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import vazkii.psi.api.PsiAPI;
import vazkii.psi.api.spell.*;
import vazkii.psi.common.spell.other.PieceConnector;
import vazkii.psi.api.spell.SpellParam.Any;
import vazkii.psi.api.spell.SpellParam.ArrowType;
import vazkii.psi.api.spell.SpellParam.Side;
import vazkii.psi.api.spell.param.ParamAny;

import static com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS;

public class BridgeConnector extends SpellPiece implements IWarpRedirector {
	
	public ParamAny direction;
	
	public BridgeConnector(Spell spell) {
		super(spell);
	}
	
	@Override
	public void initParams() {
		addParam(direction = new ParamAny(SpellParam.GENERIC_NAME_DIRECTION, SpellParam.GRAY, true));
	}
	
	@Override
	public void addToMetadata(SpellMetadata meta) throws SpellCompilationException {
		meta.addStat(EnumSpellStat.COMPLEXITY, 1);
	}
	
	@Override
	public boolean isInputSide(SpellParam.Side side) {
		return false;
	}
	
	@Override
	public SpellPiece redirect(Side side) {
		if (paramSides.get(direction) != Side.OFF) side = paramSides.get(direction);
		PieceConnector connector = new PieceConnector(spell);
		connector.paramSides.put(connector.target, side);
		connector.x = x + side.offx;
		connector.y = y + side.offy;
		return connector;
	}
	
	@Override
	public int getParamArrowCount(Side side) {
		if (paramSides.get(direction).isEnabled()) return super.getParamArrowCount(side);
		if (!side.isEnabled()) return 0;
		SpellPiece nb = spell.grid.getPieceAtSideSafely(x, y, side.getOpposite());
		return nb != null && nb.isInputSide(side) ? 1 : 0;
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
