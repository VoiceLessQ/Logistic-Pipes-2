package logisticspipes.gametest;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.fluids.FluidStack;

import logisticspipes.LPConstants;
import logisticspipes.pipes.basic.CoreRoutedPipe;
import logisticspipes.pipes.basic.LogisticsTileGenericPipe;
import logisticspipes.platform.neoforge.NeoForgeFluids;
import logisticspipes.utils.FluidIdentifier;

@EventBusSubscriber(modid = LPConstants.LP_MOD_ID, value = Dist.CLIENT)
public final class NeoForgeClientChecks implements ClientCheckHooks {

	static {
		LPClientChecks.install(new NeoForgeClientChecks());
	}

	private NeoForgeClientChecks() {}

	@SubscribeEvent
	public static void onClientTick(ClientTickEvent.Post event) {
		LPClientChecks.onClientTick();
	}

	@SubscribeEvent
	public static void onRenderLevel(RenderLevelStageEvent event) {
		if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) LPClientChecks.onRenderLevel(event.getPoseStack());
	}

	@SubscribeEvent
	public static void onRenderGui(RenderGuiEvent.Post event) {
		LPClientChecks.onRenderGui(event.getGuiGraphics());
	}

	@Override
	public boolean mouseClickConsumed(Screen screen, double x, double y, int button) {
		return NeoForge.EVENT_BUS.post(new ScreenEvent.MouseButtonPressed.Pre(screen, x, y, button)).isCanceled();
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
		return NeoForgeFluids.identify(new FluidStack(Fluids.WATER, 1000));
	}

	@Override
	public void startTheOneProbe(Minecraft mc) throws ReflectiveOperationException {
		// the probe step waits 40 ticks; a pause menu from lost focus would cover the screenshot
		mc.options.pauseOnLostFocus = false;
		String problem = TheOneProbeClientCheck.drawElement(mc);
		LPClientChecks.result("top.drawElement", problem == null, problem == null ? "LPText drawn" : problem);
		for (LogisticsTileGenericPipe pipe : LPClientChecks.loadedPipes(mc)) {
			BlockPos pos = pipe.getBlockPos();
			if (pipe.pipe instanceof CoreRoutedPipe && mc.level.isEmptyBlock(pos.above()) && mc.level.isEmptyBlock(pos.above(2))) {
				TheOneProbeClientCheck.lookAtPipe(mc, pos);
				logisticspipes.LogisticsPipes.log.info("LPCHECK INFO top: looking down at {} {}", pipe.pipe.getClass().getSimpleName(), pos);
				return;
			}
		}
		LPClientChecks.result("top.overlay", false, "no routed pipe with two air blocks above");
	}
}
