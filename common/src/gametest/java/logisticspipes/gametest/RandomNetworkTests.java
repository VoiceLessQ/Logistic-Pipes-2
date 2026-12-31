package logisticspipes.gametest;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import logisticspipes.logisticspipes.IRoutedItem;
import logisticspipes.pipes.basic.CoreRoutedPipe;
import logisticspipes.pipes.basic.LogisticsTileGenericPipe;
import logisticspipes.transport.LPTravelingItem;
import logisticspipes.utils.item.ItemIdentifierStack;
import logisticspipes.utils.tuples.Triplet;

/**
 * Random networks on the "long" template (61 x 3 x 5): a source barrel behind a provider chassis, a random path of transport
 * pipes, and supplier pipes that each want one item type into their own barrel. Every tick the items in barrels, pipes and on
 * the ground must add up to what the source started with. Without a broken pipe each supplier ends with the smaller of what it
 * wants and what the source had, and nothing is left travelling.
 */
public final class RandomNetworkTests {

	private static final List<Item> POOL = List.of(Items.IRON_INGOT, Items.COBBLESTONE, Items.OAK_LOG, Items.REDSTONE, Items.DIAMOND);
	private static final String TRANSPORT = "logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_transport_basic\"}";
	private static final int X_MAX = 58, SETTLE_TICKS = 100, AFTER_BREAK = 200;
	private static final Field SEND_QUEUE, TO_ADD, TO_LOAD;

	static {
		try {
			SEND_QUEUE = CoreRoutedPipe.class.getDeclaredField("_sendQueue");
			SEND_QUEUE.setAccessible(true);
			TO_ADD = logisticspipes.transport.LPItemList.class.getDeclaredField("toAdd");
			TO_ADD.setAccessible(true);
			TO_LOAD = logisticspipes.transport.LPItemList.class.getDeclaredField("toLoad");
			TO_LOAD.setAccessible(true);
		} catch (NoSuchFieldException e) {
			throw new IllegalStateException(e);
		}
	}

	private RandomNetworkTests() {}

	private record Supplier(BlockPos pipe, BlockPos barrel, Item item, int wants) {}

