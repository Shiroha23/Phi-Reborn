package io.github.shiroha23.phi.spell.trick.cable;

import io.github.shiroha23.phi.block.tile.TextDisplayTile;
import io.github.shiroha23.phi.cable.PeripheralContext;
import io.github.shiroha23.phi.spell.Errors;
import io.github.shiroha23.phi.spell.Param;
import io.github.shiroha23.phi.spell.param.TextParam;
import vazkii.psi.api.internal.Vector3;
import vazkii.psi.api.spell.*;
import vazkii.psi.api.spell.param.ParamNumber;
import vazkii.psi.api.spell.param.ParamVector;
import vazkii.psi.api.spell.piece.PieceTrick;

public class WriteTextDisplayTrick extends PieceTrick {
	
	SpellParam<Vector3> direction;
	SpellParam<String> text;
	SpellParam<Number> line;
	
	public WriteTextDisplayTrick(Spell spell) {
		super(spell);
	}
	
	@Override
	public void initParams() {
		addParam(direction = new ParamVector(SpellParam.GENERIC_NAME_DIRECTION, SpellParam.GREEN, false, false));
		addParam(text = new TextParam(Param.text.name, SpellParam.RED, false, false));
		addParam(line = new ParamNumber(Param.line.name, SpellParam.BLUE, true, false));
	}
	
	@Override
	public void addToMetadata(SpellMetadata meta) throws SpellCompilationException {
		meta.addStat(EnumSpellStat.COMPLEXITY, 1);
		meta.addStat(EnumSpellStat.POTENCY, 5);
	}
	
	@Override
	public Object execute(SpellContext context) throws SpellRuntimeException {
		Vector3 dir = getNotNullParamValue(context, direction);
		String str = getNotNullParamValue(context, text);
		var tile = PeripheralContext.get(context).getPeripheral(TextDisplayTile.class, dir);
		Errors.runtimeNull(tile);
		if (paramSides.get(line).isEnabled()) {
			tile.setLine(str, getNotNullParamValue(context, line).intValue());
		} else {
			tile.appendLine(str);
		}
		return null;
	}
	
}
