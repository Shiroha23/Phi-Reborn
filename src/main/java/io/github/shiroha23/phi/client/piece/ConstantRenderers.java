package io.github.shiroha23.phi.client.piece;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.shiroha23.phi.spell.constant.CharacterCodeConstant;
import io.github.shiroha23.phi.spell.constant.FormattingCodeConstant;
import io.github.shiroha23.phi.spell.constant.TextConstant;
import io.github.shiroha23.phi.spell.constant.VectorConstant;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import vazkii.psi.client.gui.GuiProgrammer;

public class ConstantRenderers {

	public static void register() {
		PieceRenderers.register(TextConstant.class, new PieceRenderer<>() {

			@Override
			public void drawAdditional(TextConstant piece, PoseStack ms, MultiBufferSource buffers, int light) {
				if (piece.str.length() > 5) piece.str = piece.str.substring(0, 5);
				Font font = Minecraft.getInstance().font;
				String rstr = piece.str.replaceAll(" ", "§8_§r");
				if (rstr.isEmpty()) rstr = "§8Text";
				ms.pushPose();
				ms.translate(8 - font.width(rstr) / 4f, 4, 0);
				ms.scale(0.5f, 0.5f, 1);
				drawString(font, rstr, 0xFFFFFF, ms, buffers, light);
				ms.popPose();
			}

		});
		PieceRenderers.register(CharacterCodeConstant.class, new PieceRenderer<>() {

			@Override
			public void drawAdditional(CharacterCodeConstant piece, PoseStack ms, MultiBufferSource buffers,
					int light) {
				Font font = Minecraft.getInstance().font;
				ms.pushPose();
				String rstr = "§8" + piece.ch;
				ms.translate(8 - font.width(rstr) / 2f, 2, 0);
				drawString(font, rstr, 0xFFFFFF, ms, buffers, light);
				ms.popPose();
				ms.pushPose();
				rstr = Integer.toString(piece.ch);
				ms.translate(8 - font.width(rstr) / 4f, 10, 0);
				ms.scale(0.5f, 0.5f, 1);
				drawString(font, rstr, 0xFFFFFF, ms, buffers, light);
				ms.popPose();
			}

		});
		PieceRenderers.register(FormattingCodeConstant.class, new PieceRenderer<>() {

			@Override
			public void drawAdditional(FormattingCodeConstant piece, PoseStack ms, MultiBufferSource buffers,
					int light) {
				Font font = Minecraft.getInstance().font;
				ms.pushPose();
				var format = ChatFormatting.getByCode(piece.code);
				if (format == null) format = ChatFormatting.RESET;
				var rstr = FormattedCharSequence.codepoint(167, Style.EMPTY.applyLegacyFormat(format));
				if (piece.code != '-') {
					rstr = FormattedCharSequence.fromPair(rstr, FormattedCharSequence.codepoint(piece.code, Style.EMPTY));
				}
				ms.translate(8 - font.width(rstr) / 2f, 4, 0);
				font.drawInBatch(rstr, 0, 0, 0xFFFFFF, false, ms.last().pose(), buffers, Font.DisplayMode.NORMAL, 0,
						light);
				ms.popPose();
			}

		});
		PieceRenderers.register(VectorConstant.class, new PieceRenderer<>() {

			@Override
			public void drawAdditional(VectorConstant piece, PoseStack ms, MultiBufferSource buffers, int light) {
				Font font = Minecraft.getInstance().font;
				boolean selected = Minecraft.getInstance().screen instanceof GuiProgrammer
						&& GuiProgrammer.selectedX == piece.x && GuiProgrammer.selectedY == piece.y;
				ms.pushPose();
				ms.translate(2, 2, 0);
				ms.scale(0.5f, 0.5f, 1);
				for (int i = 0; i < 3; i++) {
					if (piece.components[i].length() > 5) piece.components[i] = "0";
					int color = (selected && VectorConstant.selectedComponent == i) ? 0xFFFFFF
							: 0x808080 | 0xFF << ((2 - i) * 8);
					drawString(font, piece.components[i], color, ms, buffers, light);
					ms.translate(0, 8, 0);
				}
				ms.popPose();
			}

		});
	}

	static void drawString(Font font, String str, int color, PoseStack ms, MultiBufferSource buffers, int light) {
		font.drawInBatch(str, 0, 0, color, false, ms.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, light);
	}

}
