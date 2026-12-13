package com.serilum.silencemobs.mixin;

import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonSittingPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonSittingAttackingPhase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = DragonSittingAttackingPhase.class, priority = 1001)
public abstract class DragonSittingAttackingPhaseMixin extends AbstractDragonSittingPhase {
	public DragonSittingAttackingPhaseMixin(EnderDragon dragon) {
		super(dragon);
	}

	@Inject(method = "doClientTick()V", at = @At(value = "HEAD"), cancellable = true)
	public void doClientTick(CallbackInfo ci) {
		if (this.dragon.isSilent()) {
			ci.cancel();
		}
	}
}
