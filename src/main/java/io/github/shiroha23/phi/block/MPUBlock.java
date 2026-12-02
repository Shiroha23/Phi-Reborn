package io.github.shiroha23.phi.block;

import io.github.shiroha23.phi.Phi;
import io.github.shiroha23.phi.block.tile.MPUTile;
import io.github.shiroha23.phi.cable.CableNetwork;
import io.github.shiroha23.phi.util.RedstoneMode;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import vazkii.psi.api.spell.ISpellAcceptor;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.common.item.ItemCAD;
import vazkii.psi.common.item.ItemSpellDrive;

import java.util.List;

public class MPUBlock extends HorizontalDirectionalBlock implements EntityBlock {
	
	public static final MapCodec<MPUBlock> CODEC = simpleCodec(properties -> new MPUBlock());
	
	public static final String id = "mpu";
	
	public MPUBlock() {
		super(Properties.of().mapColor(MapColor.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE).strength(5, 10).sound(SoundType.METAL).noOcclusion());
		registerDefaultState(getStateDefinition().any().setValue(FACING, Direction.NORTH));
	}
	
	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag advanced) {
		tooltip.add(Component.translatable("block." + Phi.modId + ".mpu.desc"));
	}
	
	@Override
	protected ItemInteractionResult useItemOn(ItemStack item, BlockState state, Level world, BlockPos pos, Player player,
			InteractionHand hand, BlockHitResult rayTraceResult) {
		BlockEntity tile = world.getBlockEntity(pos);
		if (!(tile instanceof MPUTile)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		if (item.getItem() == Items.REDSTONE_TORCH) {
			((MPUTile) tile).redstoneMode = RedstoneMode.values()[(((MPUTile) tile).redstoneMode.ordinal() + 1)
					% RedstoneMode.values().length];
			player.displayClientMessage(
					Component.translatable(Phi.modId + ".redstone_mode." + ((MPUTile) tile).redstoneMode), true);
			return ItemInteractionResult.sidedSuccess(world.isClientSide);
		}
		if (!ItemCAD.isTruePlayer(player)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		Spell spell;
		if (item.getItem() instanceof ItemSpellDrive) {
			spell = ItemSpellDrive.getSpell(item);
		} else {
			if (!ISpellAcceptor.isAcceptor(item)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
			ISpellAcceptor acceptor = ISpellAcceptor.acceptor(item);
			if (!acceptor.containsSpell()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
			spell = acceptor.getSpell();
		}
		if (!world.isClientSide && spell != null) {
			((MPUTile) tile).setSpell(player, spell);
		}
		return ItemInteractionResult.sidedSuccess(world.isClientSide);
	}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}
	
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
	}
	
	@Override
	public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean isMoving) {
		if (!world.isClientSide) CableNetwork.rebuild(world, pos);
	}
	
	@Override
	@SuppressWarnings("deprecation")
	public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean flag) {
		super.onRemove(state, world, pos, newState, flag);
		if (!world.isClientSide) CableNetwork.rebuild(world, pos);
	}
	
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new MPUTile(pos, state);
	}
	
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
		return type != MPUTile.type ? null : (level, pos, state1, tile) -> ((MPUTile) tile).tick();
	}
	
	@Override
	public int getAnalogOutputSignal(BlockState state, Level world, BlockPos pos) {
		BlockEntity tile = world.getBlockEntity(pos);
		if (!(tile instanceof MPUTile)) return 0;
		return ((MPUTile) tile).comparatorSignal;
	}
	
	@Override
	public boolean hasAnalogOutputSignal(BlockState state) {
		return true;
	}
	
	@Override
	protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}
	
}
