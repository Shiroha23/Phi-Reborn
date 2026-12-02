package io.github.shiroha23.phi.client;

import com.mojang.logging.LogUtils;
import io.github.shiroha23.phi.Phi;
import io.github.shiroha23.phi.block.CADHolderBlock;
import io.github.shiroha23.phi.block.MPUBlock;
import io.github.shiroha23.phi.block.ModBlocks;
import io.github.shiroha23.phi.block.SpellDisplayBlock;
import io.github.shiroha23.phi.block.tile.CADHolderTile;
import io.github.shiroha23.phi.block.tile.MPUTile;
import io.github.shiroha23.phi.block.tile.SpellDisplayTile;
import io.github.shiroha23.phi.block.tile.TextDisplayTile;
import io.github.shiroha23.phi.item.MPUCAD;
import io.github.shiroha23.phi.spell.constant.CharacterCodeConstant;
import io.github.shiroha23.phi.spell.constant.FormattingCodeConstant;
import io.github.shiroha23.phi.spell.constant.TextConstant;
import io.github.shiroha23.phi.spell.constant.VectorConstant;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import vazkii.psi.api.PsiAPI;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellPiece;
import vazkii.psi.client.gui.GuiProgrammer;
import vazkii.psi.common.block.tile.TileProgrammer;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Dev-only visual check ({@code gradlew runVisualTest}): opens (or creates) the world {@value #WORLD}, builds a
 * showcase of Phi's blocks, opens a programmer holding Phi's custom-drawn pieces, takes screenshots, then quits.
 * Screenshots go to {@code run/screenshots/phi_*.png}. Only active when the {@code phi.visualTest} system property is
 * set. Lives in the gametest source set, so it is never shipped in the jar.
 */
@EventBusSubscriber(modid = Phi.modId, value = Dist.CLIENT)
public final class VisualTestHarness {

	private static final Logger LOGGER = LogUtils.getLogger();
	private static final String WORLD = "phi_visual_test";
	private static final int TIMEOUT_TICKS = 20 * 180;

	private record Step(int tick, Consumer<Minecraft> action) {}

	private final List<Step> steps = new ArrayList<>();
	private int tick = -1;
	private int globalTicks;
	private boolean worldRequested;
	private String lastScreen = "";
	private BlockPos base = BlockPos.ZERO;

	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event) {
		if (!Boolean.getBoolean("phi.visualTest")) return;
		LOGGER.info("[visual test] enabled");
		VisualTestHarness harness = new VisualTestHarness();
		NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> harness.onTick());
	}

	private VisualTestHarness() {
		int t = 40;
		steps.add(new Step(t, mc -> server(mc, this::buildShowcase)));
		steps.add(new Step(t += 100, mc -> shot(mc, "world_machines")));
		// Close-ups of the block entity renderers
		steps.add(new Step(t += 5, mc -> server(mc, (s, p) -> lookFrom(p, -3, 2.2, 2.0, -3, 4))));
		steps.add(new Step(t += 30, mc -> shot(mc, "mpu")));
		steps.add(new Step(t += 5, mc -> server(mc, (s, p) -> lookFrom(p, 2, 2.6, 3.4, 2, 4))));
		steps.add(new Step(t += 30, mc -> shot(mc, "spell_display")));
		steps.add(new Step(t += 5, mc -> server(mc, (s, p) -> lookFrom(p, 0, 1.6, 3, 0, 5))));
		steps.add(new Step(t += 30, mc -> shot(mc, "text_display")));
		// The programmer, with Phi's custom-drawn pieces; a CAD Holder next to it adds Phi's transfer buttons.
		// Psi closes the GUI when the player is more than 8 blocks away, so stand next to it first.
		steps.add(new Step(t += 5, mc -> server(mc, (s, p) -> lookFrom(p, -1, 1.6, 4, -1, 6))));
		steps.add(new Step(t += 20, mc -> {
			if (mc.level.getBlockEntity(programmerPos()) instanceof TileProgrammer programmer) {
				mc.setScreen(new GuiProgrammer(programmer));
			} else {
				LOGGER.error("[visual test] no programmer at {}", programmerPos());
			}
		}));
		steps.add(new Step(t += 30, mc -> shot(mc, "programmer")));
		steps.add(new Step(t += 5, mc -> mc.setScreen(null)));
		steps.add(new Step(t += 5, mc -> server(mc, (s, p) -> p.setGameMode(GameType.SURVIVAL))));
		steps.add(new Step(t += 10, mc -> mc.setScreen(new InventoryScreen(mc.player))));
		steps.add(new Step(t += 20, mc -> shot(mc, "inventory")));
		steps.add(new Step(t += 5, mc -> {
			mc.setScreen(null);
			server(mc, (s, p) -> p.setGameMode(GameType.CREATIVE));
		}));
		steps.add(new Step(t += 20, mc -> {
			LOGGER.info("[visual test] done");
			mc.stop();
		}));
	}

	private void onTick() {
		Minecraft mc = Minecraft.getInstance();
		// Safety net: never leave a dev client hanging around
		if (++globalTicks > TIMEOUT_TICKS) {
			// Fail the Gradle task (mc.stop() would exit with 0 and look like a pass)
			LOGGER.error("[visual test] timed out on screen {}", lastScreen);
			Runtime.getRuntime().halt(1);
			return;
		}
		String screen = mc.screen == null ? "none" : mc.screen.getClass().getName();
		if (!screen.equals(lastScreen)) {
			lastScreen = screen;
			LOGGER.info("[visual test] screen: {}", screen);
		}
		mc.options.pauseOnLostFocus = false;
		if (mc.getTutorial() != null && mc.options.tutorialStep != TutorialSteps.NONE) {
			mc.getTutorial().setStep(TutorialSteps.NONE);
		}
		if (mc.screen instanceof PauseScreen && mc.player != null) mc.setScreen(null);
		if (mc.screen instanceof AccessibilityOnboardingScreen) {
			mc.options.onboardAccessibility = false;
			mc.options.save();
			mc.setScreen(new TitleScreen());
			return;
		}
		if (mc.screen instanceof TitleScreen && !worldRequested) {
			worldRequested = true;
			openOrCreateWorld(mc);
			return;
		}
		if (mc.screen instanceof BackupConfirmScreen confirm && globalTicks % 20 == 0) {
			for (var child : confirm.children()) {
				if (child instanceof Button button && button.getMessage().getContents() instanceof TranslatableContents tc
						&& tc.getKey().equals("selectWorld.backupJoinSkipButton")) {
					button.onPress();
					break;
				}
			}
		}
		if (mc.player == null || mc.getSingleplayerServer() == null) return;
		tick++;
		for (Step step : steps) {
			if (step.tick == tick) {
				try {
					step.action.accept(mc);
				} catch (Exception e) {
					LOGGER.error("[visual test] step at tick {} failed", tick, e);
				}
			}
		}
	}

	private static void openOrCreateWorld(Minecraft mc) {
		if (mc.getLevelSource().levelExists(WORLD)) {
			LOGGER.info("[visual test] opening {}", WORLD);
			mc.createWorldOpenFlows().openWorld(WORLD, () -> mc.setScreen(new TitleScreen()));
		} else {
			LOGGER.info("[visual test] creating {}", WORLD);
			LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL, true,
					new GameRules(), WorldDataConfiguration.DEFAULT);
			mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(1234L, false, false),
					WorldPresets::createNormalWorldDimensions, new TitleScreen());
		}
	}

	private interface ServerAction {
		void run(MinecraftServer server, ServerPlayer player);
	}

	private static void server(Minecraft mc, ServerAction action) {
		MinecraftServer server = mc.getSingleplayerServer();
		server.execute(() -> action.run(server, server.getPlayerList().getPlayers().getFirst()));
	}

	private static void shot(Minecraft mc, String name) {
		mc.getToasts().clear();
		mc.gui.getChat().clearMessages(false);
		Screenshot.grab(mc.gameDirectory, "phi_" + name + ".png", mc.getMainRenderTarget(),
				msg -> LOGGER.info("[visual test] {}", msg.getString()));
	}

	private BlockPos programmerPos() {
		return base.offset(-1, 0, 6);
	}

	private void buildShowcase(MinecraftServer server, ServerPlayer player) {
		ServerLevel level = player.serverLevel();
		player.setGameMode(GameType.CREATIVE);
		level.setDayTime(6000);
		level.setWeatherParameters(6000, 0, false, false);
		// A fixed platform in the sky, so every run (new or reopened world) looks the same
		base = new BlockPos(0, 200, 0);
		player.teleportTo(level, 0.5, 200, -1.5, 0, 0);

		// Clear a room and lay a floor
		for (BlockPos pos : BlockPos.betweenClosed(base.offset(-8, 0, -4), base.offset(8, 8, 10))) {
			level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
		}
		for (BlockPos pos : BlockPos.betweenClosed(base.offset(-8, -1, -4), base.offset(8, -1, 10))) {
			level.setBlockAndUpdate(pos, Blocks.SMOOTH_STONE.defaultBlockState());
		}

		Spell spell = showcaseSpell();

		// Magic Processing Unit, facing the player, with a spell and some Psi
		BlockPos mpuPos = base.offset(-3, 0, 4);
		level.setBlockAndUpdate(mpuPos, ModBlocks.mpu.defaultBlockState().setValue(MPUBlock.FACING, Direction.SOUTH));
		if (level.getBlockEntity(mpuPos) instanceof MPUTile mpu) {
			mpu.setSpell(player, spell);
			mpu.psi = mpu.getPsiCapacity() / 2;
			mpu.message = Component.literal("Hello from Phi");
			sync(mpu);
		}

		// Spell Display on the floor, showing the same spell
		BlockPos displayPos = base.offset(2, 0, 4);
		level.setBlockAndUpdate(displayPos,
				ModBlocks.spellDisplay.defaultBlockState().setValue(SpellDisplayBlock.FACING, Direction.UP));
		if (level.getBlockEntity(displayPos) instanceof SpellDisplayTile display) {
			display.setSpell(spell);
			sync(display);
		}

		// Text Display with a few formatted lines
		BlockPos textPos = base.offset(0, 1, 5);
		level.setBlockAndUpdate(textPos, ModBlocks.textDisplay.defaultBlockState());
		if (level.getBlockEntity(textPos) instanceof TextDisplayTile text) {
			text.setLine("§bPhi Reborn", 1);
			text.setLine("Text Display", 2);
			text.setLine("§cred §agreen §9blue", 3);
		}

		// Psi programmer holding the spell, with a CAD Holder (holding a magazine) next to it
		BlockPos programmerPos = programmerPos();
		level.setBlockAndUpdate(programmerPos, vazkii.psi.common.block.base.ModBlocks.programmer.get().defaultBlockState());
		if (level.getBlockEntity(programmerPos) instanceof TileProgrammer programmer) {
			programmer.spell = spell.copy();
			programmer.onSpellChanged();
			sync(programmer);
		}
		BlockPos holderPos = programmerPos.east();
		level.setBlockAndUpdate(holderPos,
				ModBlocks.cadHolder.defaultBlockState().setValue(CADHolderBlock.FACING, Direction.SOUTH));
		if (level.getBlockEntity(holderPos) instanceof CADHolderTile holder) {
			holder.setItem(new ItemStack(BuiltInRegistries.ITEM.get(Phi.location("large_spell_magazine"))));
		}

		// Other machines
		level.setBlockAndUpdate(base.offset(4, 0, 6), ModBlocks.psimetalCrusher.defaultBlockState());
		level.setBlockAndUpdate(base.offset(-5, 0, 6), ModBlocks.infusionLaser.defaultBlockState());
		level.setBlockAndUpdate(base.offset(5, 0, 3), ModBlocks.vsu.defaultBlockState());
		level.setBlockAndUpdate(base.offset(-5, 0, 3), ModBlocks.textsu.defaultBlockState());

		// Inventory: Phi's items
		var inv = player.getInventory();
		inv.clearContent();
		int slot = 0;
		for (var item : BuiltInRegistries.ITEM) {
			var key = BuiltInRegistries.ITEM.getKey(item);
			// the MPU's virtual CAD is internal and not in the creative tab either
			if (key.getNamespace().equals(Phi.modId) && item != MPUCAD.instance && slot < inv.getContainerSize() - 5) {
				if (slot == 8) slot++; // last hotbar slot stays empty for the camera
				inv.setItem(slot++, new ItemStack(item));
			}
		}

		// Rebuilding a reopened world breaks last run's CAD Holder, which drops its magazine
		level.getEntitiesOfClass(ItemEntity.class, new AABB(base).inflate(16)).forEach(ItemEntity::discard);

		// Keep the hand empty so it doesn't cover the view
		inv.selected = 8;
		lookFrom(player, 0, 2.2, -2, 0, 5);
	}

	/** Puts the player at base + (dx, dy, dz), eyes there, looking at the middle of block base + (lx, 0, lz). */
	private void lookFrom(ServerPlayer p, double dx, double dy, double dz, double lx, double lz) {
		Vec3 eye = new Vec3(base.getX() + 0.5 + dx, base.getY() + dy, base.getZ() + 0.5 + dz);
		Vec3 target = new Vec3(base.getX() + 0.5 + lx, base.getY() + 0.5, base.getZ() + 0.5 + lz);
		Vec3 d = target.subtract(eye);
		float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
		float pitch = (float) Math.toDegrees(-Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)));
		p.teleportTo(p.serverLevel(), eye.x, eye.y - p.getEyeHeight(), eye.z, yaw, pitch);
		// keep the camera where it was put (a creative player that is not flying falls off the platform)
		p.getAbilities().flying = true;
		p.onUpdateAbilities();
	}
	
	private static void sync(BlockEntity entity) {
		entity.setChanged();
		entity.getLevel().sendBlockUpdated(entity.getBlockPos(), entity.getBlockState(), entity.getBlockState(), 3);
	}

	/**
	 * A spell holding every Phi piece that draws something of its own: constants, connectors and the operators with
	 * extra output lines.
	 */
	private static Spell showcaseSpell() {
		Spell spell = new Spell();
		spell.name = "Phi showcase";
		TextConstant text = place(spell, "constant_text", 0, 0);
		text.str = "Phi";
		VectorConstant vector = place(spell, "constant_vector", 1, 0);
		vector.components = new String[] { "1", "2.5", "-3" };
		CharacterCodeConstant ch = place(spell, "constant_character_code", 2, 0);
		ch.ch = 'A';
		FormattingCodeConstant format = place(spell, "constant_formatting_code", 3, 0);
		format.code = 'c';
		place(spell, "constant_line_break", 4, 0);
		place(spell, "connector_clockwise", 0, 2);
		place(spell, "connector_counterclockwise", 1, 2);
		place(spell, "connector_bidirectional", 2, 2);
		place(spell, "connector_in_out", 3, 2);
		place(spell, "connector_bridge", 4, 2);
		place(spell, "operator_div_mod", 0, 4);
		place(spell, "operator_split_text", 1, 4);
		place(spell, "operator_split_text_at", 2, 4);
		place(spell, "operator_split_vector", 3, 4);
		place(spell, "operator_error_catcher", 4, 4);
		place(spell, "trick_psion_wave", 0, 6);
		place(spell, "trick_early_evaluate", 1, 6);
		place(spell, "selector_nearby_markers", 2, 6);
		place(spell, "operator_hash", 3, 6);
		place(spell, "trick_set_time", 4, 6);
		return spell;
	}

	@SuppressWarnings("unchecked")
	private static <T extends SpellPiece> T place(Spell spell, String id, int x, int y) {
		SpellPiece piece = Objects.requireNonNull(PsiAPI.SPELL_PIECE_REGISTRY.get(Phi.location(id)), id).create(spell);
		piece.x = x;
		piece.y = y;
		piece.isInGrid = true;
		spell.grid.gridData[x][y] = piece;
		return (T) piece;
	}

}
