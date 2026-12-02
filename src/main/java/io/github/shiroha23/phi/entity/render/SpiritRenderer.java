package io.github.shiroha23.phi.entity.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.shiroha23.phi.Phi;
import io.github.shiroha23.phi.entity.SpiritEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

import java.util.UUID;

import static com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS;

@OnlyIn(Dist.CLIENT)
public class SpiritRenderer extends EntityRenderer<SpiritEntity> {
	
	static final RenderType layer = RenderType.create(Phi.modId + ":" + SpiritEntity.id,
			DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP, QUADS, 1440, false, false,
			RenderType.CompositeState.builder()
					.setTextureState(new RenderStateShard.TextureStateShard(ResourceLocation.fromNamespaceAndPath(Phi.modId, "textures/entity/spirit.png"),
							false, false))
					.setCullState(new RenderStateShard.CullStateShard(false))
					.setShaderState(RenderStateShard.POSITION_COLOR_TEX_LIGHTMAP_SHADER)
					.setTransparencyState(new RenderStateShard.TransparencyStateShard("translucent_transparency", () -> {
						RenderSystem.enableBlend();
						RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
								GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
								GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
					}, () -> {
						RenderSystem.disableBlend();
						RenderSystem.defaultBlendFunc();
					})).setWriteMaskState(new RenderStateShard.WriteMaskStateShard(true, false))
					.setLightmapState(new RenderStateShard.LightmapStateShard(true)).createCompositeState(true));
	
	public SpiritRenderer(Context context) {
		super(context);
	}
	
	@Override
	public void render(SpiritEntity entity, float entityYaw, float partialTicks, PoseStack ms,
			MultiBufferSource buffers, int light) {
		SynchedEntityData dm = entity.getEntityData();
		UUID uuid = dm.get(SpiritEntity.owner).get();
		float tx = Minecraft.getInstance().player.getUUID().equals(uuid) ? 0.5f : 0;
		int fullbright = 0xF000F0;
		VertexConsumer buffer = buffers.getBuffer(layer);
		float halfSize = 0.4f;
		ms.pushPose();
		ms.translate(0, halfSize, 0);
		ms.mulPose(entityRenderDispatcher.cameraOrientation());
		ms.mulPose(Axis.YP.rotationDegrees(180));
		Matrix4f mat = ms.last().pose();
		buffer.addVertex(mat, -halfSize, +halfSize, 0).setColor(255, 255, 255, 255).setUv(tx, 0.5f).setLight(fullbright);
		buffer.addVertex(mat, +halfSize, +halfSize, 0).setColor(255, 255, 255, 255).setUv(tx + 0.5f, 0.5f).setLight(fullbright);
		buffer.addVertex(mat, +halfSize, -halfSize, 0).setColor(255, 255, 255, 255).setUv(tx + 0.5f, 0).setLight(fullbright);
		buffer.addVertex(mat, -halfSize, -halfSize, 0).setColor(255, 255, 255, 255).setUv(tx, 0).setLight(fullbright);
		ms.popPose();
	}
	
	@Override
	public ResourceLocation getTextureLocation(SpiritEntity entity) {
		return null;
	}
	
}
