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

	public static boolean isModVersionEqualsOrHigher(String modId, String version) {
		// Numeric-aware maven version compare (lexicographic broke on e.g. 1.10 vs 1.9)
		return ModPlatform.INSTANCE.modVersion(modId)
				.map(v -> new org.apache.maven.artifact.versioning.DefaultArtifactVersion(v).compareTo(new org.apache.maven.artifact.versioning.DefaultArtifactVersion(version)) >= 0)
				.orElse(false);
	}
}
