package io.github.shiroha23.phi.spell.constant;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.shiroha23.phi.spell.Param;
import io.github.shiroha23.phi.spell.param.TextParam;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import vazkii.psi.api.spell.*;

public class FormattingCodeConstant extends SpellPiece {
	
	public static final String tagValue = "value";
	
	SpellParam<String> prefix;
	
	public char code;
	
	public FormattingCodeConstant(Spell spell) {
		super(spell);
	}
	
	@Override
	public void initParams() {
		addParam(prefix = new TextParam(Param.pre.name, SpellParam.GRAY, true, true));
		code = '-';
	}
	
	@Override
	public boolean interceptKeystrokes() {
		return true;
	}
	
	@Override
	public boolean onCharTyped(char ch, int key, boolean doit) {
		if (ch != '-' && ChatFormatting.getByCode(ch) == null) return false;
		if (doit) {
			this.code = ch;
		}
		return true;
	}
	
	@Override
	public Object execute(SpellContext context) throws SpellRuntimeException {
		return getParamValueOrDefault(context, prefix, "") + "\u00a7" + (code == '-' ? "" : code);
	}
	
	@Override
	public void writeToNBT(CompoundTag nbt) {
		super.writeToNBT(nbt);
		nbt.putString(tagValue, String.valueOf(code));
	}
	
	@Override
	public void readFromNBT(CompoundTag nbt) {
		super.readFromNBT(nbt);
		String str = nbt.getString(tagValue);
		if (str.length() != 1) code = '-';
		else {
			code = str.charAt(0);
			if (ChatFormatting.getByCode(code) == null) code = '-';
		}
	}
	
	@Override
	public Class<?> getEvaluationType() {
		return String.class;
	}
	
	@Override
	public EnumPieceType getPieceType() {
		return EnumPieceType.CONSTANT;
	}
	
	@Override
	public Object evaluate() throws SpellCompilationException {
		return getParamEvaluationeOrDefault(prefix, "") + "\u00a7" + (code == '-' ? "" : code);
	}
	
}
