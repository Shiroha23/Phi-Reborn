package io.github.shiroha23.phi.block.tile;

import io.github.shiroha23.phi.block.InfusionLaserBlock;
import io.github.shiroha23.phi.util.IPsiAcceptor;
import io.github.shiroha23.phi.util.IWaveImpacted;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.neoforged.neoforge.network.PacketDistributor;
import vazkii.psi.api.cad.ICADColorizer;
import vazkii.psi.api.recipe.ITrickRecipe;
import vazkii.psi.api.spell.piece.PieceCraftingTrick;
import vazkii.psi.common.crafting.ModCraftingRecipes;
import vazkii.psi.common.network.PsiNetwork;
import vazkii.psi.common.network.message.MessageVisualEffect;
import vazkii.psi.common.spell.trick.infusion.PieceTrickInfusion;

import java.util.List;
import java.util.Optional;

public class InfusionLaserTile extends BlockEntity implements IWaveImpacted, IPsiAcceptor {
	
	public static BlockEntityType<InfusionLaserTile> type;
	
	public static final String tagPsi = "psi";
	public static final String tagCad = "cad";
	
	public int psi;
	
	public InfusionLaserTile(BlockPos pos, BlockState state) {
		super(type, pos, state);
	}
	
	@Override
	public void addPsi(int amount) {
		if (amount == 0) return;
		psi = Math.max(0, psi + amount);
		int capacity = getPsiCapacity();
		if (psi >= capacity) {
			infuse();
			psi -= capacity;
		}
		setChanged();
	}
	
	public int getPsiCapacity() {
		return 1200; // Trick: Infusion cost
	}
	
	public void infuse() {
		// Emulate CAD crafting but limited to 1 item per cast
		if (level.isClientSide) return;
		Direction dir = getBlockState().getValue(InfusionLaserBlock.FACING);
		Vec3 focus = Vec3.atCenterOf(worldPosition.relative(dir));
		List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, AABB.ofSize(focus, 1, 1, 1));
		PieceCraftingTrick piece = new PieceTrickInfusion(null);
		for (ItemEntity item : items) {
			ItemStack stack = item.getItem();
			SingleRecipeInput input = new SingleRecipeInput(stack);
			Optional<RecipeHolder<ITrickRecipe>> recipe = level.getRecipeManager()
					.getAllRecipesFor(ModCraftingRecipes.TRICK_RECIPE_TYPE.get()).stream()
					.filter(r -> r.value().matches(input, level))
					.filter(r -> r.value().getPiece() == null || r.value().getPiece().canCraft(piece)).findFirst();
			if (recipe.isPresent()) {
				PsiNetwork.sendToPlayersTracking(item, new MessageVisualEffect(ICADColorizer.DEFAULT_SPELL_COLOR,
						item.getX(), item.getY(), item.getZ(), item.getBbWidth(), item.getBbHeight(), 0,
						MessageVisualEffect.TYPE_CRAFT));
				ItemStack result = recipe.get().value().getResultItem(level.registryAccess()).copy();
				stack.shrink(1);
				if (stack.isEmpty()) item.discard();
				else item.setItem(stack);
				level.addFreshEntity(new ItemEntity(level, item.getX(), item.getY(), item.getZ(), result));
				return;
			}
		}
		PacketDistributor.sendToPlayersTrackingChunk((ServerLevel) level, new net.minecraft.world.level.ChunkPos(worldPosition),
				new MessageVisualEffect(ICADColorizer.DEFAULT_SPELL_COLOR, focus.x, focus.y, focus.z, 0.25f, 0.25f, 0,
						MessageVisualEffect.TYPE_CRAFT));
	}
	
	@Override
	public void waveImpact(Float frequency, float focus) {
		addPsi(-Math.round(frequency * focus * 4));
	}
	
	@Override
	protected void loadAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
		super.loadAdditional(nbt, registries);
		psi = nbt.getInt(tagPsi);
	}
	
	@Override
	protected void saveAdditional(CompoundTag nbt, HolderLookup.Provider registries) {
		super.saveAdditional(nbt, registries);
		nbt.putInt(tagPsi, psi);
	}
	
}
