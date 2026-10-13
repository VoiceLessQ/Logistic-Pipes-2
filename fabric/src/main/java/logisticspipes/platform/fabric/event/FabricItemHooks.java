package logisticspipes.platform.fabric.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;

import logisticspipes.items.ItemDisk;
import logisticspipes.items.ItemLogisticsProgrammer;
import logisticspipes.items.ItemPipeManager;
import logisticspipes.items.LogisticsItemCard;

public final class FabricItemHooks {

	private FabricItemHooks() {}

	public static int getMaxStackSize(ItemStack stack, int vanillaSize) {
		if (stack.getItem() instanceof ItemDisk disk) return disk.getMaxStackSize(stack);
		if (stack.getItem() instanceof LogisticsItemCard card) return card.getMaxStackSize(stack);
		return vanillaSize;
	}

	public static ItemStack getRecipeRemainder(ItemLogisticsProgrammer item, ItemStack stack) {
		return item.hasCraftingRemainingItem(stack) ? item.getCraftingRemainingItem(stack) : ItemStack.EMPTY;
	}

	public static boolean sneakBypassesUse(Player player, LevelReader level, BlockPos pos) {
		return doesSneakBypassUse(player.getMainHandItem(), level, pos, player) && doesSneakBypassUse(player.getOffhandItem(), level, pos, player);
	}

	private static boolean doesSneakBypassUse(ItemStack stack, LevelReader level, BlockPos pos, Player player) {
		return stack.isEmpty() || (stack.getItem() instanceof ItemPipeManager manager && manager.doesSneakBypassUse(stack, level, pos, player));
	}
}
