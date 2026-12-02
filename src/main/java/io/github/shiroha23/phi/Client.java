package io.github.shiroha23.phi;

import io.github.shiroha23.phi.block.tile.*;
import io.github.shiroha23.phi.block.tile.render.*;
import io.github.shiroha23.phi.entity.MarkerEntity;
import io.github.shiroha23.phi.entity.PsiProjectileEntity;
import io.github.shiroha23.phi.entity.PsionWaveEntity;
import io.github.shiroha23.phi.entity.SpiritEntity;
import io.github.shiroha23.phi.entity.render.MarkerRenderer;
import io.github.shiroha23.phi.entity.render.PsiProjectileRenderer;
import io.github.shiroha23.phi.entity.render.PsionWaveRenderer;
import io.github.shiroha23.phi.entity.render.SpiritRenderer;
import io.github.shiroha23.phi.client.piece.ConnectorRenderers;
import io.github.shiroha23.phi.client.piece.ConstantRenderers;
import io.github.shiroha23.phi.client.piece.OperatorRenderers;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(value = Dist.CLIENT)
public class Client {
	
	@SubscribeEvent
	public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(PsionWaveEntity.type, PsionWaveRenderer::new);
		event.registerEntityRenderer(PsiProjectileEntity.type, PsiProjectileRenderer::new);
		event.registerEntityRenderer(MarkerEntity.type, MarkerRenderer::new);
		event.registerEntityRenderer(SpiritEntity.type, SpiritRenderer::new);
		
		event.registerBlockEntityRenderer(MPUTile.type, MPUTileRenderer::new);
		event.registerBlockEntityRenderer(CADHolderTile.type, CADHolderTileRenderer::new);
		event.registerBlockEntityRenderer(TextDisplayTile.type, TextDisplayTileRenderer::new);
		event.registerBlockEntityRenderer(SpellDisplayTile.type, SpellDisplayTileRenderer::new);
		event.registerBlockEntityRenderer(PsimetalCrusherTile.type, PsimetalCrusherTileRenderer::new);
	}
	
	@SubscribeEvent
	public static void clientSetup(FMLClientSetupEvent event) {
		ConnectorRenderers.register();
		ConstantRenderers.register();
		OperatorRenderers.register();
	}
	
	@SubscribeEvent
	public static void registerModels(ModelEvent.RegisterAdditional event) {
		event.register(ModelResourceLocation.standalone(PsimetalCrusherTileRenderer.modelLoc));
	}
	
}
