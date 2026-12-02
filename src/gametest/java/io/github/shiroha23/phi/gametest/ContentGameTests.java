package io.github.shiroha23.phi.gametest;

import io.github.shiroha23.phi.Phi;
import io.github.shiroha23.phi.block.ModBlocks;
import io.github.shiroha23.phi.block.tile.SpellStorageTile;
import io.github.shiroha23.phi.entity.MarkerEntity;
import io.github.shiroha23.phi.item.MPUCAD;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import vazkii.psi.api.cad.ICADData;
import vazkii.psi.api.cad.ISocketable;
import vazkii.psi.api.capability.PsiCapabilities;
import vazkii.psi.api.internal.Vector3;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.common.item.base.ModItems;

/**
 * Checks for Phi's items, blocks and entities, run with {@code ./gradlew runGameTestServer}.
 */
@GameTestHolder(Phi.modId)
@PrefixGameTestTemplate(false)
public final class ContentGameTests {

	private static final String TEMPLATE = "empty";

	private ContentGameTests() {}

	@GameTest(template = TEMPLATE)
	public static void magazineHoldsBullets(GameTestHelper helper) {
		ItemStack magazine = new ItemStack(BuiltInRegistries.ITEM.get(Phi.location("large_spell_magazine")));
		ISocketable socketable = PsiCapabilities.socketable(magazine);
		helper.assertTrue(socketable != null, "Magazine has no socketable capability");
		helper.assertTrue(socketable.isSocketSlotAvailable(5), "Large magazine should have 6 sockets");
		helper.assertFalse(socketable.isSocketSlotAvailable(6), "Large magazine should not have a 7th socket");
		socketable.setBulletInSocket(2, new ItemStack(ModItems.spellBullet.get()));
		ISocketable reread = PsiCapabilities.socketable(magazine);
		helper.assertTrue(reread.getBulletInSocket(2).is(ModItems.spellBullet.get()),
				"Bullet was not stored on the magazine");
		helper.assertTrue(reread.getBulletInSocket(1).isEmpty(), "Unused socket is not empty");
		helper.succeed();
	}

	@GameTest(template = TEMPLATE)
	public static void mpuCadStoresData(GameTestHelper helper) {
		ItemStack cad = new ItemStack(MPUCAD.instance);
		ICADData data = PsiCapabilities.cadData(cad);
		helper.assertTrue(data != null, "MPU CAD has no CAD data capability");
		data.setTime(17);
		data.setSavedVector(1, new Vector3(1, 2, 3));
		ICADData reread = PsiCapabilities.cadData(cad);
		helper.assertTrue(reread.getTime() == 17, "time was not stored: " + reread.getTime());
		helper.assertTrue(new Vector3(1, 2, 3).equals(reread.getSavedVector(1)),
				"vector was not stored: " + reread.getSavedVector(1));
		helper.succeed();
	}

	@GameTest(template = TEMPLATE)
	public static void spellStorageKeepsSpells(GameTestHelper helper) {
		BlockPos pos = new BlockPos(0, 1, 0);
		helper.setBlock(pos, ModBlocks.spellStorage);
		SpellStorageTile tile = helper.getBlockEntity(pos);
		Spell spell = new Spell();
		spell.name = "kept";
		tile.spells[3] = spell;
		tile.selectedSlot = 3;
		CustomData data = tile.collectComponents().get(DataComponents.BLOCK_ENTITY_DATA);
		helper.assertTrue(data != null, "Spell Storage does not put its spells on the dropped item");
		CompoundTag tag = data.copyTag();
		helper.assertTrue(tag.getInt(SpellStorageTile.tagSelectedSlot) == 3, "selected slot was not kept");
		Spell kept = Spell.createFromNBT(tag.getCompound(SpellStorageTile.tagSpell + 3));
		helper.assertTrue(kept != null && "kept".equals(kept.name), "spell was not kept: " + tag);
		helper.succeed();
	}

	@GameTest(template = TEMPLATE)
	public static void phiEntitiesAreSpellImmune(GameTestHelper helper) {
		MarkerEntity marker = MarkerEntity.type.create(helper.getLevel());
		helper.assertTrue(marker != null, "could not create a marker");
		helper.assertTrue(PsiCapabilities.spellImmune(marker) != null, "Marker is not spell immune");
		helper.succeed();
	}

}
