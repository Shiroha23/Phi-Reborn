package io.github.shiroha23.phi.entity;

import io.github.shiroha23.phi.Phi;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import net.minecraft.world.entity.EntityType;
import net.minecraft.core.registries.Registries;
import io.github.shiroha23.phi.Phi;
import net.neoforged.neoforge.registries.RegisterEvent;

import static net.minecraft.world.entity.MobCategory.MISC;

@EventBusSubscriber
public class ModEntities {
	
	@SubscribeEvent
	public static void init(RegisterEvent event) {
		event.register(Registries.ENTITY_TYPE, handler -> {
			handler.register(Phi.location(PsionWaveEntity.id), PsionWaveEntity.type = EntityType.Builder.of((EntityType.EntityFactory<PsionWaveEntity>) PsionWaveEntity::new, MISC)
					.setTrackingRange(256).setUpdateInterval(10).setShouldReceiveVelocityUpdates(false).sized(1, 1)
					.fireImmune().build(""));
			handler.register(Phi.location(PsiProjectileEntity.id), PsiProjectileEntity.type = EntityType.Builder.of((EntityType.EntityFactory<PsiProjectileEntity>) PsiProjectileEntity::new, MISC)
					.setTrackingRange(256).setUpdateInterval(10).setShouldReceiveVelocityUpdates(false)
					.sized(0.4f, 0.4f).fireImmune().build(""));
			handler.register(Phi.location(MarkerEntity.id), MarkerEntity.type = EntityType.Builder.of((EntityType.EntityFactory<MarkerEntity>) MarkerEntity::new, MISC)
					.setTrackingRange(256).setUpdateInterval(10).sized(1, 1).fireImmune().build(""));
			handler.register(Phi.location(SpiritEntity.id), SpiritEntity.type = EntityType.Builder.of((EntityType.EntityFactory<SpiritEntity>) SpiritEntity::new, MISC)
					.setTrackingRange(256).setUpdateInterval(10).sized(0.8f, 0.8f).fireImmune().build(""));
		});
	}
	
}
