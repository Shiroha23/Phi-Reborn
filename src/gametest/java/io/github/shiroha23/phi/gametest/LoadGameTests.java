package io.github.shiroha23.phi.gametest;

import io.github.shiroha23.phi.Phi;
import net.minecraft.core.RegistryAccess;
import io.github.shiroha23.phi.mixin.DelayedSpellHandlerAccessor;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import vazkii.psi.api.PsiAPI;
import vazkii.psi.api.cad.CADComponentLookup;
import vazkii.psi.api.cad.EnumCADComponent;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Load checks for registries and data. Run with {@code gradlew runGameTestServer}.
 */
@GameTestHolder(Phi.modId)
@PrefixGameTestTemplate(false)
public class LoadGameTests {

	static final String template = "empty";

	@GameTest(template = template)
	public static void spellPiecesRegistered(GameTestHelper helper) {
		long count = PsiAPI.SPELL_PIECE_REGISTRY.keySet().stream()
				.filter(id -> id.getNamespace().equals(Phi.modId)).count();
		helper.assertTrue(count == 86, "Expected 86 Phi spell pieces, found " + count);
		helper.succeed();
	}

	@GameTest(template = template)
	public static void pieceGroupsLoaded(GameTestHelper helper) {
		RegistryAccess access = helper.getLevel().registryAccess();
		var groups = access.registryOrThrow(PsiAPI.SPELL_PIECE_GROUP_REGISTRY_KEY);
		for (String id : new String[] { "math", "text", "data_flow", "optical_magic", "psion_manipulation" }) {
			helper.assertTrue(groups.containsKey(Phi.location(id)), "Missing piece group phi:" + id);
		}
		helper.succeed();
	}

	@GameTest(template = template)
	public static void recipesLoaded(GameTestHelper helper) {
		var recipes = helper.getLevel().getRecipeManager();
		for (String id : new String[] { "mpu", "basic_spell_magazine", "psionized_netherite_plate" }) {
			helper.assertTrue(recipes.byKey(Phi.location(id)).isPresent(), "Missing recipe phi:" + id);
		}
		helper.succeed();
	}

	@GameTest(template = template)
	public static void cadComponentsLoaded(GameTestHelper helper) {
		RegistryAccess access = helper.getLevel().registryAccess();
		ItemStack magazine = new ItemStack(BuiltInRegistries.ITEM.get(Phi.location("basic_spell_magazine")));
		helper.assertTrue(CADComponentLookup.isComponent(access, magazine, EnumCADComponent.SOCKET),
				"Magazine is not a socket component");
		ItemStack converter = new ItemStack(BuiltInRegistries.ITEM.get(Phi.location("blood_converter")));
		helper.assertTrue(CADComponentLookup.isComponent(access, converter, EnumCADComponent.BATTERY),
				"Blood converter is not a battery component");
		helper.succeed();
	}

	/**
	 * Loads the classes targeted by common mixins that are not loaded during startup, so a broken injection
	 * fails here instead of in game.
	 */
	@GameTest(template = template)
	public static void mixinsApply(GameTestHelper helper) {
		try {
			for (String name : new String[] { "vazkii.psi.api.spell.CompiledSpell", "vazkii.psi.common.spell.SpellCompiler",
					"vazkii.psi.common.core.handler.DelayedSpellHandler" }) {
				Class.forName(name, true, LoadGameTests.class.getClassLoader());
			}
		} catch (Throwable e) {
			throw new GameTestAssertException("Mixin target failed to load: " + e);
		}
		helper.assertTrue(DelayedSpellHandlerAccessor.phi$getContexts() != null, "Delayed spell contexts not accessible");
		helper.succeed();
	}

	/** Every item, block, entity and spell piece Phi registers has a name in each language file. */
	@GameTest(template = template)
	public static void namesTranslated(GameTestHelper helper) {
		List<String> keys = new ArrayList<>();
		BuiltInRegistries.ITEM.entrySet().stream().filter(e -> e.getKey().location().getNamespace().equals(Phi.modId))
				.forEach(e -> keys.add(e.getValue().getDescriptionId()));
		BuiltInRegistries.BLOCK.entrySet().stream().filter(e -> e.getKey().location().getNamespace().equals(Phi.modId))
				.forEach(e -> keys.add(e.getValue().getDescriptionId()));
		BuiltInRegistries.ENTITY_TYPE.entrySet().stream().filter(e -> e.getKey().location().getNamespace().equals(Phi.modId))
				.forEach(e -> keys.add(e.getValue().getDescriptionId()));
		PsiAPI.SPELL_PIECE_REGISTRY.keySet().stream().filter(id -> id.getNamespace().equals(Phi.modId))
				.forEach(id -> keys.add(id.getNamespace() + ".spellpiece." + id.getPath()));
		for (String lang : new String[] { "en_us", "zh_cn" }) {
			JsonObject json = readLang(lang);
			List<String> missing = keys.stream().filter(key -> !json.has(key)).toList();
			helper.assertTrue(missing.isEmpty(), lang + " has no name for " + missing);
		}
		helper.succeed();
	}

	private static JsonObject readLang(String lang) {
		String path = "/assets/" + Phi.modId + "/lang/" + lang + ".json";
		try (InputStream in = Phi.class.getResourceAsStream(path)) {
			if (in == null) throw new GameTestAssertException("Missing " + path);
			return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
		} catch (java.io.IOException e) {
			throw new GameTestAssertException("Could not read " + path + ": " + e);
		}
	}

}
