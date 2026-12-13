package com.serilum.silencemobs.mixin;

import com.serilum.silencemobs.config.ConfigHandler;
import com.serilum.silencemobs.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = WitherBoss.class, priority = 1001)
public class WitherBossMixin {
	@Shadow @Final private ServerBossEvent bossEvent;

	@Inject(method = "customServerAiStep()V", at = @At(value = "HEAD"))
	public void customServerAiStep_hideSilencedBossBar(CallbackInfo ci) {
		if (!ConfigHandler.hideBossBarOfSilencedBosses) {
			return;
		}

		bossEvent.setVisible(!Util.shouldHideBossBar((WitherBoss)(Object)this));
	}

	@Redirect(method = "customServerAiStep()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;levelEvent(Lnet/minecraft/world/entity/player/Player;ILnet/minecraft/core/BlockPos;I)V"))
	public void customServerAiStep_silenceBlockBreaking(Level level, Player player, int type, BlockPos pos, int data) {
		WitherBoss witherBoss = (WitherBoss)(Object)this;
		if (witherBoss.isSilent()) {
			return;
		}

		level.levelEvent(player, type, pos, data);
	}

	@ModifyArg(method = "performRangedAttack(IDDDZ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
	public Entity performRangedAttack_silenceSkull(Entity skull) {
		if (((WitherBoss)(Object)this).isSilent()) {
			skull.setSilent(true);
		}

		return skull;
	}
}
