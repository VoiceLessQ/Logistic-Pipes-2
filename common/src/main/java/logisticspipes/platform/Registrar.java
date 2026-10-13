package logisticspipes.platform;

import java.util.Collection;
import java.util.function.Supplier;

public interface Registrar<R> {

	<T extends R> RegistryEntry<R, T> register(String name, Supplier<? extends T> factory);

	Collection<RegistryEntry<R, ? extends R>> getEntries();
}
