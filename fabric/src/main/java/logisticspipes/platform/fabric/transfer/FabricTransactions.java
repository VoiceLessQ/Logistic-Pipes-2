package logisticspipes.platform.fabric.transfer;

import java.util.function.ToLongFunction;

import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

final class FabricTransactions {

	private FabricTransactions() {}

	static long apply(boolean execute, ToLongFunction<TransactionContext> action) {
		try (Transaction transaction = Transaction.openOuter()) {
			long result = action.applyAsLong(transaction);
			if (execute) {
				transaction.commit();
			}
			return result;
		}
	}

	static int clamp(long value) {
		return (int) Math.max(0, Math.min(Integer.MAX_VALUE, value));
	}
}
