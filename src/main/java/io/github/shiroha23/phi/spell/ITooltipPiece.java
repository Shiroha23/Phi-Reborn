package io.github.shiroha23.phi.spell;

import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Consumer;

/**
 * A spell piece that customizes its extended (shift) tooltip in the programmer.
 * Only called on the client.
 */
public interface ITooltipPiece {

	/**
	 * @param defaultTooltip appends Psi's default extended tooltip to the given list
	 */
	void addToTooltipAfterShift(List<Component> tooltip, Consumer<List<Component>> defaultTooltip);

}
