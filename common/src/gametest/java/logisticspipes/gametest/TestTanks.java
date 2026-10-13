package logisticspipes.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;

public interface TestTanks {

	void fillWater(GameTestHelper helper, BlockPos pos, int amount);

	int water(GameTestHelper helper, BlockPos pos);
}
