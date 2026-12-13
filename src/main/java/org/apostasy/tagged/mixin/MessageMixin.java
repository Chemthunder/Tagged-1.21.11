package org.apostasy.tagged.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.OutgoingChatMessage;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.apostasy.tagged.core.index.TaggedAttachmentTypes;
import org.apostasy.tagged.core.util.Tags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerList.class)
public class MessageMixin {
    // holy shit this is genuinely the worst code i've wrote in my life
    // gl trying to read this
    @WrapOperation(method = "broadcastChatMessage(Lnet/minecraft/network/chat/PlayerChatMessage;Ljava/util/function/Predicate;Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/chat/ChatType$Bound;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;sendChatMessage(Lnet/minecraft/network/chat/OutgoingChatMessage;ZLnet/minecraft/network/chat/ChatType$Bound;)V"))
    private void tagged$inLoreMessage(ServerPlayer instance, OutgoingChatMessage outgoingChatMessage, boolean bl, ChatType.Bound bound, Operation<Void> original) {
        PlayerList self = (PlayerList) (Object) this;
        if (outgoingChatMessage instanceof OutgoingChatMessage.Player(PlayerChatMessage message)) {
            if (instance.hasAttached(TaggedAttachmentTypes.TAG)) {
                if (instance.getAttached(TaggedAttachmentTypes.TAG).equals(Tags.IN_LORE)) {
                    ServerPlayer sender = self.getPlayer(message.link().sender());
                    if (sender != null) {
                        if (sender.hasAttached(TaggedAttachmentTypes.TAG)) {
                            if (!sender.getAttached(TaggedAttachmentTypes.TAG).equals(Tags.IN_LORE)) {
                                return;
                            }
                        }
                    }
                }
            }
        }
        original.call(instance, outgoingChatMessage, bl, bound);
    }
}