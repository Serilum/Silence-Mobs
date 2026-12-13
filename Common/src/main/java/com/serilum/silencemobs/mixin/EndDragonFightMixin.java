package com.serilum.silencemobs.mixin;

import com.serilum.silencemobs.util.Util;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.UUID;

@Mixin(value = EndDragonFight.class, priority = 1001)
public class EndDragonFightMixin {
	@Shadow @Final private ServerLevel level;

	@ModifyArg(method = "tick()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerBossEvent;setVisible(Z)V"))
	public boolean tick_hideSilencedDragonBossBar(boolean visible) {
		UUID dragonUUID = ((EndDragonFight)(Object)this).getDragonUUID();
		if (dragonUUID == null) {
			return visible;
		}

		if (Util.shouldHideBossBar(level.getEntity(dragonUUID))) {
			return false;
		}

		return visible;
	}
}
