package io.github.shiroha23.phi.spell.trick.acceleration;

import io.github.shiroha23.phi.capability.PhiAttachments;
import io.github.shiroha23.phi.network.AccelerationMessage;
import io.github.shiroha23.phi.network.Messages;
import io.github.shiroha23.phi.spell.Errors;
import io.github.shiroha23.phi.util.ParamHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import vazkii.psi.api.internal.Vector3;
import vazkii.psi.api.spell.EnumSpellStat;
import vazkii.psi.api.spell.Spell;
import vazkii.psi.api.spell.SpellCompilationException;
import vazkii.psi.api.spell.SpellContext;
import vazkii.psi.api.spell.SpellMetadata;
import vazkii.psi.api.spell.SpellParam;
import vazkii.psi.api.spell.SpellRuntimeException;
import vazkii.psi.api.spell.param.ParamEntity;
import vazkii.psi.api.spell.param.ParamNumber;
import vazkii.psi.api.spell.param.ParamVector;
import vazkii.psi.api.spell.piece.PieceTrick;

public class AccelerationTrick extends PieceTrick {
	
	SpellParam<Entity> target;
	SpellParam<Vector3> direction;
	SpellParam<Number> power, time;
	
	public AccelerationTrick(Spell spell) {
		super(spell);
	}
	
	@Override
	public void initParams() {
		addParam(target = new ParamEntity(SpellParam.GENERIC_NAME_TARGET, SpellParam.YELLOW, false, false));
		addParam(direction = new ParamVector(SpellParam.GENERIC_NAME_DIRECTION, SpellParam.GREEN, false, false));
		addParam(power = new ParamNumber(SpellParam.GENERIC_NAME_POWER, SpellParam.RED, false, true));
		addParam(time = new ParamNumber(SpellParam.GENERIC_NAME_TIME, SpellParam.PURPLE, false, true));
	}
	
	@Override
	public void addToMetadata(SpellMetadata meta) throws SpellCompilationException {
		super.addToMetadata(meta);
		double powerVal = ParamHelper.positiveOrZero(this, power);
		Double timeVal = getNotNullParamEvaluation(time).doubleValue();
		if (timeVal <= 0 || timeVal != timeVal.doubleValue()) {
			Errors.compile(SpellCompilationException.NON_POSITIVE_INTEGER);
		}
		meta.addStat(EnumSpellStat.POTENCY, (int) (timeVal * powerVal * 5 + powerVal * 50));
		meta.addStat(EnumSpellStat.COST, (int) (timeVal * powerVal * 75 + powerVal * 100));
	}
	
	@Override
	public Object execute(SpellContext context) throws SpellRuntimeException {
		Entity targetVal = getNotNullParamValue(context, target);
		context.verifyEntity(targetVal);
		if (!context.isInRadius(targetVal)) {
			Errors.runtime(SpellRuntimeException.OUTSIDE_RADIUS);
		}
		int timeVal = getNotNullParamValue(context, time).intValue();
		double powerVal = getNotNullParamValue(context, power).doubleValue() * 0.3;
		Vector3 accel = ParamHelper.nonNull(this, context, direction).copy().normalize().multiply(powerVal);
		targetVal.getData(PhiAttachments.acceleration).addAcceleration(accel, timeVal);
		if (targetVal instanceof Player) {
			Messages.send(new AccelerationMessage(accel, timeVal), (Player) targetVal);
		}
		return null;
	}
	
}
