package org.apostasy.tagged.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.server.level.ServerPlayer;
import org.apostasy.tagged.core.Tagged;
import org.apostasy.tagged.core.index.TaggedAttachmentTypes;
import org.apostasy.tagged.core.util.Tag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.awt.*;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {
    @Inject(at = @At("HEAD"), method = "getTabListDisplayName", cancellable = true)
    private void changeTabName(CallbackInfoReturnable<Component> cir) {
        ServerPlayer player = (ServerPlayer) (Object) this;

        if (player.hasAttached(TaggedAttachmentTypes.TAG)) {
            Tag tag = player.getAttached(TaggedAttachmentTypes.TAG);

            if (tag != null) {
                cir.setReturnValue(Component.literal(tag.character()).withStyle(style -> style.withFont(new FontDescription.Resource(Tagged.TAGS_FONT))).append(Component.literal(player.getGameProfile().name()).withStyle(style -> style.withFont(FontDescription.DEFAULT))));
            }
        }
    }
}
