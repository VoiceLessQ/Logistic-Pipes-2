package logisticspipes.ticks;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;

import logisticspipes.platform.ModPlatform;
import logisticspipes.platform.ModPlatform.UpdateCheck;
import logisticspipes.platform.ModPlatform.UpdateCheck.Status;

// reads the loader's update check (NeoForge: updateJSONURL in neoforge.mods.toml)
public final class VersionChecker {

	@Nullable
	private static UpdateCheck result() {
		return ModPlatform.INSTANCE.updateCheck();
	}

	public String getVersionCheckerStatus() {
		UpdateCheck result = result();
		if (result == null) {
			return "Version checking is not available for this Logistics Pipes build.";
		}
		return switch (result.status()) {
			case PENDING -> "The version check is not done yet, or it is turned off in config/fml.toml.";
			case FAILED -> "The version check failed. See the log file for more information.";
			case OUTDATED -> "New Logistics Pipes version found: " + result.target();
			default -> "You have the newest Logistics Pipes version.";
		};
	}

	public boolean isNewVersionAvailable() {
		UpdateCheck result = result();
		return result != null && result.status() == Status.OUTDATED;
	}

	public String getNewestVersion() {
		UpdateCheck result = result();
		return result == null || result.target() == null ? "" : result.target();
	}

	public List<String> getChangelog() {
		List<String> lines = new ArrayList<>();
		UpdateCheck result = result();
		if (result == null) {
			return lines;
		}
		result.changes().forEach((version, text) -> {
			lines.add(version + ":");
			for (String line : text.split("\n")) {
				lines.add("  " + line);
			}
		});
		return lines;
	}
}
