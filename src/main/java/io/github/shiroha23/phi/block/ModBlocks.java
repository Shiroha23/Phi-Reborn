package io.github.shiroha23.phi.block;

import com.google.common.collect.ImmutableSet;
import io.github.shiroha23.phi.block.tile.*;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.core.registries.Registries;
import io.github.shiroha23.phi.Phi;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber
public class ModBlocks {
	
	public static Block shadow, mpu, vsu, textsu, cadHolder, spellStorage, textDisplay, cable, spellDisplay, infusionLaser, distillChamberWall, distillChamberController, psimetalCrusher, psionicDustOre;
	
	public static PoiType mpuPOI;
	
	@SubscribeEvent
	public static void init(RegisterEvent event) {
		event.register(Registries.BLOCK, handler -> {
			handler.register(Phi.location(ShadowBlock.id), shadow = new ShadowBlock());
			handler.register(Phi.location(MPUBlock.id), mpu = new MPUBlock());
			handler.register(Phi.location(VSUBlock.id), vsu = new VSUBlock());
			handler.register(Phi.location(TextSUBlock.id), textsu = new TextSUBlock());
			handler.register(Phi.location(CADHolderBlock.id), cadHolder = new CADHolderBlock());
			handler.register(Phi.location(SpellStorageBlock.id), spellStorage = new SpellStorageBlock());
			handler.register(Phi.location(TextDisplayBlock.id), textDisplay = new TextDisplayBlock());
			handler.register(Phi.location(CableBlock.id), cable = new CableBlock());
			handler.register(Phi.location(SpellDisplayBlock.id), spellDisplay = new SpellDisplayBlock());
			handler.register(Phi.location(InfusionLaserBlock.id), infusionLaser = new InfusionLaserBlock());
			handler.register(Phi.location(DistillChamberWallBlock.id), distillChamberWall = new DistillChamberWallBlock());
			handler.register(Phi.location(DistillChamberControllerBlock.id), distillChamberController = new DistillChamberControllerBlock());
			handler.register(Phi.location(PsimetalCrusherBlock.id), psimetalCrusher = new PsimetalCrusherBlock());
			handler.register(Phi.location("psionic_dust_ore"), psionicDustOre = new Block(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).sound(SoundType.STONE)
					.requiresCorrectToolForDrops().strength(3, 9)));
		});
		event.register(Registries.ITEM, handler -> {
			handler.register(Phi.location(MPUBlock.id), new BlockItem(mpu, new Item.Properties().rarity(Rarity.RARE)));
			handler.register(Phi.location(VSUBlock.id), new BlockItem(vsu, new Item.Properties().rarity(Rarity.UNCOMMON)));
			handler.register(Phi.location(TextSUBlock.id), new BlockItem(textsu, new Item.Properties().rarity(Rarity.UNCOMMON)));
			handler.register(Phi.location(CADHolderBlock.id), new BlockItem(cadHolder, new Item.Properties().rarity(Rarity.UNCOMMON)));
			handler.register(Phi.location(SpellStorageBlock.id), new BlockItem(spellStorage, new Item.Properties().rarity(Rarity.UNCOMMON)));
			handler.register(Phi.location(TextDisplayBlock.id), new BlockItem(textDisplay, new Item.Properties().rarity(Rarity.UNCOMMON)));
			handler.register(Phi.location(CableBlock.id), new BlockItem(cable, new Item.Properties()));
			handler.register(Phi.location(SpellDisplayBlock.id), new BlockItem(spellDisplay, new Item.Properties().rarity(Rarity.UNCOMMON)));
			handler.register(Phi.location(InfusionLaserBlock.id), new BlockItem(infusionLaser, new Item.Properties().rarity(Rarity.EPIC)));
			handler.register(Phi.location(DistillChamberWallBlock.id), new BlockItem(distillChamberWall, new Item.Properties().rarity(Rarity.EPIC)));
			handler.register(Phi.location(DistillChamberControllerBlock.id), new BlockItem(distillChamberController, new Item.Properties().rarity(Rarity.EPIC)));
			handler.register(Phi.location(PsimetalCrusherBlock.id), new BlockItem(psimetalCrusher, new Item.Properties().rarity(Rarity.UNCOMMON)));
			handler.register(Phi.location("psionic_dust_ore"), new BlockItem(psionicDustOre, new Item.Properties()));
		});
		event.register(Registries.BLOCK_ENTITY_TYPE, handler -> {
			handler.register(Phi.location(MPUBlock.id), MPUTile.type = BlockEntityType.Builder.of(MPUTile::new, mpu).build(null));
			handler.register(Phi.location(VSUBlock.id), VSUTile.type = BlockEntityType.Builder.of(VSUTile::new, vsu).build(null));
			handler.register(Phi.location(TextSUBlock.id), TextSUTile.type = BlockEntityType.Builder.of(TextSUTile::new, textsu).build(null));
			handler.register(Phi.location(CADHolderBlock.id), CADHolderTile.type = BlockEntityType.Builder.of(CADHolderTile::new, cadHolder).build(null));
			handler.register(Phi.location(SpellStorageBlock.id), SpellStorageTile.type = BlockEntityType.Builder.of(SpellStorageTile::new, spellStorage).build(null));
			handler.register(Phi.location(TextDisplayBlock.id), TextDisplayTile.type = BlockEntityType.Builder.of(TextDisplayTile::new, textDisplay).build(null));
			handler.register(Phi.location(CableBlock.id), CableTile.type = BlockEntityType.Builder.of(CableTile::new, cable).build(null));
			handler.register(Phi.location(SpellDisplayBlock.id), SpellDisplayTile.type = BlockEntityType.Builder.of(SpellDisplayTile::new, spellDisplay).build(null));
			handler.register(Phi.location(InfusionLaserBlock.id), InfusionLaserTile.type = BlockEntityType.Builder.of(InfusionLaserTile::new, infusionLaser).build(null));
			handler.register(Phi.location(DistillChamberControllerBlock.id), DistillChamberControllerTile.type = BlockEntityType.Builder.of(DistillChamberControllerTile::new, distillChamberController).build(null));
			handler.register(Phi.location(PsimetalCrusherBlock.id), PsimetalCrusherTile.type = BlockEntityType.Builder.of(PsimetalCrusherTile::new, psimetalCrusher).build(null));
		});
		event.register(Registries.POINT_OF_INTEREST_TYPE, handler -> {
			handler.register(Phi.location("mpu"), mpuPOI = new PoiType(ImmutableSet.copyOf(mpu.getStateDefinition().getPossibleStates()), 0, 1));
		});
	}
	
}
