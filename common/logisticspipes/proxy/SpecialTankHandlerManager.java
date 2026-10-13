package logisticspipes.proxy;

import static logisticspipes.LPConstants.appliedenergisticsModID;

import logisticspipes.proxy.specialtankhandler.AETankHandler;
import logisticspipes.utils.ModStatusHelper;

public class SpecialTankHandlerManager {

	public static void load() {
		// BuildCraft tank handler removed: no 1.21.1 port exists.
		if (ModStatusHelper.isModLoaded(appliedenergisticsModID)) {
			SimpleServiceLocator.specialTankHandler.registerHandler(new AETankHandler());
		}
	}
}
