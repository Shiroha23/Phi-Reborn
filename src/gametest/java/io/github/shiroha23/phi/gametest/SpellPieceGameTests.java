package io.github.shiroha23.phi.gametest;

import io.github.shiroha23.phi.Phi;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import vazkii.psi.api.PsiAPI;
import vazkii.psi.api.internal.Vector3;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.api.spell.SpellParam;
import vazkii.psi.api.spell.SpellPiece;
import vazkii.psi.api.spell.SpellRuntimeException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * In-game checks for the spell pieces, run with {@code ./gradlew runGameTestServer}.
 * <p>
 * Each test puts the piece in the middle of a spell grid, places a piece of the right type on each input side and
 * feeds the input values straight into the spell context, then executes the piece.
 */
@GameTestHolder(Phi.modId)
@PrefixGameTestTemplate(false)
public final class SpellPieceGameTests {

	private static final String TEMPLATE = "empty";
	private static final int X = 4;
	private static final int Y = 4;
	private static final SpellParam.Side[] SIDES = { SpellParam.Side.LEFT, SpellParam.Side.TOP,
			SpellParam.Side.BOTTOM, SpellParam.Side.RIGHT };

	private SpellPieceGameTests() {}

	private record Run(Player player, SpellPiece piece, SpellContext context) {}

	/**
	 * Sets up {@code name} with the given inputs, in the piece's parameter order. A {@code null} input leaves that
	 * parameter unconnected; {@code Player.class} stands for the caster.
	 */
	private static Run setup(GameTestHelper helper, String name, Object... inputs) {
		Player player = helper.makeMockPlayer(GameType.SURVIVAL);
		Spell spell = new Spell();
		SpellPiece piece = create(spell, Phi.location(name));
		place(spell, piece, X, Y);
		SpellContext context = new SpellContext().setPlayer(player);
		List<SpellParam<?>> params = new ArrayList<>(piece.params.values());
		for (int i = 0; i < inputs.length; i++) {
			if (inputs[i] == null) continue;
			SpellParam.Side side = SIDES[i];
			piece.paramSides.put(params.get(i), side);
			int nx = X + side.offx, ny = Y + side.offy;
			place(spell, create(spell, inputPiece(inputs[i])), nx, ny);
			context.evaluatedObjects[nx][ny] = inputs[i] == Player.class ? player : inputs[i];
		}
		return new Run(player, piece, context);
	}

	/** A piece whose evaluation type fits the input value. */
	private static ResourceLocation inputPiece(Object value) {
		if (value instanceof Vector3) return PsiAPI.location("operator_vector_construct");
		if (value == Player.class || value instanceof Entity) return PsiAPI.location("selector_caster");
		if (value instanceof String) return Phi.location("constant_text");
		return PsiAPI.location("constant_number");
	}

	private static SpellPiece create(Spell spell, ResourceLocation id) {
		return Objects.requireNonNull(PsiAPI.SPELL_PIECE_REGISTRY.get(id), "No spell piece " + id).create(spell);
	}

	private static void place(Spell spell, SpellPiece piece, int x, int y) {
		piece.x = x;
		piece.y = y;
		piece.isInGrid = true;
		spell.grid.gridData[x][y] = piece;
	}

	private static Object run(GameTestHelper helper, String name, Object... inputs) {
		Run run = setup(helper, name, inputs);
		try {
			return run.piece.execute(run.context);
		} catch (SpellRuntimeException e) {
			helper.fail(name + " threw " + e.getMessage());
			return null;
		}
	}

	/** Numbers compare by value, so an Integer result matches a Double expectation. */
	private static void expect(GameTestHelper helper, String what, Object expected, Object actual) {
		boolean ok = expected instanceof Number e && actual instanceof Number a
				? Math.abs(e.doubleValue() - a.doubleValue()) < 1e-9
				: Objects.equals(expected, actual);
		helper.assertTrue(ok, what + ": expected " + expected + " but got " + actual);
	}

	@GameTest(template = TEMPLATE)
	public static void allPiecesCreate(GameTestHelper helper) {
		int count = 0;
		for (ResourceLocation id : PsiAPI.SPELL_PIECE_REGISTRY.keySet()) {
			if (!id.getNamespace().equals(Phi.modId)) continue;
			SpellPiece piece = create(new Spell(), id);
			expect(helper, "registry key of " + id, id, piece.getRegistryKey());
			count++;
		}
		expect(helper, "Phi piece count", 86, count);
		helper.succeed();
	}

