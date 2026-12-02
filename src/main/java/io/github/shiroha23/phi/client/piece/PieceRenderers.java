package io.github.shiroha23.phi.client.piece;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.shiroha23.phi.mixin.client.SpellPieceRendererAccessor;
import io.github.shiroha23.phi.util.RenderHelper;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import vazkii.psi.api.spell.SpellParam;
import vazkii.psi.api.spell.SpellPiece;
import vazkii.psi.client.render.spell.SpellPieceRenderLayer;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class PieceRenderers {

	private static final Map<Class<?>, PieceRenderer<?>> renderers = new ConcurrentHashMap<>();
	private static final Map<Class<?>, Optional<PieceRenderer<?>>> resolved = new ConcurrentHashMap<>();

	public static <T extends SpellPiece> void register(Class<T> clazz, PieceRenderer<? super T> renderer) {
		renderers.put(clazz, renderer);
		resolved.clear();
	}

	@SuppressWarnings("unchecked")
	public static PieceRenderer<SpellPiece> get(SpellPiece piece) {
		return (PieceRenderer<SpellPiece>) resolved.computeIfAbsent(piece.getClass(), clazz -> {
			for (Class<?> c = clazz; c != null && c != SpellPiece.class; c = c.getSuperclass()) {
				PieceRenderer<?> renderer = renderers.get(c);
				if (renderer != null) return Optional.of(renderer);
			}
			return Optional.empty();
		}).orElse(null);
	}

	public static VertexConsumer atlasBuffer(MultiBufferSource buffers, ResourceLocation texture) {
		return new Material(TextureAtlas.LOCATION_BLOCKS, texture).buffer(buffers,
				ignored -> SpellPieceRenderLayer.get());
	}

	public static VertexConsumer programmerBuffer(MultiBufferSource buffers) {
		return buffers.getBuffer(SpellPieceRenderLayer.programmer());
	}

	/**
	 * Draws a full 16x16 piece-sized quad with the given UVs.
	 */
	public static void quad(VertexConsumer buffer, PoseStack ms, float minU, float minV, float maxU, float maxV,
			int color, int light) {
		quad(buffer, ms, 0, 0, 16, 16, minU, minV, maxU, maxV, color, light);
	}

	public static void quad(VertexConsumer buffer, PoseStack ms, float minX, float minY, float maxX, float maxY,
			float minU, float minV, float maxU, float maxV, int color, int light) {
		int r = RenderHelper.r(color), g = RenderHelper.g(color), b = RenderHelper.b(color);
		Matrix4f mat = ms.last().pose();
		buffer.addVertex(mat, minX, maxY, 0).setColor(r, g, b, 255).setUv(minU, maxV).setLight(light);
		buffer.addVertex(mat, maxX, maxY, 0).setColor(r, g, b, 255).setUv(maxU, maxV).setLight(light);
		buffer.addVertex(mat, maxX, minY, 0).setColor(r, g, b, 255).setUv(maxU, minV).setLight(light);
		buffer.addVertex(mat, minX, minY, 0).setColor(r, g, b, 255).setUv(minU, minV).setLight(light);
	}

	/**
	 * Draws a parameter arrow, same as Psi's renderer.
	 */
	public static void drawParam(PoseStack ms, VertexConsumer buffer, int light, SpellParam.Side side, int color,
			SpellParam.ArrowType arrowType, float percent) {
		SpellPieceRendererAccessor.phi$drawParam(ms, buffer, light, side, color, arrowType, percent);
	}

	/**
	 * Draws the arrow of a single parameter, same as Psi's renderer.
	 */
	public static void drawParam(SpellPiece piece, PoseStack ms, VertexConsumer buffer, int light,
			SpellParam<?> param) {
		SpellPieceRendererAccessor.phi$drawParam(piece, ms, buffer, light, param);
	}

	/**
	 * Draws the default parameter arrows.
	 */
	public static void drawDefaultParams(SpellPiece piece, PoseStack ms, MultiBufferSource buffers, int light) {
		VertexConsumer buffer = programmerBuffer(buffers);
		for (SpellParam<?> param : piece.paramSides.keySet()) {
			drawParam(piece, ms, buffer, light, param);
		}
	}

}
