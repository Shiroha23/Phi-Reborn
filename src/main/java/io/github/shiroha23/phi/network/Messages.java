package io.github.shiroha23.phi.network;

import io.github.shiroha23.phi.Phi;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@EventBusSubscriber
public class Messages {
	
	static final String version = "2";
	
	private static final Map<Class<?>, CustomPacketPayload.Type<?>> types = new HashMap<>();
	
	@SubscribeEvent
	public static void init(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar registrar = event.registrar(version);
		toClient(registrar, "acceleration", AccelerationMessage.class, AccelerationMessage::new);
		toClient(registrar, "gravity", GravityMessage.class, GravityMessage::new);
		toClient(registrar, "cad_scan", CADScanMessage.class, CADScanMessage::new);
		toServer(registrar, "program_transfer", ProgramTransferMessage.class, ProgramTransferMessage::new);
		toServer(registrar, "program_transfer_slot", ProgramTransferSlotMessage.class, ProgramTransferSlotMessage::new);
	}
	
	@SuppressWarnings("unchecked")
	static <T extends Message> CustomPacketPayload.Type<T> type(Class<T> clazz) {
		return (CustomPacketPayload.Type<T>) types.get(clazz);
	}
	
	private static <T extends Message> CustomPacketPayload.Type<T> createType(String name, Class<T> clazz) {
		CustomPacketPayload.Type<T> type = new CustomPacketPayload.Type<>(
		ResourceLocation.fromNamespaceAndPath(Phi.modId, name));
		types.put(clazz, type);
		return type;
	}
	
	private static <T extends Message> StreamCodec<RegistryFriendlyByteBuf, T> codec(
			Function<RegistryFriendlyByteBuf, T> decoder) {
		return StreamCodec.of((buf, msg) -> msg.encode(buf), decoder::apply);
	}
	
	private static <T extends Message> void toClient(PayloadRegistrar registrar, String name, Class<T> clazz,
			Function<RegistryFriendlyByteBuf, T> decoder) {
		registrar.playToClient(createType(name, clazz), codec(decoder), Message::receive);
	}
	
	private static <T extends Message> void toServer(PayloadRegistrar registrar, String name, Class<T> clazz,
			Function<RegistryFriendlyByteBuf, T> decoder) {
		registrar.playToServer(createType(name, clazz), codec(decoder), Message::receive);
	}
	
	public static void send(Message message, Player player) {
		if (player instanceof ServerPlayer serverPlayer && !(serverPlayer instanceof net.neoforged.neoforge.common.util.FakePlayer)) {
			PacketDistributor.sendToPlayer(serverPlayer, message);
		}
	}
	
	public static void sendToTracking(Message message, ServerLevel level, ChunkPos chunk) {
		PacketDistributor.sendToPlayersTrackingChunk(level, chunk, message);
	}
	
	public static void sendToServer(Message message) {
		PacketDistributor.sendToServer(message);
	}
	
}
