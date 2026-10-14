package logisticspipes.platform.forge;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import logisticspipes.LPConstants;
import logisticspipes.platform.Registrar;
import logisticspipes.platform.RegistryEntry;
import logisticspipes.platform.RegistryPlatform;

public class ForgeRegistryPlatform implements RegistryPlatform {

	private static final List<DeferredRegister<?>> REGISTERS = new ArrayList<>();

	@Override
	public <R> Registrar<R> create(ResourceKey<? extends Registry<R>> registry) {
		DeferredRegister<R> register = DeferredRegister.create(registry, LPConstants.LP_MOD_ID);
		REGISTERS.add(register);
		return new ForgeRegistrar<>(register);
	}

	public static void registerAll(IEventBus modEventBus) {
		REGISTERS.forEach(register -> register.register(modEventBus));
		ForgeRecipeRegistries.register(modEventBus);
	}

	private record ForgeRegistrar<R>(DeferredRegister<R> register) implements Registrar<R> {

		@Override
		public <T extends R> RegistryEntry<R, T> register(String name, Supplier<? extends T> factory) {
			return new Entry<>(register.register(name, factory));
		}

		@Override
		public Collection<RegistryEntry<R, ? extends R>> getEntries() {
			List<RegistryEntry<R, ? extends R>> entries = new ArrayList<>();
			register.getEntries().forEach(object -> entries.add(new Entry<>(object)));
			return entries;
		}
	}

	private record Entry<R, T extends R>(RegistryObject<T> object) implements RegistryEntry<R, T> {

		@Override
		public T get() {
			return object.get();
		}

		@Override
		public ResourceLocation getId() {
			return object.getId();
		}

		@Override
		@SuppressWarnings("unchecked")
		public Holder<R> holder() {
			return (Holder<R>) object.getHolder().orElseThrow();
		}
	}
}
