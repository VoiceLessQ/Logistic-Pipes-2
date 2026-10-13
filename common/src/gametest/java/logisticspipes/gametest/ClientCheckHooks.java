package logisticspipes.gametest;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import logisticspipes.utils.FluidIdentifier;

public interface ClientCheckHooks {

	boolean mouseClickConsumed(Screen screen, double x, double y, int button);

	boolean addHitEffects(BlockState state, ClientLevel level, BlockHitResult hit, ParticleEngine engine);

	boolean addDestroyEffects(BlockState state, ClientLevel level, BlockPos pos, ParticleEngine engine);

	FluidIdentifier water();

	void startTheOneProbe(Minecraft mc) throws ReflectiveOperationException;
}
