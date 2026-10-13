package logisticspipes.modules;

public class ModuleCrafterMK2 extends ModuleCrafter {

	@Override
	protected int neededEnergy() {
		return Math.max(15, super.neededEnergy());
	}

	@Override
	protected int itemsToExtract() {
		return Math.max(64, super.itemsToExtract());
	}
}
