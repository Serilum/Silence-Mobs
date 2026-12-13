package com.serilum.silencemobs.cmds;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.natamus.collective.functions.MessageFunctions;
import com.serilum.silencemobs.config.ConfigHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

public class CommandSt {
	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("st")
			.requires((iCommandSender) -> iCommandSender.getEntity() instanceof Player && (!ConfigHandler.onlyAllowCommandWhenCheatsEnabled || iCommandSender.permissions().hasPermission(Permissions.COMMANDS_ADMIN)))
			.executes((command) -> {
				processSilencestick(command);
				return 1;
			})
		);
		dispatcher.register(Commands.literal("silencestick")
			.requires((iCommandSender) -> iCommandSender.getEntity() instanceof Player && (!ConfigHandler.onlyAllowCommandWhenCheatsEnabled || iCommandSender.permissions().hasPermission(Permissions.COMMANDS_ADMIN)))
			.executes((command) -> {
				processSilencestick(command);
				return 1;
			})
		);
	}
	
	public static void processSilencestick(CommandContext<CommandSourceStack> command) {
		CommandSourceStack source = command.getSource();
		Player player = source.getPlayer();
		
		if (ConfigHandler.mustHoldStick && !player.isCreative()) {
			ItemStack held = player.getItemInHand(InteractionHand.MAIN_HAND);
			if (!held.getItem().equals(Items.STICK)) {
				MessageFunctions.sendTranslatableMessage(player, "collective.silencemobs.message.mustholdstick", ChatFormatting.DARK_RED);
				return;
			}
			player.getMainHandItem().shrink(1);
		}
		
		ItemStack silencestick = new ItemStack(Items.STICK, 1);
		silencestick.set(DataComponents.CUSTOM_NAME, MessageFunctions.getTranslatableComponent("collective.silencemobs.gui.silencestick").withStyle(ChatFormatting.GOLD));

		CompoundTag tag = new CompoundTag();
		tag.putBoolean("silencestick", true);
		silencestick.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));

		player.addItem(silencestick);
		MessageFunctions.sendTranslatableMessage(player, "collective.silencemobs.message.givensilencestick", ChatFormatting.DARK_GREEN);
	}
}