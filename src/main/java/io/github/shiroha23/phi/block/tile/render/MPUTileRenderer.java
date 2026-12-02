package io.github.shiroha23.phi.block.tile.render;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import io.github.shiroha23.phi.block.MPUBlock;
import io.github.shiroha23.phi.block.tile.MPUTile;
import io.github.shiroha23.phi.util.RedstoneMode;
import io.github.shiroha23.phi.util.RenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import vazkii.psi.client.gui.GuiProgrammer;
import vazkii.psi.client.render.spell.SpellPieceRenderer;
import vazkii.psi.api.PsiAPI;
import vazkii.psi.api.cad.ICADColorizer;

public class MPUTileRenderer implements BlockEntityRenderer<MPUTile> {
	
	public static final ResourceLocation psiBarTexture = ResourceLocation.fromNamespaceAndPath(PsiAPI.MOD_ID,
			"textures/gui/psi_bar.png");
	
	public static final int w = 174, h = 184, bw = 24, bh = 132;
	public static final int light = 0xF000F0;
	
	public MPUTileRenderer(Context ctx) {}
	
	@Override
	public void render(MPUTile mpu, float partialTicks, PoseStack ms, MultiBufferSource buf, int worldLight,
			int overlay) {
		ms.pushPose();
		setupTransform(mpu, ms, w + 3 + bw, h);
		drawSpell(mpu, ms, buf, light);
		ms.pushPose();
		ms.translate(w + 3, (h - bh) / 2f, 0);
		drawPsiBar(mpu, ms, buf, light);
		ms.popPose();
		ms.pushPose();
		ms.translate(-7, -26, 0);
		drawRedstoneMode(mpu, ms, buf, light);
		ms.popPose();
		if (mpu.message != null) {
			ms.pushPose();
			// TODO formatting, word wrap, maybe background texture
			Minecraft.getInstance().font.drawInBatch(mpu.message.getString(), 0, h, 0xFFFFFF, false,
					ms.last().pose(), buf, Font.DisplayMode.NORMAL, 0, light);
			ms.popPose();
		}
		ms.popPose();
	}
	
	public void setupTransform(MPUTile mpu, PoseStack ms, int width, int height) {
		ms.translate(0.5f, 1.62f, 0.5f);
		ms.mulPose(Axis.ZP.rotationDegrees(180));
		ms.mulPose(
				Axis.YP.rotationDegrees(mpu.getBlockState().getValue(MPUBlock.FACING).toYRot()));
		ms.translate(0, 0, 0.5f);
		ms.mulPose(Axis.XP.rotationDegrees(-60));
		ms.scale(1 / 300f, 1 / 300f, -1 / 300f);
		ms.translate(-width / 2f, height / 2f, 0);
	}
	
	public void drawSpell(MPUTile mpu, PoseStack ms, MultiBufferSource buf, int light) {
		Minecraft mc = Minecraft.getInstance();
		VertexConsumer buffer = buf.getBuffer(GuiProgrammer.LAYER);
		Matrix4f mat = ms.last().pose();
		buffer.addVertex(mat, -7, h - 7, -0.01f).setColor(255, 255, 255, 128).setUv(0, h / 256f).setLight(light);
		buffer.addVertex(mat, w - 7, h - 7, -0.01f).setColor(255, 255, 255, 128).setUv(w / 256f, h / 256f)
				.setLight(light);
		buffer.addVertex(mat, w - 7, -7, -0.01f).setColor(255, 255, 255, 128).setUv(w / 256f, 0).setLight(light);
		buffer.addVertex(mat, -7, -7, -0.01f).setColor(255, 255, 255, 128).setUv(0, 0).setLight(light);
		mc.font.drawInBatch(I18n.get("psimisc.name"), 0, 164, 0xFFFFFF, false, ms.last().pose(), buf,
				Font.DisplayMode.NORMAL, 0, light);
		if (mpu.spell != null && !mpu.spell.grid.isEmpty()) {
			SpellPieceRenderer.draw(mpu.spell, ms, buf, light);
			mc.font.drawInBatch(mpu.spell.name, 38, 164, 0xFFFFFF, false, ms.last().pose(), buf,
					Font.DisplayMode.NORMAL, 0, light);
		}
	}
	
	public void drawPsiBar(MPUTile mpu, PoseStack ms, MultiBufferSource buf, int light) {
		VertexConsumer buffer = buf.getBuffer(RenderType.entityTranslucent(psiBarTexture));
		ms.pushPose();
		ms.translate(0, 0, -0.01f);
		quad(buffer, ms.last().pose(), 0, 0, bw, bh, 4 / 64f, 6 / 256f, (4 + bw) / 64f, (6 + bh) / 256f, 0xFFFFFF,
				128, light);
		ms.popPose();
		float percent = mpu.psi / (float) mpu.getPsiCapacity();
		float percent2 = mpu.prevPsi / (float) mpu.getPsiCapacity();
		int color = ICADColorizer.DEFAULT_SPELL_COLOR;
		Matrix4f mat = ms.last().pose();
		float y1 = 20 + (1 - percent) * 106, y2 = 20 + (1 - percent2) * 106;
		quad(buffer, mat, 6, y1, 6 + 12, 20 + 106, 34 / 64f, (1 - percent) * 106 / 256f, 46 / 64f, 106 / 256f, color,
				255, light);
		if (percent2 > percent) {
			quad(buffer, mat, 6, y2, 6 + 12, y1, 34 / 64f, (1 - percent2) * 106 / 256f, 46 / 64f,
					(1 - percent) * 106 / 256f, color, 128, light);
		}
	}
	
	public void drawRedstoneMode(MPUTile mpu, PoseStack ms, MultiBufferSource buf, int light) {
		VertexConsumer buffer = buf.getBuffer(RenderType.entityTranslucent(RedstoneMode.texture));
		Matrix4f mat = ms.last().pose();
		int sel = 16 * mpu.redstoneMode.ordinal();
		// unselected modes from the top row, selected mode from the bottom row
		if (sel > 0) quad(buffer, mat, 0, 0, sel, 16, 0, 0, sel / 64f, 0.5f, 0xFFFFFF, 128, light);
		quad(buffer, mat, sel, 0, sel + 16, 16, sel / 64f, 0.5f, (sel + 16) / 64f, 1, 0xFFFFFF, 128, light);
		if (sel + 16 < 64) quad(buffer, mat, sel + 16, 0, 64, 16, (sel + 16) / 64f, 0, 1, 0.5f, 0xFFFFFF, 128, light);
	}
	
	/**
	 * Draws a double-sided quad in the entity vertex format.
	 */
	public static void quad(VertexConsumer buffer, Matrix4f mat, float x0, float y0, float x1, float y1, float u0,
			float v0, float u1, float v1, int color, int alpha, int light) {
		int r = RenderHelper.r(color), g = RenderHelper.g(color), b = RenderHelper.b(color);
		vertex(buffer, mat, x0, y1, u0, v1, r, g, b, alpha, light);
		vertex(buffer, mat, x1, y1, u1, v1, r, g, b, alpha, light);
		vertex(buffer, mat, x1, y0, u1, v0, r, g, b, alpha, light);
		vertex(buffer, mat, x0, y0, u0, v0, r, g, b, alpha, light);
	}
	
	static void vertex(VertexConsumer buffer, Matrix4f mat, float x, float y, float u, float v, int r, int g, int b,
			int a, int light) {
		buffer.addVertex(mat, x, y, 0).setColor(r, g, b, a).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(light).setNormal(0, 0, -1);
	}
	
}
