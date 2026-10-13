package logisticspipes.utils;

import logisticspipes.platform.ModPlatform;

public class ModStatusHelper {

	public static boolean isModLoaded(String modId) {
		if (modId.contains("@")) {
			String version = modId.substring(modId.indexOf('@') + 1);
			modId = modId.substring(0, modId.indexOf('@'));
			return ModPlatform.INSTANCE.modVersion(modId).map(v -> v.startsWith(version)).orElse(false);
		} else {
			return ModPlatform.INSTANCE.isModLoaded(modId);
		}
	}

	public static boolean areModsLoaded(String modIds) {
		if (modIds.contains("+")) {
			for (String modId : modIds.split("\\+")) {
				if (!isModLoaded(modId)) {
					return false;
				}
			}
			return true;
		} else {
			return isModLoaded(modIds);
		}
	}
}
