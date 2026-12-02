package io.github.shiroha23.phi.spell.trick.cable;

import io.github.shiroha23.phi.block.tile.TextSUTile;
import io.github.shiroha23.phi.cable.PeripheralContext;
import io.github.shiroha23.phi.spell.Errors;
import io.github.shiroha23.phi.spell.Param;
import io.github.shiroha23.phi.spell.param.TextParam;
import vazkii.psi.api.internal.Vector3;
import vazkii.psi.api.spell.*;
import vazkii.psi.api.spell.param.ParamVector;
import vazkii.psi.api.spell.piece.PieceTrick;

public class WriteTextStorageTrick extends PieceTrick {
	
	SpellParam<Vector3> direction;
	SpellParam<String> text;
	
	public WriteTextStorageTrick(Spell spell) {
		super(spell);
	}
	
	@Override
	public void initParams() {
		addParam(direction = new ParamVector(SpellParam.GENERIC_NAME_DIRECTION, SpellParam.GREEN, false, false));
		addParam(text = new TextParam(Param.text.name, SpellParam.RED, false, false));
	}
	
	@Override
	public void addToMetadata(SpellMetadata meta) throws SpellCompilationException {
		meta.addStat(EnumSpellStat.COMPLEXITY, 1);
		meta.addStat(EnumSpellStat.POTENCY, 20);
	}
	
	@Override
	public Object execute(SpellContext context) throws SpellRuntimeException {
		Vector3 dir = getNotNullParamValue(context, direction);
		String str = getNotNullParamValue(context, text);
		var tile = PeripheralContext.get(context).getPeripheral(TextSUTile.class, dir);
		Errors.runtimeNull(tile);
		tile.setText(str);
		return null;
	}
	
}
