package io.github.shiroha23.phi.item;

import io.github.shiroha23.phi.Phi;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import vazkii.psi.api.PsiAPI;
import vazkii.psi.api.cad.EnumCADComponent;
import vazkii.psi.api.cad.EnumCADStat;
import vazkii.psi.api.cad.ICAD;
import vazkii.psi.api.cad.ICADComponent;

import java.util.List;

@EventBusSubscriber
public class BloodConverterItem extends Item implements ICADComponent {
	
	public final String id;
	
	public float damageMultiplier;
	
	public BloodConverterItem(String id, float damageMultiplier) {
		super(new Properties().stacksTo(1));
		this.id = id;
		this.damageMultiplier = damageMultiplier;
	}
	
	@Override
	public EnumCADComponent getComponentType(ItemStack stack) {
		return EnumCADComponent.BATTERY;
	}
	
	@Override
	public int getCADStatValue(ItemStack stack, EnumCADStat stat) {
		return 0;
	}
	
	@Override
	public void appendHoverText(ItemStack item, TooltipContext context, List<Component> tooltip, TooltipFlag advanced) {
		tooltip.add(Component.translatable("item." + Phi.modId + "." + id + ".desc"));
		tooltip.add(Component.literal(" ")
				.append(Component.translatable(Phi.modId + ".cadstat.overflow_damage")
						.withStyle(ChatFormatting.AQUA))
				.append(": ").append(Component.translatable("-" + 100 * (1 - damageMultiplier) + "%")
						.withStyle(ChatFormatting.GREEN)));
	}
	
	@SubscribeEvent
	public static void overflowDamage(LivingIncomingDamageEvent event) {
		if (!event.getSource().is(Phi.psiOverload) || !(event.getEntity() instanceof Player player)) return;
		ItemStack item = PsiAPI.getPlayerCAD(player);
		if (!(item.getItem() instanceof ICAD cad)) return;
		Item battery = cad.getComponentInSlot(item, EnumCADComponent.BATTERY).getItem();
		if (battery instanceof BloodConverterItem) {
			event.setAmount(event.getAmount() * ((BloodConverterItem) battery).damageMultiplier);
		}
	}
	
}
