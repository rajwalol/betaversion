package com.birowo.client.platform.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.Text;

import com.birowo.client.features.misc.NameProtectFeature;

@Mixin(ChatHud.class)
public abstract class ChatHudMixin {
	@ModifyVariable(
			method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;"
					+ "Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
			at = @At("HEAD"), argsOnly = true, index = 1, require = 1, expect = 1)
	private Text birowo$protectChatMessage(Text text) {
		return NameProtectFeature.protect(text);
	}
}
