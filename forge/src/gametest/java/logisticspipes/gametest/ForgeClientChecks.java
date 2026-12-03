package logisticspipes.gametest;

import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

import net.minecraftforge.client.event.AddFramePassEvent;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.extensions.common.IClientBlockExtensions;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fluids.FluidStack;

import logisticspipes.platform.forge.ForgeFluids;
import logisticspipes.utils.FluidIdentifier;

public final class ForgeClientChecks implements ClientCheckHooks {

	private static boolean worldOpened;

	private ForgeClientChecks() {}

	static void register(IEventBus modBus) {
		LPClientChecks.install(new ForgeClientChecks());
		MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent.Post event) -> {
			openTestbed();
			LPClientChecks.onClientTick();
		});
		MinecraftForge.EVENT_BUS.addListener((AddFramePassEvent event) -> {
			FramePass pass = event.createPass(ResourceLocation.fromNamespaceAndPath("logisticspipes_gametest", "client_check"));
			event.getBundle().main = pass.readsAndWrites(event.getBundle().main);
			pass.executes(() -> LPClientChecks.onRenderLevel(new PoseStack()));
		});
		modBus.addListener((AddGuiOverlayLayersEvent event) -> event.getLayeredDraw().add(
				ResourceLocation.fromNamespaceAndPath("logisticspipes_gametest", "client_check"),
				(graphics, deltaTracker) -> LPClientChecks.onRenderGui(graphics)));
	}

	private static void openTestbed() {
		Minecraft mc = Minecraft.getInstance();
		if (worldOpened || !Boolean.getBoolean("lp.clientcheck") || !(mc.screen instanceof TitleScreen)) return;
		worldOpened = true;
		mc.createWorldOpenFlows().openWorld("LP Testbed", () -> mc.setScreen(new TitleScreen()));
	}

	@Override
	public boolean mouseClickConsumed(Screen screen, double x, double y, int button) {
		return MinecraftForge.EVENT_BUS.post(new ScreenEvent.MouseButtonPressed.Pre(screen, x, y, button));
	}

	@Override
	public boolean addHitEffects(BlockState state, ClientLevel level, BlockHitResult hit, ParticleEngine engine) {
		return IClientBlockExtensions.of(state).addHitEffects(state, level, hit, engine);
	}

	@Override
	public boolean addDestroyEffects(BlockState state, ClientLevel level, BlockPos pos, ParticleEngine engine) {
		return IClientBlockExtensions.of(state).addDestroyEffects(state, level, pos, engine);
	}

	@Override
	public FluidIdentifier water() {
		return ForgeFluids.identify(new FluidStack(Fluids.WATER, 1000));
	}

	@Override
	public void startTheOneProbe(Minecraft mc) {
		throw new IllegalStateException("The One Probe check runs on NeoForge only");
	}
}
