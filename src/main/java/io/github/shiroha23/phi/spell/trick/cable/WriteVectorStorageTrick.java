package io.github.shiroha23.phi.spell.trick.cable;

import io.github.shiroha23.phi.block.tile.VSUTile;
import io.github.shiroha23.phi.cable.PeripheralContext;
import io.github.shiroha23.phi.spell.Errors;
import vazkii.psi.api.internal.Vector3;
import vazkii.psi.api.spell.*;
import vazkii.psi.api.spell.param.ParamVector;
import vazkii.psi.api.spell.piece.PieceTrick;

public class WriteVectorStorageTrick extends PieceTrick {
	
	SpellParam<Vector3> direction;
	SpellParam<Vector3> vector;
	
	public WriteVectorStorageTrick(Spell spell) {
		super(spell);
	}
	
	@Override
	public void initParams() {
		addParam(direction = new ParamVector(SpellParam.GENERIC_NAME_DIRECTION, SpellParam.GREEN, false, false));
		addParam(vector = new ParamVector(SpellParam.GENERIC_NAME_VECTOR, SpellParam.RED, false, false));
	}
	
	@Override
	public void addToMetadata(SpellMetadata meta) throws SpellCompilationException {
		meta.addStat(EnumSpellStat.COMPLEXITY, 1);
		meta.addStat(EnumSpellStat.POTENCY, 20);
	}
	
	@Override
	public Object execute(SpellContext context) throws SpellRuntimeException {
		Vector3 dir = getNotNullParamValue(context, direction);
		Vector3 vec = getNotNullParamValue(context, vector);
		var tile = PeripheralContext.get(context).getPeripheral(VSUTile.class, dir);
		Errors.runtimeNull(tile);
		tile.setVector(vec);
		return null;
	}
	
}
