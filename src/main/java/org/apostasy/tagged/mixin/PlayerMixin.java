package org.apostasy.tagged.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.apostasy.tagged.core.Tagged;
import org.apostasy.tagged.core.index.TaggedAttachmentTypes;
import org.apostasy.tagged.core.util.Combat;
import org.apostasy.tagged.core.util.Tag;
import org.apostasy.tagged.core.util.TagUtil;
import org.apostasy.tagged.core.util.Tags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Player.class, priority = 2500)
public abstract class PlayerMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void tagged$tick(CallbackInfo ci) {
        TagUtil.combatTimerTick((Player) (Object) this);
    }

    // on hit, apply tag of attacker.getUUID to player and set timer to 1200 ticks
    @Inject(method = "hurtServer", at = @At("TAIL"))
    private void setInCombat(ServerLevel serverLevel, DamageSource damageSource, float f, CallbackInfoReturnable<Boolean> cir) {
        Entity entity = damageSource.getEntity();
        Player player = (Player) (Object) this;
        if (entity instanceof Player attacker) {
            if (player.hasAttached(TaggedAttachmentTypes.COMBAT)) {
                if (player.getAttached(TaggedAttachmentTypes.COMBAT).timer() != TagUtil.cooldown) {
                    player.setAttached(TaggedAttachmentTypes.COMBAT, new Combat(attacker.getStringUUID(), TagUtil.cooldown));
                }
            }
        }
    }

    // no-pvp
    // method to make player invulnerable and not hit people
    @Inject(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;cannotAttack(Lnet/minecraft/world/entity/Entity;)Z"), cancellable = true)
    private void tagged$noAttack(Entity entity, CallbackInfo ci) {
        Player self = (Player) (Object) this;
        if (TagUtil.getAttachedTag(self, Tags.NO_PVP)) {
            if (entity instanceof Player) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "hurtServer", at = @At(value = "HEAD"), cancellable = true)
    private void tagged$noPlayerHurt(ServerLevel serverLevel, DamageSource damageSource, float f, CallbackInfoReturnable<Boolean> cir) {
        Player self = (Player) (Object) this;
        if (TagUtil.getAttachedTag(self, Tags.NO_PVP)) {
            Entity entity = damageSource.getEntity();
            if (entity instanceof Player) {
                cir.setReturnValue(false);
            }
        }
    }
}

