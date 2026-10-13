package logisticspipes.platform.fabric.mixin;

import java.util.LinkedHashSet;
import java.util.Set;

import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.server.packs.repository.ServerPacksSource;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import logisticspipes.platform.fabric.event.FabricCommonEvents;

@Mixin(PackRepository.class)
public abstract class PackRepositoryMixin {

	@Inject(method = "<init>", at = @At("RETURN"))
	private void logisticspipes$addPackFinders(RepositorySource[] repositorySources, CallbackInfo ci) {
		PackRepository self = (PackRepository) (Object) this;
		if (self.sources.stream().noneMatch(ServerPacksSource.class::isInstance)) return;
		Set<RepositorySource> sources = new LinkedHashSet<>(self.sources);
		FabricCommonEvents.addServerDataPackFinders(sources::add);
		self.sources = sources;
	}
}
