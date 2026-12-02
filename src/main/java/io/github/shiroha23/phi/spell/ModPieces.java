package io.github.shiroha23.phi.spell;

import io.github.shiroha23.phi.Phi;
import io.github.shiroha23.phi.spell.connector.*;
import io.github.shiroha23.phi.spell.constant.*;
import io.github.shiroha23.phi.spell.operator.*;
import io.github.shiroha23.phi.spell.operator.entity.*;
import io.github.shiroha23.phi.spell.operator.error.*;
import io.github.shiroha23.phi.spell.operator.number.*;
import io.github.shiroha23.phi.spell.operator.text.*;
import io.github.shiroha23.phi.spell.operator.vector.*;
import io.github.shiroha23.phi.spell.operator.vector.raycast.*;
import io.github.shiroha23.phi.spell.selector.*;
import io.github.shiroha23.phi.spell.selector.cable.*;
import io.github.shiroha23.phi.spell.selector.mpu.*;
import io.github.shiroha23.phi.spell.selector.spirit.*;
import io.github.shiroha23.phi.spell.trick.*;
import io.github.shiroha23.phi.spell.trick.acceleration.*;
import io.github.shiroha23.phi.spell.trick.blink.*;
import io.github.shiroha23.phi.spell.trick.cable.*;
import io.github.shiroha23.phi.spell.trick.evaluation.*;
import io.github.shiroha23.phi.spell.trick.marker.*;
import io.github.shiroha23.phi.spell.trick.mpu.*;
import io.github.shiroha23.phi.spell.trick.spirit.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;
import vazkii.psi.api.PsiAPI;
import vazkii.psi.api.spell.SpellPiece;
import vazkii.psi.api.spell.SpellPieceType;

/**
 * Registers Phi's spell pieces. Piece groups are defined by the datapack registry entries in
 * data/phi/psi/spell_piece_group.
 */
@EventBusSubscriber
public class ModPieces {
	
	@SubscribeEvent
	public static void init(RegisterEvent event) {
		event.register(PsiAPI.SPELL_PIECE_REGISTRY_TYPE_KEY, ModPieces::registerAll);
	}
	
