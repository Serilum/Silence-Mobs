package com.serilum.silencemobs.util;

import com.natamus.collective.functions.EntityFunctions;
import com.natamus.collective.functions.StringFunctions;
import com.serilum.silencemobs.config.ConfigHandler;
import com.serilum.silencemobs.data.Variables;
import net.minecraft.world.entity.Entity;

public class Util {
	public static boolean wasToggledThisTick(Entity entity) {
		if (!entity.getUUID().equals(Variables.lastToggledEntityUUID)) {
			return false;
		}

		return entity.level().getGameTime() == Variables.lastToggleGameTime;
	}

	public static void rememberToggle(Entity entity) {
		Variables.lastToggledEntityUUID = entity.getUUID();
		Variables.lastToggleGameTime = entity.level().getGameTime();
	}

	public static String getReadableEntityName(Entity entity) {
		String entityTypeId = EntityFunctions.getEntityTypeId(entity.level(), entity.getType());
		String entityTypePath = entityTypeId.substring(entityTypeId.indexOf(":") + 1);
		String readableName = StringFunctions.capitalizeEveryWord(entityTypePath.replace("_", " "));

		return readableName.replace("Entity", "").strip();
	}

	public static boolean shouldHideBossBar(Entity boss) {
		if (!ConfigHandler.hideBossBarOfSilencedBosses) {
			return false;
		}

		if (boss == null) {
			return false;
		}

		return boss.isSilent();
	}
}
