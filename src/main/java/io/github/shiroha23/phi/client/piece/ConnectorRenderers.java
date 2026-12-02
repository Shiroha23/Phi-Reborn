package io.github.shiroha23.phi.client.piece;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import io.github.shiroha23.phi.Phi;
import io.github.shiroha23.phi.spell.connector.BidirectionalConnector;
import io.github.shiroha23.phi.spell.connector.BridgeConnector;
import io.github.shiroha23.phi.spell.connector.ClockwiseConnector;
import io.github.shiroha23.phi.spell.connector.InOutConnector;
import io.github.shiroha23.phi.util.ParamHelper;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import vazkii.psi.api.spell.SpellParam;
import vazkii.psi.api.spell.SpellParam.ArrowType;
import vazkii.psi.api.spell.SpellParam.Side;
import vazkii.psi.api.spell.SpellPiece;

public class ConnectorRenderers {

	public static final ResourceLocation bidirectionalLines = Phi.location("spell/connector_bidirectional_lines");
	public static final ResourceLocation bidirectionalHint = Phi.location("spell/connector_bidirectional_hint");
	public static final ResourceLocation inOutHint = Phi.location("spell/connector_in_out_hint");
	public static final ResourceLocation bridgeLines = Phi.location("spell/connector_bridge_lines");

	public static void register() {
		PieceRenderers.register(BidirectionalConnector.class, new PieceRenderer<>() {

			@Override
			public void drawAdditional(BidirectionalConnector piece, PoseStack ms, MultiBufferSource buffers,
					int light) {
				Side a = piece.paramSides.get(piece.a), b = piece.paramSides.get(piece.b);
				if (!a.isEnabled() && !b.isEnabled()) drawHint(ms, buffers, light, bidirectionalHint);
				drawLine(ms, buffers, light, a, false, ParamHelper.connectorColor(piece, a, SpellParam.GRAY));
				drawLine(ms, buffers, light, a, true, ParamHelper.connectorColor(piece, b, SpellParam.PURPLE));
				drawLine(ms, buffers, light, b, false, ParamHelper.connectorColor(piece, a, SpellParam.GRAY));
				drawLine(ms, buffers, light, b, true, ParamHelper.connectorColor(piece, b, SpellParam.PURPLE));
			}

		});
		PieceRenderers.register(InOutConnector.class, new PieceRenderer<>() {

			@Override
			public void drawAdditional(InOutConnector piece, PoseStack ms, MultiBufferSource buffers, int light) {
				Side from = piece.paramSides.get(piece.from), bidir = piece.paramSides.get(piece.bidir),
						to = piece.paramSides.get(piece.to);
				if (!bidir.isEnabled() && (!from.isEnabled() || !to.isEnabled())) {
					drawHint(ms, buffers, light, inOutHint);
				}
				drawLine(ms, buffers, light, from, false, ParamHelper.connectorColor(piece, from, SpellParam.GRAY));
				drawLine(ms, buffers, light, bidir, false, ParamHelper.connectorColor(piece, from, SpellParam.GRAY));
				drawLine(ms, buffers, light, bidir, true, ParamHelper.connectorColor(piece, bidir, SpellParam.PURPLE));
				drawLine(ms, buffers, light, to, true, ParamHelper.connectorColor(piece, bidir, SpellParam.PURPLE));
			}

		});
		PieceRenderers.register(ClockwiseConnector.class, new PieceRenderer<>() {

			@Override
			public boolean drawParams(ClockwiseConnector piece, PoseStack ms, MultiBufferSource buffers,
					int light) {
				VertexConsumer buffer = PieceRenderers.programmerBuffer(buffers);
				for (Side side : Side.values()) {
					if (!piece.isInputSide(side)) continue;
					drawParam(piece, ms, buffer, light, side, SpellParam.GRAY);
				}
				return true;
			}

		});
		PieceRenderers.register(BridgeConnector.class, new PieceRenderer<>() {

			@Override
			public boolean drawParams(BridgeConnector piece, PoseStack ms, MultiBufferSource buffers, int light) {
				PieceRenderers.drawDefaultParams(piece, ms, buffers, light);
				// TODO draw on top of other pieces
				Side direction = piece.paramSides.get(piece.direction);
				if (direction.isEnabled()) {
					drawBridgeLine(ms, buffers, light, direction);
				} else {
					for (Side side : Side.values()) {
						if (!side.isEnabled()) continue;
						SpellPiece nb = piece.spell.grid.getPieceAtSideSafely(piece.x, piece.y, side.getOpposite());
						if (nb == null || !nb.isInputSide(side)) continue;
						drawBridgeLine(ms, buffers, light, side); // TODO use percent
						drawParam(piece, ms, PieceRenderers.programmerBuffer(buffers), light, side,
								piece.direction.color);
					}
				}
				return true;
			}

		});
	}

