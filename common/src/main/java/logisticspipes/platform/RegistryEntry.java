package logisticspipes.platform;

import java.util.function.Supplier;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;

public interface RegistryEntry<R, T extends R> extends Supplier<T> {

	ResourceLocation getId();

	Holder<R> holder();
}
