package com.serilum.silencemobs.mixin;

import com.serilum.silencemobs.config.ConfigHandler;
import com.serilum.silencemobs.util.Util;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = WitherBoss.class, priority = 1001)
public class WitherBossMixin {
	@Shadow @Final private ServerBossEvent bossEvent;

	@Inject(method = "customServerAiStep(Lnet/minecraft/server/level/ServerLevel;)V", at = @At(value = "HEAD"))
	public void customServerAiStep_hideSilencedBossBar(ServerLevel level, CallbackInfo ci) {
		if (!ConfigHandler.hideBossBarOfSilencedBosses) {
			return;
		}

		bossEvent.setVisible(!Util.shouldHideBossBar((WitherBoss)(Object)this));
	}

	@Inject(method = "customServerAiStep(Lnet/minecraft/server/level/ServerLevel;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;levelEvent(Lnet/minecraft/world/entity/Entity;ILnet/minecraft/core/BlockPos;I)V"), cancellable = true)
	public void customServerAiStep_silenceBlockBreaking(ServerLevel level, CallbackInfo ci) {
		WitherBoss witherBoss = (WitherBoss)(Object)this;
		if (!witherBoss.isSilent()) {
			return;
		}

		if (witherBoss.tickCount % 20 == 0) {
			witherBoss.heal(1.0F);
		}
		bossEvent.setProgress(witherBoss.getHealth() / witherBoss.getMaxHealth());
		ci.cancel();
	}

	@ModifyArg(method = "performRangedAttack(IDDDZ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
	public Entity performRangedAttack_silenceSkull(Entity skull) {
		if (((WitherBoss)(Object)this).isSilent()) {
			skull.setSilent(true);
		}

		return skull;
	}
}
