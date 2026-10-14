package logisticspipes.platform.forge;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;

import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.VersionChecker;
import net.minecraftforge.forgespi.language.IModFileInfo;
import net.minecraftforge.forgespi.language.ModFileScanData;

import logisticspipes.LPConstants;
import logisticspipes.platform.ModPlatform;

public class ForgeModPlatform implements ModPlatform {

	@Override
	public boolean isModLoaded(String modId) {
		return ModList.get().isLoaded(modId);
	}

	@Override
	public Optional<String> modVersion(String modId) {
		return ModList.get().getModContainerById(modId).map(mod -> mod.getModInfo().getVersion().toString());
	}

	@Override
	public Optional<String> modName(String modId) {
		return ModList.get().getModContainerById(modId).map(mod -> mod.getModInfo().getDisplayName());
	}

	@Override
	public Map<String, String> ownClassParents() {
		IModFileInfo modFile = ModList.get().getModFileById(LPConstants.LP_MOD_ID);
		if (modFile == null) {
			return Collections.emptyMap();
		}
		Map<String, String> parents = new HashMap<>();
		for (ModFileScanData.ClassData cd : modFile.getFile().getScanResult().getClasses()) {
			if (cd.parent() != null) {
				parents.put(cd.clazz().getClassName(), cd.parent().getClassName());
			}
		}
		return parents;
	}

	@Nullable
	@Override
	public UpdateCheck updateCheck() {
		return ModList.get().getModContainerById(LPConstants.LP_MOD_ID)
				.map(container -> toUpdateCheck(VersionChecker.getResult(container.getModInfo())))
				.orElse(null);
	}

	private static UpdateCheck toUpdateCheck(VersionChecker.CheckResult result) {
		UpdateCheck.Status status = switch (result.status()) {
			case PENDING -> UpdateCheck.Status.PENDING;
			case FAILED -> UpdateCheck.Status.FAILED;
			case OUTDATED, BETA_OUTDATED -> UpdateCheck.Status.OUTDATED;
			default -> UpdateCheck.Status.UP_TO_DATE;
		};
		Map<String, String> changes = new LinkedHashMap<>();
		if (result.changes() != null) {
			result.changes().forEach((version, text) -> changes.put(version.toString(), text));
		}
		return new UpdateCheck(status, result.target() == null ? null : result.target().toString(), changes);
	}
}
