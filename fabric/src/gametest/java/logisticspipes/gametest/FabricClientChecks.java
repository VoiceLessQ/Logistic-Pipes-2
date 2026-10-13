package logisticspipes.gametest;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;

import logisticspipes.platform.fabric.client.FabricClientEvents;
import logisticspipes.platform.fabric.transfer.FabricFluids;
import logisticspipes.utils.FluidIdentifier;

public final class FabricClientChecks implements ClientModInitializer, ClientCheckHooks {

	@Override
	public void onInitializeClient() {
		LPClientChecks.install(this);
		ClientTickEvents.END_CLIENT_TICK.register(client -> LPClientChecks.onClientTick());
		WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> LPClientChecks.onRenderLevel(context.matrixStack()));
		HudRenderCallback.EVENT.register((graphics, tickCounter) -> LPClientChecks.onRenderGui(graphics));
	}

	@Override
	public boolean mouseClickConsumed(Screen screen, double x, double y, int button) {
		return !ScreenMouseEvents.allowMouseClick(screen).invoker().allowMouseClick(screen, x, y, button);
	}

	@Override
	public boolean addHitEffects(BlockState state, ClientLevel level, BlockHitResult hit, ParticleEngine engine) {
		return FabricClientEvents.addHitEffects(level, hit.getBlockPos(), hit, engine);
	}

	@Override
	public boolean addDestroyEffects(BlockState state, ClientLevel level, BlockPos pos, ParticleEngine engine) {
		return FabricClientEvents.addDestroyEffects(level, pos, state, engine);
	}

	@Override
	public FluidIdentifier water() {
		return FabricFluids.identify(FluidVariant.of(Fluids.WATER));
	}

	@Override
	public void startTheOneProbe(Minecraft mc) {
		throw new IllegalStateException("The One Probe check runs on NeoForge only");
	}
}