	public static void itemsAreNeverLostOrDuplicated(GameTestHelper helper, long seed) {
		Random rng = new Random(seed);
		BlockPos source = new BlockPos(0, 1, 2), chassis = new BlockPos(1, 1, 2);
		Set<BlockPos> used = new HashSet<>(List.of(source, chassis, new BlockPos(1, 1, 1), new BlockPos(1, 1, 0)));

		List<BlockPos> path = new ArrayList<>();
		BlockPos at = new BlockPos(2, 1, 2);
		path.add(at);
		used.add(at);
		Direction[] moves = {Direction.EAST, Direction.EAST, Direction.EAST, Direction.NORTH, Direction.SOUTH, Direction.UP, Direction.DOWN};
		for (int steps = 8 + rng.nextInt(45); steps > 0; steps--) {
			BlockPos next = null;
			for (int tries = 0; tries < 12 && next == null; tries++) {
				BlockPos c = at.relative(moves[rng.nextInt(moves.length)]);
				if (c.getX() > 2 && c.getX() <= X_MAX && c.getY() >= 1 && c.getY() <= 2 && c.getZ() >= 1 && c.getZ() <= 3 && !used.contains(c)) next = c;
			}
			if (next == null) break;
			path.add(next);
			used.add(next);
			at = next;
		}

		Map<Item, Integer> stock = new HashMap<>();
		List<Item> sourceTypes = new ArrayList<>(POOL);
		java.util.Collections.shuffle(sourceTypes, rng);
		StringBuilder slots = new StringBuilder();
		int slot = 0;
		for (Item item : sourceTypes.subList(0, 1 + rng.nextInt(3))) {
			int left = rng.nextInt(161);
			stock.put(item, left);
			for (; left > 0; slot++) {
				int n = Math.min(64, left);
				left -= n;
				if (slots.length() > 0) slots.append(',');
				slots.append("{Slot:").append(slot).append("b,id:\"").append(BuiltInRegistries.ITEM.getKey(item)).append("\",count:").append(n).append('}');
			}
		}

		List<Item> wantTypes = new ArrayList<>(POOL);
		java.util.Collections.shuffle(wantTypes, rng);
		List<Supplier> suppliers = new ArrayList<>();
		List<Integer> spots = new ArrayList<>();
		for (int i = 1; i < path.size(); i++) spots.add(i);
		java.util.Collections.shuffle(spots, rng);
		int wanted = 1 + rng.nextInt(3);
		for (int i : spots) {
			if (suppliers.size() == wanted) break;
			BlockPos pipe = path.get(i);
			BlockPos barrel = freeNeighbour(pipe, used, suppliers, chassis, source);
			if (barrel == null) continue;
			used.add(barrel);
			suppliers.add(new Supplier(pipe, barrel, wantTypes.get(suppliers.size()), 1 + rng.nextInt(64)));
		}
		helper.assertTrue(!suppliers.isEmpty(), "seed " + seed + ": no room for a supplier barrel");

		List<BlockPos> transports = new ArrayList<>(path);
		suppliers.forEach(s -> transports.remove(s.pipe()));
		boolean breaks = !transports.isEmpty() && rng.nextInt(100) < 35;
		int breakAt = 20 + rng.nextInt(80);
		BlockPos broken = breaks ? transports.get(rng.nextInt(transports.size())) : null;

		String layout = "seed " + seed + ", " + path.size() + " pipes, source " + stock + ", suppliers "
				+ suppliers.stream().map(s -> s.item() + "x" + s.wants() + "@" + s.pipe().toShortString()).toList()
				+ (breaks ? ", break " + broken.toShortString() + " at tick " + breakAt : "");

		List<String> commands = new ArrayList<>();
		commands.add(set(helper, source, "barrel{Items:[" + slots + "]}"));
		commands.add(set(helper, chassis, "logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_chassis_mk1\",\"modules.listSize\":1,\"modules.listItem.0\":{\"slotted_module.slot\":0,\"slotted_module.name\":\"provider\"}}"));
		commands.add(set(helper, new BlockPos(1, 1, 1), "logisticspipes:power_junction"));
		commands.add(set(helper, new BlockPos(1, 1, 0), "logisticspipes:creative_power_source"));
		for (BlockPos p : transports) commands.add(set(helper, p, TRANSPORT));
		for (Supplier s : suppliers) {
			commands.add(set(helper, s.barrel(), "barrel"));
			commands.add(set(helper, s.pipe(), "logisticspipes:pipe{pipeIdName:\"logisticspipes:pipe_supplier\",supplierInvitemsCount:9,supplierInvitems:[{index:0,id:\""
					+ BuiltInRegistries.ITEM.getKey(s.item()) + "\",count:" + s.wants() + "}]}"));
		}
		run(helper, commands, layout);
		// the chassis faces any one neighbour (a findAny over its adjacents), here often the power junction: face the barrel like a wrench would
		CoreRoutedPipe provider = routed(helper, chassis);
		helper.assertTrue(provider instanceof logisticspipes.pipes.PipeLogisticsChassis, layout + ": no chassis at " + chassis);
		((logisticspipes.pipes.PipeLogisticsChassis) provider).setPointedOrientation(Direction.WEST);

		Map<Item, Integer> start = new HashMap<>();
		for (Item item : POOL) start.put(item, stock.getOrDefault(item, 0));
		long[] begun = {-1};
		helper.onEachTick(() -> {
			if (begun[0] < 0) begun[0] = helper.getTick();
			long t = helper.getTick() - begun[0];
			if (breaks && t == breakAt) {
				helper.getLevel().destroyBlock(helper.absolutePos(broken), true);   // with drops, as a survival player
			}
			Map<Item, Integer> now = census(helper, false);
			if (!now.equals(start)) {
				throw new GameTestAssertException(layout + ": tick " + t + " counts " + now + ", expected " + start + "; in pipes " + census(helper, true)
						+ "; on the ground " + ground(helper) + "; pipe contents " + where(helper));
			}
		});
		helper.succeedWhen(() -> {
			long t = helper.getTick() - begun[0];
			helper.assertTrue(begun[0] >= 0 && t >= (breaks ? breakAt + AFTER_BREAK : SETTLE_TICKS), "still settling");
			Map<Item, Integer> moving = census(helper, true);
			helper.assertTrue(moving.values().stream().allMatch(n -> n == 0), layout + ": still in pipes " + moving);
			String result = layout + ": delivered " + suppliers.stream().map(s -> s.item() + " " + count(helper, s.barrel(), s.item()) + "/"
					+ Math.min(s.wants(), start.get(s.item()))).toList() + ", source left " + POOL.stream().map(i -> count(helper, source, i)).toList();
			for (Supplier s : suppliers) {
				int expected = Math.min(s.wants(), start.get(s.item()));
				for (Item item : POOL) {
					int have = count(helper, s.barrel(), item);
					if (item != s.item()) {
						helper.assertTrue(have == 0, layout + ": " + item + " x" + have + " in the barrel for " + s.item());
					} else if (breaks) {
						helper.assertTrue(have <= expected, layout + ": " + have + " " + item + " delivered, more than " + expected);
					} else {
						helper.assertTrue(have == expected, result);
					}
				}
			}
		});
	}

