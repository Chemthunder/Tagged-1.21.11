package org.apostasy.tagged.core.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Player;
import org.apostasy.tagged.core.Tagged;
import org.apostasy.tagged.core.index.TaggedAttachmentTypes;
import org.apostasy.tagged.core.util.Tag;
import org.apostasy.tagged.core.util.TagUtil;
import org.apostasy.tagged.core.util.Tags;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

/**
 * @author Chemthunder
 */
@SuppressWarnings("unused")
public class TagCommand {
    public static void create(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registryAccess, Commands.CommandSelection environment) {
        dispatcher.register(literal("status")
                .then(literal("set")
                        .then(argument("tag", StringArgumentType.word())
                                .suggests(TagCommand::buildTagSuggestions)
                                .executes(TagCommand::executeTagApplication)
                        )
                )
                .then(literal("get")
                        .executes(TagCommand::executeTagQuery)
                )
        );
    }

    private static int executeTagApplication(CommandContext<CommandSourceStack> context) {
        ServerPlayer serverPlayer = context.getSource().getPlayer();
        String key = StringArgumentType.getString(context, "tag");

        if (serverPlayer != null) {
            Tag postTag = null;
            for (String tagKey : Tags.TAGS.keySet()) {
                if (tagKey.equals(key)) {
                    postTag = Tags.TAGS.get(tagKey);
                }
            }
            if (postTag != null) {
                if (postTag == Tags.NO_PVP) {
                    if (serverPlayer.hasAttached(TaggedAttachmentTypes.COMBAT)) {
                        int cooldown = serverPlayer.getAttached(TaggedAttachmentTypes.COMBAT).timer();
                        if (cooldown > 0) {
                            context.getSource().sendFailure(Component.literal("You are still on PvP cooldown for " + cooldown / 20 + " seconds"));
                            return 0;
                        }
                    }
                    if (TagUtil.hasDivineArm(serverPlayer)) {
                        context.getSource().sendFailure(Component.literal("Divine Arm users cannot go in No PvP mode"));
                        return 0;
                    }
                }
                serverPlayer.setAttached(TaggedAttachmentTypes.TAG, postTag);

                context.getSource().sendSuccess(
                        () -> Component.literal("Set tag to ").append(key),
                        false
                );

                context.getSource().getServer().getPlayerList().broadcastAll(new ClientboundPlayerInfoUpdatePacket(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME, serverPlayer));
            }
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int executeTagQuery(CommandContext<CommandSourceStack> context) {
        Player player = context.getSource().getPlayer();

        if (player != null) {
            String c = player.getAttachedOrCreate(TaggedAttachmentTypes.TAG).character();
            String status = "";
            for (Map.Entry<String, Tag> tagKey : Tags.TAGS.entrySet()) {
                if (tagKey.getValue().character().equals(c)) {
                    status = tagKey.getKey();
                }
            }
            context.getSource().sendSystemMessage(Component.literal(c).withStyle(style -> style.withFont(new FontDescription.Resource(Tagged.TAGS_FONT))).append(Component.literal(" " + status).withStyle(style -> style.withFont(FontDescription.DEFAULT))));
        }
        return Command.SINGLE_SUCCESS;
    }

    private static CompletableFuture<Suggestions> buildTagSuggestions(CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        for (String tagKey : Tags.TAGS.keySet()) {
            builder.suggest(tagKey.toLowerCase());
        }
        return builder.buildFuture();
    }
}