	/**
	 * Draws an input arrow on the given side, taking into account the arrows of the
	 * neighbouring piece.
	 */
	static void drawParam(SpellPiece piece, PoseStack ms, VertexConsumer buffer, int light, Side side, int color) {
		int index = 0, count = 1;
		SpellPiece neighbour = piece.spell.grid.getPieceAtSideSafely(piece.x, piece.y, side);
		if (neighbour != null) {
			int nbcount = neighbour.getParamArrowCount(side.getOpposite());
			if (side.asInt() > side.getOpposite().asInt()) index += nbcount;
			count += nbcount;
		}
		float percent = count > 1 ? (float) index / (count - 1) : 0.5f;
		PieceRenderers.drawParam(ms, buffer, light, side, color, ArrowType.IN, percent);
	}

	static void drawHint(PoseStack ms, MultiBufferSource buffers, int light, ResourceLocation texture) {
		PieceRenderers.quad(PieceRenderers.atlasBuffer(buffers, texture), ms, 0, 0, 1, 1, 0xFFFFFF, light);
	}

	static void drawLine(PoseStack ms, MultiBufferSource buffers, int light, Side side, boolean which, int color) {
		if (!side.isEnabled()) return;
		float minU = (side == Side.LEFT || side == Side.BOTTOM) ? 0.5f : 0;
		float minV = (side == Side.TOP || side == Side.BOTTOM) ? 0.25f : 0;
		if (which) minV += 0.5f;
		PieceRenderers.quad(PieceRenderers.atlasBuffer(buffers, bidirectionalLines), ms, minU, minV, minU + 0.5f,
				minV + 0.25f, color, light);
	}

	private static RenderType bridgeLayer;

	static RenderType bridgeLayer() {
		if (bridgeLayer == null) {
			RenderType.CompositeState state = RenderType.CompositeState.builder()
					.setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getPositionColorTexLightmapShader))
					.setTextureState(new RenderStateShard.TextureStateShard(TextureAtlas.LOCATION_BLOCKS, false, false))
					.setLightmapState(new RenderStateShard.LightmapStateShard(true))
					.setCullState(new RenderStateShard.CullStateShard(false))
					.setWriteMaskState(new RenderStateShard.WriteMaskStateShard(true, false))
					.setTransparencyState(new RenderStateShard.TransparencyStateShard("phi_translucent_transparency",
							() -> {
								RenderSystem.enableBlend();
								RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
										GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
										GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
							}, () -> {
								RenderSystem.disableBlend();
								RenderSystem.defaultBlendFunc();
							}))
					.createCompositeState(false);
			bridgeLayer = RenderType.create(Phi.modId + ":connector_bridge_lines",
					DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, VertexFormat.Mode.QUADS, 256, false, false, state);
		}
		return bridgeLayer;
	}

	static void drawBridgeLine(PoseStack ms, MultiBufferSource buffers, int light, Side side) {
		if (!side.isEnabled()) return;
		VertexConsumer buffer = new Material(TextureAtlas.LOCATION_BLOCKS, bridgeLines).buffer(buffers,
				ignored -> bridgeLayer());
		float minU = (side == Side.LEFT || side == Side.BOTTOM) ? 0.5f : 0;
		float minV = (side == Side.TOP || side == Side.BOTTOM) ? 0.5f : 0;
		ms.pushPose();
		ms.translate(side.offx * 18, side.offy * 18, 0);
		PieceRenderers.quad(buffer, ms, -8, -8, 24, 24, minU, minV, minU + 0.5f, minV + 0.5f, 0xFFFFFF, light);
		ms.popPose();
	}

}