	static void registerAll(RegisterEvent.RegisterHelper<SpellPieceType> helper) {
		register(helper, "trick_psion_wave", PsionWaveTrick.class);
		register(helper, "trick_psi_transfer", PsiTransferTrick.class);
		register(helper, "trick_shadow", ShadowTrick.class);
		register(helper, "trick_shadow_sequence", ShadowSequenceTrick.class);
		register(helper, "trick_conjure_marker", ConjureMarkerTrick.class);
		register(helper, "trick_move_marker", MoveMarkerTrick.class);
		register(helper, "trick_caster_blink", CasterBlinkTrick.class);
		register(helper, "trick_swap_blink", SwapBlinkTrick.class);
		register(helper, "trick_swap_blink_position", SwapBlinkPositionTrick.class);
		register(helper, "trick_blink_eidos_reversal", BlinkEidosReversalTrick.class);
		register(helper, "trick_acceleration", AccelerationTrick.class);
		register(helper, "trick_mass_acceleration", MassAccelerationTrick.class);
		register(helper, "trick_acceleration_towards_point", AccelerationTowardsPointTrick.class);
		register(helper, "trick_elastic_anchor", ElasticAnchorTrick.class);
		register(helper, "trick_place_dropped_block", PlaceDroppedBlockTrick.class);
		register(helper, "trick_move_spirit", MoveSpiritTrick.class);
		register(helper, "trick_focus_spirit", FocusSpiritTrick.class);
		register(helper, "trick_defocus_spirit", DefocusSpiritTrick.class);
		register(helper, "trick_early_evaluate", EarlyEvaluateTrick.class);
		register(helper, "trick_reevaluate", ReevaluateTrick.class);
		register(helper, "trick_spin_item_chamber", SpinItemChamberTrick.class);
		register(helper, "trick_save_vector_component", SaveVectorComponentTrick.class);
		register(helper, "trick_write_vector_storage", WriteVectorStorageTrick.class);
		register(helper, "trick_write_text_storage", WriteTextStorageTrick.class);
		register(helper, "trick_write_text_display", WriteTextDisplayTrick.class);
		register(helper, "trick_set_comparator_output", SetComparatorOutputTrick.class);
		register(helper, "trick_set_time", SetTimeTrick.class);
		register(helper, "selector_nearby_markers", NearbyMarkersSelector.class);
		register(helper, "selector_nearby_burning", NearbyBurningSelector.class);
		register(helper, "selector_nearby_spirits", NearbySpiritsSelector.class);
		register(helper, "selector_summoned_spirits", SummonedSpiritsSelector.class);
		register(helper, "selector_saved_vector_component", SavedVectorComponentSelector.class);
		register(helper, "selector_read_vector_storage", ReadVectorStorageSelector.class);
		register(helper, "selector_read_text_storage", ReadTextStorageSelector.class);
		register(helper, "selector_spell_name", SpellNameSelector.class);
		register(helper, "selector_caster_speech", CasterSpeechSelector.class);
		register(helper, "selector_nearby_speech", NearbySpeechSelector.class);
		register(helper, "operator_to_degrees", ToDegreesOperator.class);
		register(helper, "operator_to_radians", ToRadiansOperator.class);
		register(helper, "operator_multiply_accumulate", MultiplyAccumulateOperator.class);
		register(helper, "operator_difference", DifferenceOperator.class);
		register(helper, "operator_div_mod", DivModOperator.class);
		register(helper, "operator_signum_positive_zero", SignumPositiveZeroOperator.class);
		register(helper, "operator_signum_negative_zero", SignumNegativeZeroOperator.class);
		register(helper, "operator_extract_digit", ExtractDigitOperator.class);
		// register(helper, "operator_replace_digit", ReplaceDigitOperator.class);
		register(helper, "operator_defaulted_vector_construct", DefaultedVectorConstructOperator.class);
		register(helper, "operator_vector_component_wise_multiply", ComponentWiseMultiplyVectorOperator.class);
		register(helper, "operator_split_vector", SplitVectorOperator.class);
		register(helper, "operator_replace_vector_component", ReplaceVectorComponentOperator.class);
		register(helper, "operator_precise_raycast", PreciseRaycastOperator.class);
		register(helper, "operator_offset_raycast", OffsetRaycastOperator.class);
		register(helper, "operator_nearest_axial_vector", NearestAxialVectorOperator.class);
		register(helper, "operator_round_vector", RoundVectorOperator.class);
		register(helper, "operator_truncate_vector", TruncateVectorOperator.class);
		register(helper, "operator_clamp_vector", ClampVectorOperator.class);
		register(helper, "operator_focused_block", FocusedBlockOperator.class);
		register(helper, "operator_focused_block_face", FocusedBlockFaceOperator.class);
		register(helper, "operator_entity_sneak_status", EntitySneakStatusOperator.class);
		register(helper, "operator_entity_name", EntityNameOperator.class);
		register(helper, "operator_entity_eye_position", EntityEyePositionOperator.class);
		register(helper, "operator_entity_foot_position", EntityFootPositionOperator.class);
		register(helper, "operator_as_text", AsTextOperator.class);
		register(helper, "operator_text_length", TextLengthOperator.class);
		register(helper, "operator_append_text", AppendTextOperator.class);
		register(helper, "operator_character_code_at", CharacterCodeAtOperator.class);
		register(helper, "operator_character_from_code", CharacterFromCodeOperator.class);
		register(helper, "operator_lower_case", LowerCaseOperator.class);
		register(helper, "operator_upper_case", UpperCaseOperator.class);
		register(helper, "operator_split_text", SplitTextOperator.class);
		register(helper, "operator_split_text_at", SplitTextAtOperator.class);
		register(helper, "operator_number_from_text", NumberFromTextOperator.class);
		register(helper, "operator_select_text", SelectTextOperator.class);
		register(helper, "operator_hash", HashOperator.class);
		register(helper, "operator_error_catcher", ErrorCatcherOperator.class);
		register(helper, "operator_propagate_error", PropagateErrorOperator.class);
		register(helper, "operator_error_status", ErrorStatusOperator.class);
		register(helper, "connector_clockwise", ClockwiseConnector.class);
		register(helper, "connector_counterclockwise", CounterclockwiseConnector.class);
		register(helper, "connector_bidirectional", BidirectionalConnector.class);
		register(helper, "connector_in_out", InOutConnector.class);
		register(helper, "connector_bridge", BridgeConnector.class);
		register(helper, "constant_text", TextConstant.class);
		register(helper, "constant_character_code", CharacterCodeConstant.class);
		register(helper, "constant_formatting_code", FormattingCodeConstant.class);
		register(helper, "constant_line_break", LineBreakConstant.class);
		register(helper, "constant_vector", VectorConstant.class);
	}
	
	static void register(RegisterEvent.RegisterHelper<SpellPieceType> helper, String id,
			Class<? extends SpellPiece> piece) {
		helper.register(Phi.location(id), SpellPieceType.ofClass(piece));
	}
	
}