	/** Items an LPItemList holds back for its next update: added during its own iteration, or waiting to load. */
	@SuppressWarnings("unchecked")
	private static List<LPTravelingItem> scheduled(LogisticsTileGenericPipe tile) {
		try {
			List<LPTravelingItem> out = new ArrayList<>((Set<LPTravelingItem>) TO_ADD.get(tile.pipe.transport.items));
			out.addAll((Set<LPTravelingItem>) TO_LOAD.get(tile.pipe.transport.items));
			return out;
		} catch (IllegalAccessException e) {
			throw new IllegalStateException(e);
		}
	}

	/** Every pipe that holds something, with what and its direction, for a failure message. */
	private static String where(GameTestHelper helper) {
		List<String> out = new ArrayList<>();
		for (BlockPos rel : BlockPos.betweenClosed(BlockPos.ZERO, new BlockPos(60, 2, 4))) {
			if (helper.getLevel().getBlockEntity(helper.absolutePos(rel)) instanceof LogisticsTileGenericPipe tile && tile.pipe != null) {
				for (LPTravelingItem item : tile.pipe.transport.items) {
					out.add(rel.toShortString() + " " + item.getItemIdentifierStack() + " pos " + String.format("%.2f", item.getPosition())
							+ " in " + item.input + " out " + item.output + (item instanceof logisticspipes.transport.LPTravelingItem.LPTravelingItemServer server && server.getInfo() != null
							? " dest " + server.getInfo().destinationint + " mode " + server.getTransportMode() : ""));
				}
				for (Triplet<ItemIdentifierStack, ?, ?> buffered : tile.pipe.transport._itemBuffer) out.add(rel.toShortString() + " buffered " + buffered.getValue1());
				for (LPTravelingItem item : scheduled(tile)) out.add(rel.toShortString() + " scheduled " + item.getItemIdentifierStack());
			}
		}
		return out.toString();
	}

	private static List<String> ground(GameTestHelper helper) {
		BlockPos lo = helper.absolutePos(BlockPos.ZERO), hi = helper.absolutePos(new BlockPos(60, 2, 4)), min = BlockPos.min(lo, hi);
		AABB area = new AABB(Vec3.atLowerCornerOf(min), Vec3.atLowerCornerOf(BlockPos.max(lo, hi).offset(1, 1, 1))).inflate(4);
		return helper.getLevel().getEntitiesOfClass(ItemEntity.class, area).stream()
				.map(e -> e.getItem().getCount() + " " + e.getItem().getItem() + " at " + e.blockPosition().subtract(min).toShortString()).toList();
	}

	private static CoreRoutedPipe routed(GameTestHelper helper, BlockPos rel) {
		return helper.getBlockEntity(rel) instanceof LogisticsTileGenericPipe t && t.pipe instanceof CoreRoutedPipe r ? r : null;
	}

