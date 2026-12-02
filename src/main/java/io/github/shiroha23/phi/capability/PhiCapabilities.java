package io.github.shiroha23.phi.capability;

import io.github.shiroha23.phi.entity.MarkerEntity;
import io.github.shiroha23.phi.entity.PsionWaveEntity;
import io.github.shiroha23.phi.entity.SpiritEntity;
import io.github.shiroha23.phi.item.MPUCAD;
import io.github.shiroha23.phi.item.SpellMagazineItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import vazkii.psi.api.cad.ICADData;
import vazkii.psi.api.cad.ISocketable;
import vazkii.psi.api.capability.PsiCapabilities;
import vazkii.psi.api.spell.ISpellImmune;

/**
 * Provides Psi's item capabilities for Phi items.
 */
@EventBusSubscriber
public class PhiCapabilities {

	public static final ItemCapability<ISocketable, Void> socketable = ItemCapability
			.createVoid(PsiCapabilities.SOCKETABLE, ISocketable.class);
	public static final ItemCapability<ICADData, Void> cadData = ItemCapability.createVoid(PsiCapabilities.CAD_DATA,
			ICADData.class);
	public static final EntityCapability<ISpellImmune, Void> spellImmune = EntityCapability
			.createVoid(PsiCapabilities.SPELL_IMMUNE, ISpellImmune.class);

	@SubscribeEvent
	public static void register(RegisterCapabilitiesEvent event) {
		BuiltInRegistries.ITEM.forEach(item -> {
			if (item instanceof SpellMagazineItem magazine) {
				event.registerItem(socketable, (stack, ctx) -> new MagazineSocketable(stack, magazine.sockets), item);
			}
		});
		event.registerItem(cadData, (stack, ctx) -> new MPUCADData(stack), MPUCAD.instance);
		event.registerItem(socketable, (stack, ctx) -> new MPUCADData(stack), MPUCAD.instance);
		event.registerEntity(spellImmune, MarkerEntity.type, (entity, ctx) -> entity);
		event.registerEntity(spellImmune, PsionWaveEntity.type, (entity, ctx) -> entity);
		event.registerEntity(spellImmune, SpiritEntity.type, (entity, ctx) -> entity);
	}

}
