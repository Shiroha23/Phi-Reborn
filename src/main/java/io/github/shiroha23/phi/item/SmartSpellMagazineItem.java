package io.github.shiroha23.phi.item;

import io.github.shiroha23.phi.Phi;
import net.minecraft.world.item.ItemStack;
import vazkii.psi.api.PsiAPI;
import vazkii.psi.api.cad.EnumCADComponent;
import vazkii.psi.api.cad.ICAD;
import vazkii.psi.api.cad.ISocketable;
import vazkii.psi.api.spell.LoopcastEndEvent;
import vazkii.psi.api.spell.PreSpellCastEvent;
import vazkii.psi.api.event.PsiEvents;
import vazkii.psi.common.core.handler.PlayerData;

public class SmartSpellMagazineItem extends SpellMagazineItem {
	
	public static final String tagSmartResetSlot = Phi.modId + ":smart_reset_slot";
	
	public SmartSpellMagazineItem(String id, int sockets, int bandwidth, int vectors) {
		super(id, sockets, bandwidth, vectors);
	}
	
	public static void registerEvents() {
		PsiEvents.register(PreSpellCastEvent.class, SmartSpellMagazineItem::preCast);
		PsiEvents.register(LoopcastEndEvent.class, SmartSpellMagazineItem::loopcastEnd);
	}
	
	static void preCast(PreSpellCastEvent event) {
		// Heuristic to get manual CAD casts while remaining compatible with addon assemblies
		if (!event.getContext().tool.isEmpty()) return;
		ItemStack item = event.getCad();
		if (!(item.getItem() instanceof ICAD cad) || !ISocketable.isSocketable(item)) return;
		ItemStack socket = cad.getComponentInSlot(item, EnumCADComponent.SOCKET);
		if (socket.getItem() instanceof SmartSpellMagazineItem) {
			event.getPlayerData().getCustomData().putInt(tagSmartResetSlot,
					ISocketable.socketable(item).getSelectedSlot());
		}
	}
	
	static void loopcastEnd(LoopcastEndEvent event) {
		if (!(event.getPlayerData() instanceof PlayerData data) || data.lastTickLoopcastStack == null
				|| !(data.lastTickLoopcastStack.getItem() instanceof ICAD))
			return;
		ItemStack item = PsiAPI.getPlayerCAD(event.getPlayer());
		if (!(item.getItem() instanceof ICAD cad) || !ISocketable.isSocketable(item)) return;
		ItemStack socket = cad.getComponentInSlot(item, EnumCADComponent.SOCKET);
		if (socket.getItem() instanceof SmartSpellMagazineItem) {
			var custom = event.getPlayerData().getCustomData();
			int slot = custom.contains(tagSmartResetSlot) ? custom.getInt(tagSmartResetSlot) : 0;
			ISocketable.socketable(item).setSelectedSlot(slot);
		}
	}
	
}