	/** A free spot next to this pipe for its barrel, touching no other routed pipe, the source or another barrel. */
	private static BlockPos freeNeighbour(BlockPos pipe, Set<BlockPos> used, List<Supplier> suppliers, BlockPos chassis, BlockPos source) {
		for (Direction d : Direction.values()) {
			BlockPos c = pipe.relative(d);
			if (c.getX() < 0 || c.getX() > 60 || c.getY() < 0 || c.getY() > 2 || c.getZ() < 0 || c.getZ() > 4 || used.contains(c)) continue;
			boolean clear = true;
			for (Direction e : Direction.values()) {
				BlockPos n = c.relative(e);
				if (n.equals(pipe)) continue;
				if (n.equals(chassis) || n.equals(source) || suppliers.stream().anyMatch(s -> s.pipe().equals(n) || s.barrel().equals(n))) clear = false;
			}
			if (clear) return c;
		}
		return null;
	}

	/** Pool items in barrels, pipes and on the ground; with pipesOnly, just those still travelling or queued. */
	private static Map<Item, Integer> census(GameTestHelper helper, boolean pipesOnly) {
		Map<Item, Integer> out = new HashMap<>();
		for (Item item : POOL) out.put(item, 0);
		ServerLevel level = helper.getLevel();
		BlockPos lo = helper.absolutePos(BlockPos.ZERO), hi = helper.absolutePos(new BlockPos(60, 2, 4));
		for (BlockPos pos : BlockPos.betweenClosed(BlockPos.min(lo, hi), BlockPos.max(lo, hi))) {
			BlockEntity be = level.getBlockEntity(pos);
			if (be instanceof LogisticsTileGenericPipe tile && tile.pipe != null) {
				for (LPTravelingItem item : tile.pipe.transport.items) add(out, item.getItemIdentifierStack());
				for (Triplet<ItemIdentifierStack, ?, ?> buffered : tile.pipe.transport._itemBuffer) add(out, buffered.getValue1());
				for (LPTravelingItem item : scheduled(tile)) add(out, item.getItemIdentifierStack());
				if (tile.pipe instanceof CoreRoutedPipe routed) {
					try {
						for (Object queued : (List<?>) SEND_QUEUE.get(routed)) {
							add(out, ((IRoutedItem) ((Triplet<?, ?, ?>) queued).getValue1()).getItemIdentifierStack());
						}
					} catch (IllegalAccessException e) {
						throw new IllegalStateException(e);
					}
				}
			} else if (!pipesOnly && be instanceof Container container) {
				for (int i = 0; i < container.getContainerSize(); i++) add(out, container.getItem(i));
			}
		}
		if (!pipesOnly) {
			AABB area = new AABB(Vec3.atLowerCornerOf(BlockPos.min(lo, hi)), Vec3.atLowerCornerOf(BlockPos.max(lo, hi).offset(1, 1, 1))).inflate(4);
			for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, area)) add(out, entity.getItem());
		}
		return out;
	}

	private static void add(Map<Item, Integer> out, ItemIdentifierStack stack) {
		if (stack != null) out.computeIfPresent(stack.getItem().item, (k, n) -> n + stack.getStackSize());
	}

	private static void add(Map<Item, Integer> out, ItemStack stack) {
		if (!stack.isEmpty()) out.computeIfPresent(stack.getItem(), (k, n) -> n + stack.getCount());
	}

	private static int count(GameTestHelper helper, BlockPos pos, Item item) {
		if (!(helper.getBlockEntity(pos) instanceof Container container)) throw new GameTestAssertException("no barrel at " + pos);
		int n = 0;
		for (int i = 0; i < container.getContainerSize(); i++) if (container.getItem(i).is(item)) n += container.getItem(i).getCount();
		return n;
	}

	private static String set(GameTestHelper helper, BlockPos rel, String block) {
		BlockPos p = helper.absolutePos(rel);
		return "setblock " + p.getX() + " " + p.getY() + " " + p.getZ() + " " + block;
	}

	private static void run(GameTestHelper helper, List<String> commands, String layout) {
		ServerLevel level = helper.getLevel();
		CommandSourceStack source = level.getServer().createCommandSourceStack().withLevel(level).withPermission(4).withSuppressedOutput();
		for (String command : commands) {
			try {
				helper.assertTrue(level.getServer().getCommands().getDispatcher().execute(command, source) > 0, layout + ": command failed: " + command);
			} catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
				throw new GameTestAssertException(layout + ": " + command + ": " + e.getMessage());
			}
		}
	}
}
