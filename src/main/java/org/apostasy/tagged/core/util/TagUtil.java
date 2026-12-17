package org.apostasy.tagged.core.util;

import net.medecoole.backslot.registry.BackslotItemComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.apostasy.tagged.core.Tagged;
import org.apostasy.tagged.core.index.TaggedAttachmentTypes;

public abstract class TagUtil {
    public static boolean getAttachedTag(Player player, Tag tag) {
        if (player.hasAttached(TaggedAttachmentTypes.TAG)) {
            if (player.getAttached(TaggedAttachmentTypes.TAG).equals(tag)) {
                return true;
            }
        }
        return false;
    }

    public static int cooldown = 1200;
    public static int blockDistance = 100;

    public static void combatTimerTick(Player player) {
        Combat currentCombat = player.hasAttached(TaggedAttachmentTypes.COMBAT) ? player.getAttached(TaggedAttachmentTypes.COMBAT) : null;
        if (currentCombat == null) return;

        boolean isPlayer = false;
        for (Player player2 : player.level().getEntitiesOfClass(Player.class, player.getBoundingBox().inflate(blockDistance, blockDistance, blockDistance))) {
            if (player2 == player) continue;
            if (currentCombat.playerUUID().equals(player2.getStringUUID())) {
                isPlayer = true;
                break;
            }
        }
        // bruh what the fuck is this
        if (isPlayer) {
            // reset timer
            if (currentCombat.timer() != TagUtil.cooldown) {
                Combat newCombat = new Combat(currentCombat.playerUUID(), TagUtil.cooldown);
                player.setAttached(TaggedAttachmentTypes.COMBAT, newCombat);
            }
        } else {
            // decrease timer
            if (currentCombat.timer() > 0) {
                Combat newCombat = new Combat(currentCombat.playerUUID(), currentCombat.timer() - 1);
                player.setAttached(TaggedAttachmentTypes.COMBAT, newCombat);
            }
        }
    }

    // scuffed but better than adding the mod as ANOTHER dependency
    public static boolean hasDivineArm(Player player) {
        for (ItemStack stack : player.getInventory()) {
            if (stack.getItem().toString().contains("divine_arms")) {
                return true;
            }
        }

        if (BackslotItemComponent.get(player).getStack().getItem().toString().contains("divine_arms")) {
            return true;
        }
        return false;
    }
}
