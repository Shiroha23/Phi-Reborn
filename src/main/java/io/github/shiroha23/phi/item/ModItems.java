package io.github.shiroha23.phi.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.core.registries.Registries;
import io.github.shiroha23.phi.Phi;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber
public class ModItems {
	
	@SubscribeEvent
	public static void init(RegisterEvent event) {
		event.register(Registries.ITEM, handler -> {
			handler.register(Phi.location("basic_spell_magazine"), new SpellMagazineItem("basic_spell_magazine", 3, 5, 1));
			handler.register(Phi.location("large_spell_magazine"), new SpellMagazineItem("large_spell_magazine", 6, 7, 2));
			handler.register(Phi.location("huge_spell_magazine"), new SpellMagazineItem("huge_spell_magazine", 9, 9, 3));
			
			handler.register(Phi.location("wide_band_spell_magazine"), new SpellMagazineItem("wide_band_spell_magazine", 1, 9, 2));
			
			handler.register(Phi.location("increased_storage_spell_magazine"), new SpellMagazineItem("increased_storage_spell_magazine", 5, 9, 9));
			handler.register(Phi.location("bulk_storage_spell_magazine"), new SpellMagazineItem("bulk_storage_spell_magazine", 3, 9, 15));
			
			handler.register(Phi.location("smart_spell_magazine"), new SmartSpellMagazineItem("smart_spell_magazine", 6, 9, 2));
			handler.register(Phi.location("compound_spell_magazine"), new CompoundSpellMagazineItem("compound_spell_magazine", 3, 9, 2));
			
			handler.register(Phi.location("blood_converter"), new BloodConverterItem("blood_converter", 0.5f));
			
			handler.register(Phi.location("spirit_summoning_talisman"), new SpiritSummoningTalismanItem("spirit_summoning_talisman"));
			
			handler.register(Phi.location("psionic_dust"), new Item(new Item.Properties().rarity(Rarity.EPIC)));
			handler.register(Phi.location("psionized_netherite_plate"), new Item(new Item.Properties().rarity(Rarity.RARE)));
			
			handler.register(Phi.location(MPUCAD.id), MPUCAD.instance = new MPUCAD());
		});
	}
	
}
