package io.github.shiroha23.phi;

import io.github.shiroha23.phi.capability.PhiAttachments;
import io.github.shiroha23.phi.block.ModBlocks;
import io.github.shiroha23.phi.item.CompoundSpellMagazineItem;
import io.github.shiroha23.phi.item.MPUCAD;
import io.github.shiroha23.phi.item.PhiDataComponents;
import io.github.shiroha23.phi.item.SmartSpellMagazineItem;
import io.github.shiroha23.phi.item.SpellMagazineItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Comparator;
import java.util.Map;
import java.util.function.Supplier;

@Mod(Phi.modId)
@EventBusSubscriber
public class Phi {
	
	public static final String modId = "phi";
	
	public static final ResourceKey<DamageType> psiOverload = ResourceKey.create(Registries.DAMAGE_TYPE,
			ResourceLocation.fromNamespaceAndPath("psi", "psi_overload"));
	
	public static final DeferredRegister<CreativeModeTab> creativeTabs = DeferredRegister
			.create(Registries.CREATIVE_MODE_TAB, modId);
	
	public static final Supplier<CreativeModeTab> creativeTab = creativeTabs.register("main",
			() -> CreativeModeTab.builder().title(Component.translatable("itemGroup." + modId))
					.icon(() -> new ItemStack(ModBlocks.mpu))
					.displayItems((params, output) -> BuiltInRegistries.ITEM.entrySet().stream()
							.filter(entry -> entry.getKey().location().getNamespace().equals(modId))
							.map(Map.Entry::getValue)
							.filter(item -> item != MPUCAD.instance)
							.sorted(Comparator.comparing(item -> BuiltInRegistries.ITEM.getId(item)))
							.forEach(output::accept))
					.build());
	
	public Phi(IEventBus modBus) {
		PhiAttachments.register(modBus);
		PhiDataComponents.register(modBus);
		creativeTabs.register(modBus);
		SpellMagazineItem.registerEvents();
		SmartSpellMagazineItem.registerEvents();
		CompoundSpellMagazineItem.registerEvents();
	}
	
	public static ResourceLocation location(String path) {
		return ResourceLocation.fromNamespaceAndPath(modId, path);
	}
	
	@SubscribeEvent
	public static void overflowDamage(LivingIncomingDamageEvent event) {
		if (!event.getSource().is(psiOverload)) return;
		float multiplier = 1;
		MobEffectInstance effect = event.getEntity().getEffect(MobEffects.DAMAGE_RESISTANCE);
		if (effect != null) multiplier -= (effect.getAmplifier() + 1) * 0.2f;
		if (multiplier < 0) multiplier = 0;
		event.setAmount(event.getAmount() * multiplier);
	}
	
}
