package com.serilum.silencemobs.mixin;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = ServerLevel.class, priority = 1001)
public class ServerLevelMixin {
	@ModifyVariable(method = "explode(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/level/ExplosionDamageCalculator;DDDFZLnet/minecraft/world/level/Level$ExplosionInteraction;Lnet/minecraft/core/particles/ParticleOptions;Lnet/minecraft/core/particles/ParticleOptions;Lnet/minecraft/util/random/WeightedList;Lnet/minecraft/core/Holder;)V", at = @At(value = "HEAD"), argsOnly = true)
	public Holder<SoundEvent> explode_silenceSilentSource(Holder<SoundEvent> explosionSound, Entity source) {
		if (source == null || !source.isSilent()) {
			return explosionSound;
		}

		return Holder.direct(SoundEvents.EMPTY);
	}
}
