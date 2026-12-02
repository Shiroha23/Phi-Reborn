package io.github.shiroha23.phi.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import vazkii.psi.api.cad.EnumCADComponent;
import vazkii.psi.api.cad.ICAD;
import vazkii.psi.api.cad.ISocketable;
import vazkii.psi.api.spell.SpellCastEvent;
import vazkii.psi.api.event.PsiEvents;
import vazkii.psi.common.core.handler.PlayerData;
import vazkii.psi.common.item.ItemCAD;


public class CompoundSpellMagazineItem extends SpellMagazineItem {
	
	public CompoundSpellMagazineItem(String id, int sockets, int bandwidth, int vectors) {
		super(id, sockets, bandwidth, vectors);
	}
	
	static final ThreadLocal<Boolean> compoundCasting = ThreadLocal.withInitial(() -> false);
	
	public static void registerEvents() {
		PsiEvents.register(SpellCastEvent.class, CompoundSpellMagazineItem::cast);
	}
	
	static void cast(SpellCastEvent event) {
		if (compoundCasting.get()) return;
		ItemStack item = event.cad;
		if (!event.context.tool.isEmpty() || event.context.focalPoint != event.player
				|| !(item.getItem() instanceof ICAD) || !ISocketable.isSocketable(item))
			return;
		ICAD cad = (ICAD) item.getItem();
		Item socket = cad.getComponentInSlot(item, EnumCADComponent.SOCKET).getItem();
		if (socket instanceof CompoundSpellMagazineItem) {
			compoundCasting.set(true);
			ISocketable socketable = ISocketable.socketable(item);
			try {
				if (!(event.playerData instanceof PlayerData data)) return;
				boolean didOverflow = data.overflowed;
				int index = 1;
				for (int i = 0; i < ((CompoundSpellMagazineItem) socket).sockets; i++) {
					if (i == socketable.getSelectedSlot()) continue;
					data.overflowed = false; // ignore mid-cast overflows
					final int currentIndex = index++;
					ItemCAD.cast(event.context.caster.level(), event.player, data, socketable.getBulletInSocket(i),
							event.cad, 0, 10, 0, ctx -> ctx.loopcastIndex = currentIndex);
					didOverflow |= data.overflowed;
				}
				data.overflowed = data.overflowed || didOverflow;
			} finally {
				compoundCasting.set(false);
			}
		}
	}
	
}
