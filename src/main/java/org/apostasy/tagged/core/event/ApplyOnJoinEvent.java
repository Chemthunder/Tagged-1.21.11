package org.apostasy.tagged.core.event;

import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerPlayer;
import org.apostasy.tagged.core.index.TaggedAttachmentTypes;
import org.apostasy.tagged.core.util.Combat;
import org.apostasy.tagged.core.util.Tags;

/**
 * @author Chemthunder
 */
public class ApplyOnJoinEvent implements ServerPlayerEvents.Join {
    public void onJoin(ServerPlayer player) {
        player.setAttached(TaggedAttachmentTypes.TAG, Tags.DEFAULT);
        player.setAttached(TaggedAttachmentTypes.COMBAT, new Combat("", 0));
        for (ServerPlayer player2 : player.level().players()) {
            player2.connection.send(new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME, player));
        }
    }
}
