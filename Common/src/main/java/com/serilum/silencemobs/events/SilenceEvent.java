package com.serilum.silencemobs.events;

import com.serilum.collective.functions.MessageFunctions;
import com.serilum.silencemobs.config.ConfigHandler;
import com.serilum.silencemobs.util.Reference;
import com.serilum.silencemobs.util.Util;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

public class SilenceEvent {
	public static boolean onEntityDamage(Level level, Entity entity, DamageSource damageSource, float damageAmount) {
		if (level.isClientSide()) {
			return true;
		}
		
		Entity source = damageSource.getEntity();
		if (!(source instanceof Player)) {
			return true;
		}
		
		if (entity instanceof Player) {
			return true;
		}
		
		Player player = (Player)source;
		ItemStack mainHand = player.getItemInHand(InteractionHand.MAIN_HAND);
		if (!mainHand.getItem().equals(Items.STICK)) {
			return true;
		}

		CompoundTag marker = new CompoundTag();
		marker.putBoolean("silencestick", true);

		CustomData customData = mainHand.get(DataComponents.CUSTOM_DATA);
		if (customData == null || !customData.matchedBy(marker)) {
			return true;
		}

		if (Util.wasToggledThisTick(entity)) {
			return false;
		}
		Util.rememberToggle(entity);

		String defaultName = Util.getReadableEntityName(entity);
		String entityName = "entity";
		String messageName = "entity";

		if (entity.hasCustomName()) {
			entityName = entity.getCustomName().getString();
			messageName = entityName;
		}
		else if (!defaultName.equals("")) {
			entityName = defaultName;
			messageName = defaultName.toLowerCase();
		}

		if (entity.isSilent()) {
			entity.setSilent(false);
			if (entity.entityTags().contains(Reference.MOD_ID + ".silenced")) {
				String originalName = null;
				for (String tag : entity.entityTags()) {
					if (tag.startsWith(Reference.MOD_ID + ".name.")) {
						originalName = tag.substring((Reference.MOD_ID + ".name.").length());
						break;
					}
				}
				entity.entityTags().removeIf(tag -> tag.equals(Reference.MOD_ID + ".silenced") || tag.startsWith(Reference.MOD_ID + ".name."));
				entity.setCustomName(originalName == null ? null : Component.literal(originalName));
			}
			if (!ConfigHandler.renameSilencedMobs) {
				MessageFunctions.sendTranslatableMessage(player, "collective.silencemobs.message.unsilenced", ChatFormatting.DARK_GREEN, messageName);
			}
		}
		else {
			entity.setSilent(true);
			if (ConfigHandler.renameSilencedMobs) {
				if (entity.hasCustomName()) {
					entity.addTag(Reference.MOD_ID + ".name." + entity.getCustomName().getString());
				}
				entity.addTag(Reference.MOD_ID + ".silenced");
				entity.setCustomName(MessageFunctions.getTranslatableComponent("collective.silencemobs.gui.silenced", entityName));
			}
			else {
				MessageFunctions.sendTranslatableMessage(player, "collective.silencemobs.message.silenced", ChatFormatting.DARK_GREEN, messageName);
			}
		}
		
		return false;
	}
}