	@GameTest(template = TEMPLATE)
	public static void numbers(GameTestHelper helper) {
		expect(helper, "to_degrees", 180.0, run(helper, "operator_to_degrees", Math.PI));
		expect(helper, "to_radians", Math.PI, run(helper, "operator_to_radians", 180.0));
		expect(helper, "multiply_accumulate", 14.0, run(helper, "operator_multiply_accumulate", 3.0, 4.0, 2.0));
		expect(helper, "difference", 5.0, run(helper, "operator_difference", 2.0, 7.0));
		expect(helper, "signum_positive_zero(0)", 1.0, run(helper, "operator_signum_positive_zero", 0.0));
		expect(helper, "signum_positive_zero(-3)", -1.0, run(helper, "operator_signum_positive_zero", -3.0));
		expect(helper, "signum_negative_zero(0)", -1.0, run(helper, "operator_signum_negative_zero", 0.0));
		expect(helper, "signum_negative_zero(3)", 1.0, run(helper, "operator_signum_negative_zero", 3.0));
		expect(helper, "extract_digit", 3.0, run(helper, "operator_extract_digit", 1234.0, 2.0));
		expect(helper, "extract_digit base 2", 1.0, run(helper, "operator_extract_digit", 6.0, 2.0, 2.0));
		expect(helper, "number_from_text", 42.5, run(helper, "operator_number_from_text", "42.5"));
		helper.succeed();
	}

	@GameTest(template = TEMPLATE)
	public static void text(GameTestHelper helper) {
		expect(helper, "as_text", "7.0", run(helper, "operator_as_text", 7.0));
		expect(helper, "text_length", 5.0, run(helper, "operator_text_length", "hello"));
		expect(helper, "append_text", "abc", run(helper, "operator_append_text", "a", "b", "c"));
		// positions count from 1, as in the original Phi
		expect(helper, "character_code_at", 98.0, run(helper, "operator_character_code_at", "abc", 2.0));
		expect(helper, "character_from_code", "A", run(helper, "operator_character_from_code", 65.0));
		expect(helper, "lower_case", "phi", run(helper, "operator_lower_case", "PhI"));
		expect(helper, "upper_case", "PHI", run(helper, "operator_upper_case", "PhI"));
		expect(helper, "select_text positive", "yes", run(helper, "operator_select_text", "yes", "no", null, 1.0));
		expect(helper, "select_text negative", "no", run(helper, "operator_select_text", "yes", "no", null, -1.0));
		helper.succeed();
	}

	@GameTest(template = TEMPLATE)
	public static void vectors(GameTestHelper helper) {
		expect(helper, "defaulted_vector_construct", new Vector3(1, 5, 5),
				run(helper, "operator_defaulted_vector_construct", 1.0, null, null, 5.0));
		expect(helper, "component_wise_multiply", new Vector3(2, 6, 12),
				run(helper, "operator_vector_component_wise_multiply", new Vector3(1, 2, 3), new Vector3(2, 3, 4)));
		expect(helper, "replace_vector_component", new Vector3(1, 9, 3),
				run(helper, "operator_replace_vector_component", new Vector3(1, 2, 3), null, 9.0));
		expect(helper, "nearest_axial_vector", new Vector3(0, -1, 0),
				run(helper, "operator_nearest_axial_vector", new Vector3(0.2, -3, 1)));
		expect(helper, "round_vector", new Vector3(2, -2, 0),
				run(helper, "operator_round_vector", new Vector3(1.6, -2.4, 0.2)));
		expect(helper, "truncate_vector", new Vector3(1, -2, 0),
				run(helper, "operator_truncate_vector", new Vector3(1.6, -2.4, 0.2)));
		expect(helper, "clamp_vector", new Vector3(0, 2, 0),
				run(helper, "operator_clamp_vector", new Vector3(0, 10, 0), 2.0));
		helper.succeed();
	}

	@GameTest(template = TEMPLATE)
	public static void entities(GameTestHelper helper) {
		Run run = setup(helper, "operator_entity_eye_position", Player.class);
		Object eye;
		try {
			eye = run.piece.execute(run.context);
		} catch (SpellRuntimeException e) {
			helper.fail("entity_eye_position threw " + e.getMessage());
			return;
		}
		expect(helper, "entity_eye_position", Vector3.fromVec3d(run.player.getEyePosition()), eye);
		expect(helper, "entity_sneak_status", 1.0, run(helper, "operator_entity_sneak_status", Player.class));
		helper.succeed();
	}

}
