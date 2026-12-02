package io.github.shiroha23.phi.item;

import io.github.shiroha23.phi.Phi;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import vazkii.psi.api.internal.Vector3;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class PhiDataComponents {

	public static final DeferredRegister<DataComponentType<?>> components = DeferredRegister
			.create(Registries.DATA_COMPONENT_TYPE, Phi.modId);

	/**
	 * Bullets stored in a spell magazine.
	 */
	public static final Supplier<DataComponentType<ItemContainerContents>> magazineBullets = register(
			"magazine_bullets", builder -> builder.persistent(ItemContainerContents.CODEC)
					.networkSynchronized(ItemContainerContents.STREAM_CODEC).cacheEncoding());

	/**
	 * Vectors stored in a spell magazine.
	 */
	public static final Supplier<DataComponentType<List<Vector3>>> magazineVectors = register("magazine_vectors",
			builder -> builder.persistent(Vector3.CODEC.listOf())
					.networkSynchronized(Vector3.STREAM_CODEC.apply(ByteBufCodecs.list())));

	/**
	 * The spirit summoned by a spirit summoning talisman.
	 */
	public static final Supplier<DataComponentType<UUID>> spirit = register("spirit",
			builder -> builder.persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC));

	private static <T> Supplier<DataComponentType<T>> register(String name,
			UnaryOperator<DataComponentType.Builder<T>> builder) {
		return components.register(name, () -> builder.apply(DataComponentType.builder()).build());
	}

	public static void register(IEventBus bus) {
		components.register(bus);
	}

}
