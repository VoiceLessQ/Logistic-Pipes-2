package logisticspipes.pipes.basic;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;

import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;

import logisticspipes.interfaces.ILPItemAcceptor;

public class ItemInsertionHandler {

	public static final List<ILPItemAcceptor> ACCEPTORS = new ArrayList<>();

	private final LogisticsTileGenericPipe pipe;
	private final Direction dir;

	public ItemInsertionHandler(LogisticsTileGenericPipe pipe, Direction dir) {
		this.pipe = pipe;
		this.dir = dir;
	}

	/** Items go straight into the pipe; a simulated insert always accepts everything. */
	@Nonnull
	public ItemStack insertItem(@Nonnull ItemStack stack, boolean simulate) {
		if (!simulate) {
			return handleItemInsetion(pipe, dir, stack);
		}
		return ItemStack.EMPTY;
	}

	@Nonnull
	public static ItemStack handleItemInsetion(LogisticsTileGenericPipe pipe, Direction from, @Nonnull ItemStack stack) {
		for (ILPItemAcceptor acceptor : ACCEPTORS) {
			if (acceptor.accept(pipe, from, stack)) {
				return ItemStack.EMPTY;
			}
		}
		return pipe.insertItem(from, stack);
	}
}
