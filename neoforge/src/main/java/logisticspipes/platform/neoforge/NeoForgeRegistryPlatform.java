package logisticspipes.platform.neoforge;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import logisticspipes.LPConstants;
import logisticspipes.platform.Registrar;
import logisticspipes.platform.RegistryEntry;
import logisticspipes.platform.RegistryPlatform;

public class NeoForgeRegistryPlatform implements RegistryPlatform {

	private static final List<DeferredRegister<?>> REGISTERS = new ArrayList<>();

	@Override
	public <R> Registrar<R> create(ResourceKey<? extends Registry<R>> registry) {
		DeferredRegister<R> register = DeferredRegister.create(registry, LPConstants.LP_MOD_ID);
		REGISTERS.add(register);
		return new NeoForgeRegistrar<>(register);
	}

	/** Hooks every register created so far onto the mod bus; call after LPRegistries is loaded. */
	public static void registerAll(IEventBus modEventBus) {
		REGISTERS.forEach(register -> register.register(modEventBus));
		NeoForgeRecipeRegistries.register(modEventBus);
	}

	private record NeoForgeRegistrar<R>(DeferredRegister<R> register) implements Registrar<R> {

		@Override
		public <T extends R> RegistryEntry<R, T> register(String name, Supplier<? extends T> factory) {
			return new Entry<>(register.register(name, factory));
		}

		@Override
		public Collection<RegistryEntry<R, ? extends R>> getEntries() {
			List<RegistryEntry<R, ? extends R>> entries = new ArrayList<>();
			register.getEntries().forEach(holder -> entries.add(new Entry<>(holder)));
			return entries;
		}
	}

	private record Entry<R, T extends R>(DeferredHolder<R, T> holder) implements RegistryEntry<R, T> {

		@Override
		public T get() {
			return holder.get();
		}

		@Override
		public ResourceLocation getId() {
			return holder.getId();
		}
	}
}
