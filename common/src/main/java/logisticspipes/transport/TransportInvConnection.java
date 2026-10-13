package logisticspipes.transport;

import java.util.Objects;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.Direction;

import logisticspipes.LogisticsPipes;
import logisticspipes.pipes.PipeItemsInvSysConnector;
import logisticspipes.platform.ItemTransferPlatform;
import logisticspipes.routing.ItemRoutingInformation;
import logisticspipes.utils.OrientationsUtil;
import logisticspipes.utils.item.ItemIdentifierStack;

public class TransportInvConnection extends PipeTransportLogistics {

	public TransportInvConnection() {
		super(true);
	}

	@Override
	protected boolean isItemUnwanted(ItemIdentifierStack stack) {
		return false;
	}

	@Override
	protected void inventorySystemConnectorHook(ItemRoutingInformation info, BlockEntity tile) {
		if (tile == null) {
			return;
		}

		final Direction orientationOfTilewithTile = OrientationsUtil.getOrientationOfTilewithTile(getPipe().container, tile);
		Objects.requireNonNull(orientationOfTilewithTile, "Could not get direction from pipe and tile entity");

		if (tile.getLevel() != null && ItemTransferPlatform.INSTANCE.hasItemHandler(tile.getLevel(), tile.getBlockPos(), orientationOfTilewithTile.getOpposite())) {
			((PipeItemsInvSysConnector) container.pipe).handleItemEnterInv(info, tile);
		}
	}
}
