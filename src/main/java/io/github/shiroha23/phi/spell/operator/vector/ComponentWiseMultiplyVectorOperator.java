package io.github.shiroha23.phi.spell.operator.vector;

import vazkii.psi.api.internal.Vector3;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.api.spell.SpellParam;
import vazkii.psi.api.spell.SpellRuntimeException;
import vazkii.psi.api.spell.param.ParamVector;
import vazkii.psi.api.spell.piece.PieceOperator;

public class ComponentWiseMultiplyVectorOperator extends PieceOperator {
	
	SpellParam<Vector3> a, b, c;
	
	public ComponentWiseMultiplyVectorOperator(Spell spell) {
		super(spell);
	}
	
	@Override
	public void initParams() {
		addParam(a = new ParamVector(SpellParam.GENERIC_NAME_VECTOR1, SpellParam.GREEN, false, false));
		addParam(b = new ParamVector(SpellParam.GENERIC_NAME_VECTOR2, SpellParam.GREEN, false, false));
		addParam(c = new ParamVector(SpellParam.GENERIC_NAME_VECTOR3, SpellParam.GREEN, true, false));
	}
	
	@Override
	public Class<?> getEvaluationType() {
		return Vector3.class;
	}
	
	@Override
	public Object execute(SpellContext context) throws SpellRuntimeException {
		Vector3 av = getNotNullParamValue(context, a);
		Vector3 bv = getNotNullParamValue(context, b);
		Vector3 cv = getParamValueOrDefault(context, c, new Vector3(1, 1, 1));
		return new Vector3(av.x * bv.x * cv.x, av.y * bv.y * cv.y, av.z * bv.z * cv.z);
	}
	
}
