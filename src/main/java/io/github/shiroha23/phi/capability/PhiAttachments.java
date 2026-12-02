package io.github.shiroha23.phi.capability;

import io.github.shiroha23.phi.Phi;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class PhiAttachments {
	
	public static final DeferredRegister<AttachmentType<?>> attachments = DeferredRegister
			.create(NeoForgeRegistries.ATTACHMENT_TYPES, Phi.modId);
	
	public static final Supplier<AttachmentType<AccelerationCapability>> acceleration = attachments.register(
			"acceleration", () -> AttachmentType.serializable(AccelerationCapability::new).build());
	
	public static void register(IEventBus bus) {
		attachments.register(bus);
	}
	
}
