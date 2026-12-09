package org.apostasy.tagged.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.commands.MsgCommand;
import net.minecraft.server.level.ServerPlayer;
import org.apostasy.tagged.core.Tagged;
import org.apostasy.tagged.core.util.TagUtil;
import org.apostasy.tagged.core.util.Tags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Collection;

@Mixin(MsgCommand.class)
public class MsgCommandMixin {
    @ModifyVariable(method = "sendMessage", at = @At("HEAD"), argsOnly = true)
    private static Collection<ServerPlayer> tagged$inLoreMessage(Collection<ServerPlayer> collection, @Local(argsOnly = true) CommandSourceStack commandSourceStack) {
        for (ServerPlayer serverPlayer : collection) {
            if (TagUtil.getAttachedTag(serverPlayer, Tags.IN_LORE)) {
                if (commandSourceStack.isPlayer()) {
                    ServerPlayer self = commandSourceStack.getPlayer();
                    if (self != null) {
                        if (!TagUtil.getAttachedTag(self, Tags.IN_LORE)) {
                            commandSourceStack.sendSystemMessage(Component.literal(serverPlayer.getDisplayName().getString()).withStyle(style -> style.withFont(new FontDescription.Resource(Tagged.TAGS_FONT))).append(Component.literal(" is currently in Lore Mode").withStyle(style -> style.withColor(ChatFormatting.RED).withFont(FontDescription.DEFAULT))));
                            collection.remove(serverPlayer);
                        }
                    }
                } else {
                    commandSourceStack.sendSystemMessage(Component.literal(serverPlayer.getDisplayName().getString()).withStyle(style -> style.withFont(new FontDescription.Resource(Tagged.TAGS_FONT))).append(Component.literal(" is currently in Lore Mode").withStyle(style -> style.withColor(ChatFormatting.RED).withFont(FontDescription.DEFAULT))));
                    collection.remove(serverPlayer);
                }
            }
        }
        return collection;
    }
}