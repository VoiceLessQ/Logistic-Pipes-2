package logisticspipes.platform.fabric;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import logisticspipes.LPConstants;
import logisticspipes.platform.Registrar;
import logisticspipes.platform.RegistryEntry;
import logisticspipes.platform.RegistryPlatform;
import logisticspipes.platform.fabric.recipe.FabricRecipeRegistries;

public class FabricRegistryPlatform implements RegistryPlatform {

	private static final List<FabricRegistrar<?>> REGISTRARS = new ArrayList<>();

	@Override
	public <R> Registrar<R> create(ResourceKey<? extends Registry<R>> registry) {
		FabricRegistrar<R> registrar = new FabricRegistrar<>(registry);
		REGISTRARS.add(registrar);
		return registrar;
	}

	public static void registerAll() {
		Set<ResourceLocation> order = new LinkedHashSet<>();
		order.add(Registries.ATTRIBUTE.location());
		order.add(Registries.DATA_COMPONENT_TYPE.location());
		order.add(Registries.ARMOR_MATERIAL.location());
		for (Registry<?> registry : BuiltInRegistries.REGISTRY) {
			order.add(registry.key().location());
		}
		for (FabricRegistrar<?> registrar : REGISTRARS) {
			if (!order.contains(registrar.key.location())) {
				throw new IllegalStateException("Not a built-in registry: " + registrar.key.location());
			}
		}
		for (ResourceLocation registryId : order) {
			for (FabricRegistrar<?> registrar : REGISTRARS) {
				if (registrar.key.location().equals(registryId)) {
					registrar.registerEntries();
				}
			}
		}
		FabricRecipeRegistries.register();
	}

	private static final class FabricRegistrar<R> implements Registrar<R> {

		private final ResourceKey<? extends Registry<R>> key;
		private final List<Entry<R, ? extends R>> entries = new ArrayList<>();
		private boolean registered;

		private FabricRegistrar(ResourceKey<? extends Registry<R>> key) {
			this.key = key;
		}

		@Override
		public <T extends R> RegistryEntry<R, T> register(String name, Supplier<? extends T> factory) {
			if (registered) {
				throw new IllegalStateException("Registry " + key.location() + " is already registered, cannot add " + name);
			}
			Entry<R, T> entry = new Entry<>(ResourceLocation.fromNamespaceAndPath(LPConstants.LP_MOD_ID, name), factory);
			entries.add(entry);
			return entry;
		}

		@Override
		public Collection<RegistryEntry<R, ? extends R>> getEntries() {
			return new ArrayList<>(entries);
		}

		@SuppressWarnings("unchecked")
		private void registerEntries() {
			Registry<R> registry = (Registry<R>) Objects.requireNonNull(BuiltInRegistries.REGISTRY.get(key.location()));
			entries.forEach(entry -> entry.bind(registry));
			registered = true;
		}
	}

	private static final class Entry<R, T extends R> implements RegistryEntry<R, T> {

		private final ResourceLocation id;
		private final Supplier<? extends T> factory;
		private volatile T value;
		private volatile Holder<R> holder;

		private Entry(ResourceLocation id, Supplier<? extends T> factory) {
			this.id = id;
			this.factory = factory;
		}

		private void bind(Registry<R> registry) {
			T created = factory.get();
			holder = Registry.registerForHolder(registry, id, created);
			value = created;
		}

		@Override
		public T get() {
			T current = value;
			if (current == null) {
				throw new IllegalStateException("Registry entry not present: " + id);
			}
			return current;
		}

		@Override
		public ResourceLocation getId() {
			return id;
		}

		@Override
		public Holder<R> holder() {
			Holder<R> current = holder;
			if (current == null) {
				throw new IllegalStateException("Registry entry not present: " + id);
			}
			return current;
		}
	}
}
