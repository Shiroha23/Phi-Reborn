package io.github.shiroha23.phi.block.tile.render;

import net.minecraft.client.renderer.RenderType;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.shiroha23.phi.block.CADHolderBlock;
import io.github.shiroha23.phi.block.tile.CADHolderTile;
import io.github.shiroha23.phi.block.tile.CADHolderTile.ScanType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CADHolderTileRenderer implements BlockEntityRenderer<CADHolderTile> {
	
	public CADHolderTileRenderer(Context ctx) {}
	
	@Override
	public void render(CADHolderTile holder, float partialTicks, PoseStack ms, MultiBufferSource buf, int worldLight,
			int overlay) {
		ms.pushPose();
		ms.translate(0.5f, 1.05f, 0.5f);
		ms.mulPose(Axis.ZP.rotationDegrees(180));
		ms.mulPose(Axis.YP
				.rotationDegrees(holder.getBlockState().getValue(CADHolderBlock.FACING).toYRot()));
		ms.mulPose(Axis.XP.rotationDegrees(90));
		if (holder.hasItem()) {
			ms.pushPose();
			ms.scale(0.6f, 0.6f, 0.6f);
			Minecraft.getInstance().getItemRenderer().renderStatic(holder.item, ItemDisplayContext.FIXED, worldLight,
					OverlayTexture.NO_OVERLAY, ms, buf, holder.getLevel(), 0);
			ms.popPose();
		}
		if (holder.scan != ScanType.none) {
			float progress = (System.currentTimeMillis() - holder.scanTime) / 2000f;
			if (progress >= 1) {
				holder.scan = ScanType.none;
			} else {
				ms.pushPose();
				ms.mulPose(Axis.XP.rotationDegrees(180));
				ms.translate(-0.5f, -0.5f, 0.06f);
				ms.scale(1 / 64f, 1 / 64f, 1);
				int alpha = Math.round(255 * (1 - Math.abs(2 * progress - 1)));
				MPUTileRenderer.quad(buf.getBuffer(RenderType.entityTranslucent(holder.scan.texture)), ms.last().pose(),
						0, 0, 64, 64, 0, 0, 1, 1, 0xFFFFFF, alpha, 0xF000F0);
				ms.popPose();
			}
		}
		ms.popPose();
	}
	
}
