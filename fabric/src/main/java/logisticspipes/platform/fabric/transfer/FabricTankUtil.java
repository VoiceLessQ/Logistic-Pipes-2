package logisticspipes.platform.fabric.transfer;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.ResourceAmount;

import logisticspipes.interfaces.ITankUtil;
import logisticspipes.utils.FluidIdentifier;
import logisticspipes.utils.FluidIdentifierStack;

public class FabricTankUtil implements ITankUtil {

	private final Storage<FluidVariant> storage;

	public FabricTankUtil(Storage<FluidVariant> storage) {
		this.storage = storage;
	}

	@Override
	public boolean containsTanks() {
		return storage.iterator().hasNext();
	}

	@Override
	public int fill(FluidIdentifierStack stack, boolean doFill) {
		if (stack == null || stack.isEmpty()) {
			return 0;
		}
		FluidVariant variant = FabricFluids.toVariant(stack.getFluid());
		return FabricFluids.move(stack.getAmount(), doFill, (droplets, tx) -> storage.insert(variant, droplets, tx));
	}

	@Override
	public FluidIdentifierStack drain(FluidIdentifierStack stack, boolean doDrain) {
		if (stack == null || stack.isEmpty()) {
			return null;
		}
		FluidVariant variant = FabricFluids.toVariant(stack.getFluid());
		int drained = FabricFluids.move(stack.getAmount(), doDrain, (droplets, tx) -> storage.extract(variant, droplets, tx));
		return drained <= 0 ? null : new FluidIdentifierStack(stack.getFluid(), drained);
	}

	@Override
	public FluidIdentifierStack drain(int amount, boolean doDrain) {
		ResourceAmount<FluidVariant> content = StorageUtil.findExtractableContent(storage, null);
		if (content == null) {
			return null;
		}
		FluidVariant variant = content.resource();
		FluidIdentifier fluid = FabricFluids.identify(variant);
		if (fluid == null) {
			return null;
		}
		int drained = FabricFluids.move(amount, doDrain, (droplets, tx) -> storage.extract(variant, droplets, tx));
		return drained <= 0 ? null : new FluidIdentifierStack(fluid, drained);
	}

	@Override
	public Stream<FluidIdentifierStack> tanks() {
		List<FluidIdentifierStack> tanks = new ArrayList<>();
		for (StorageView<FluidVariant> view : storage.nonEmptyViews()) {
			FluidIdentifierStack stack = FabricFluids.fromVariant(view.getResource(), view.getAmount());
			if (stack != null) {
				tanks.add(stack);
			}
		}
		return tanks.stream();
	}

	@Override
	public boolean canDrain(FluidIdentifier fluid) {
		return StorageUtil.simulateExtract(storage, FabricFluids.toVariant(fluid), FabricFluids.DROPLETS_PER_MB, null) > 0;
	}

	@Override
	public int getFreeSpaceInsideTank(FluidIdentifier type) {
		long free = 0;
		for (StorageView<FluidVariant> view : storage) {
			if (view.isResourceBlank() || FabricFluids.identify(view.getResource()) == type) {
				free += (view.getCapacity() - view.getAmount()) / FabricFluids.DROPLETS_PER_MB;
			}
		}
		return FabricTransactions.clamp(free);
	}
}
