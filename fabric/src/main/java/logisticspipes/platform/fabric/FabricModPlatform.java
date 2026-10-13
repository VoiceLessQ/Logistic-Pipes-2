package logisticspipes.platform.fabric;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import javax.annotation.Nullable;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

import org.objectweb.asm.ClassReader;

import logisticspipes.LPConstants;
import logisticspipes.platform.ModPlatform;

public class FabricModPlatform implements ModPlatform {

	@Override
	public boolean isModLoaded(String modId) {
		return FabricLoader.getInstance().isModLoaded(modId);
	}

	@Override
	public Optional<String> modVersion(String modId) {
		return FabricLoader.getInstance().getModContainer(modId).map(mod -> mod.getMetadata().getVersion().getFriendlyString());
	}

	@Override
	public Optional<String> modName(String modId) {
		return FabricLoader.getInstance().getModContainer(modId).map(mod -> mod.getMetadata().getName());
	}

	@Override
	public Map<String, String> ownClassParents() {
		Optional<ModContainer> container = FabricLoader.getInstance().getModContainer(LPConstants.LP_MOD_ID);
		if (container.isEmpty()) {
			return Collections.emptyMap();
		}
		Map<String, String> parents = new HashMap<>();
		for (Path root : container.get().getRootPaths()) {
			try (Stream<Path> files = Files.walk(root)) {
				Iterator<Path> it = files.iterator();
				while (it.hasNext()) {
					Path file = it.next();
					if (Files.isRegularFile(file) && file.getFileName().toString().endsWith(".class")) {
						ClassReader reader = new ClassReader(Files.readAllBytes(file));
						String superName = reader.getSuperName();
						if (superName != null) {
							parents.put(reader.getClassName().replace('/', '.'), superName.replace('/', '.'));
						}
					}
				}
			} catch (IOException e) {
				throw new UncheckedIOException("Failed to scan " + root, e);
			}
		}
		return parents;
	}

	@Nullable
	@Override
	public UpdateCheck updateCheck() {
		return null;
	}
}
