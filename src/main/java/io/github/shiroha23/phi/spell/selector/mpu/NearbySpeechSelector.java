package io.github.shiroha23.phi.spell.selector.mpu;

import io.github.shiroha23.phi.spell.ITooltipPiece;
import java.util.function.Consumer;

import io.github.shiroha23.phi.block.ModBlocks;
import io.github.shiroha23.phi.block.tile.MPUTile;
import io.github.shiroha23.phi.block.tile.MPUTile.MPUCaster;
import io.github.shiroha23.phi.spell.Errors;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.api.spell.SpellRuntimeException;
import vazkii.psi.api.spell.piece.PieceSelector;

import java.util.List;

@EventBusSubscriber
public class NearbySpeechSelector extends PieceSelector implements ITooltipPiece {
	
	public NearbySpeechSelector(Spell spell) {
		super(spell);
	}
	
	// TODO Remove dependency on MPU
	
	@Override
	public void addToTooltipAfterShift(List<Component> tooltip, Consumer<List<Component>> defaultTooltip) {
		tooltip.add(Component.translatable("phi.tooltip.require_mpu"));
		defaultTooltip.accept(tooltip);
	}
	
	@Override
	public Object execute(SpellContext context) throws SpellRuntimeException {
		if (!(context.caster instanceof MPUCaster)) Errors.noMpu.runtime();
		return ((MPUCaster) context.caster).getNearbySpeech();
	}
	
	@Override
	public Class<?> getEvaluationType() {
		return String.class;
	}
	
	@SubscribeEvent
	public static void speech(ServerChatEvent event) {
		Player player = event.getPlayer();
		if (!(player.level() instanceof ServerLevel)) return;
		BlockPos pos = player.blockPosition();
		PoiManager poiManager = ((ServerLevel) player.level()).getPoiManager();
		poiManager.getInRange(type -> type.value() == ModBlocks.mpuPOI, pos, (int) SpellContext.MAX_DISTANCE, Occupancy.ANY)
				.forEach(poi -> player.level().getServer().execute(() -> {
					BlockEntity tile = player.level().getBlockEntity(poi.getPos());
					if (tile instanceof MPUTile) ((MPUTile) tile).setNearbySpeech(event.getRawText());
				}));
	}
	
}
