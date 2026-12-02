package io.github.shiroha23.phi.block.tile.render;

import net.minecraft.client.gui.Font;
import vazkii.psi.client.gui.GuiProgrammer;
import vazkii.psi.client.render.spell.SpellPieceRenderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.shiroha23.phi.block.InfusionLaserBlock;
import io.github.shiroha23.phi.block.tile.SpellDisplayTile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Direction;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

@OnlyIn(Dist.CLIENT)
public class SpellDisplayTileRenderer implements BlockEntityRenderer<SpellDisplayTile> {
	
	public static final int w = 174, h = 184;
	public static final int light = 0xF000F0;
	
	public SpellDisplayTileRenderer(Context ctx) {}
	
	@Override
	public void render(SpellDisplayTile tile, float partialTicks, PoseStack ms, MultiBufferSource buf, int worldLight,
			int overlay) {
		ms.pushPose();
		ms.translate(0.5f, 0.5f, 0.5f);
		Direction dir = tile.getBlockState().getValue(InfusionLaserBlock.FACING);
		if (dir.getAxis() == Direction.Axis.Y) {
			Quaternionf look = Minecraft.getInstance().getBlockEntityRenderDispatcher().camera.rotation();
			Quaternionf faceCamera = new Quaternionf(0, look.y, 0, look.w);
			faceCamera.normalize();
			ms.mulPose(faceCamera);
			ms.mulPose(Axis.YP.rotationDegrees(180));
		}
		ms.mulPose(dir.getRotation());
		ms.translate(0, 0.4f, 0);
		ms.mulPose(Axis.XP.rotationDegrees(90));
		ms.scale(1.2f / 300f, 1.2f / 300f, -1.2f / 300f);
		ms.translate(-w / 2f, -h / 2f, 0);
		drawSpell(tile, ms, buf, light);
		ms.popPose();
	}
	
	public void drawSpell(SpellDisplayTile tile, PoseStack ms, MultiBufferSource buf, int light) {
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
		if (tile.spell != null && !tile.spell.grid.isEmpty()) {
			SpellPieceRenderer.draw(tile.spell, ms, buf, light);
			mc.font.drawInBatch(tile.spell.name, 38, 164, 0xFFFFFF, false, ms.last().pose(), buf,
					Font.DisplayMode.NORMAL, 0, light);
		}
	}
	
}
