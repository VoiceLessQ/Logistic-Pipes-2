package logisticspipes.platform.forge.client;

import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;

import net.minecraftforge.client.extensions.common.IClientBlockExtensions;

import logisticspipes.pipes.basic.LogisticsBlockGenericPipe;
import logisticspipes.renderer.PipeParticleEffects;

final class ForgeClientExtensions {

	private ForgeClientExtensions() {}

	static final IClientBlockExtensions PIPE_BLOCK = new IClientBlockExtensions() {
		@Override
		public boolean addHitEffects(BlockState state, Level level, HitResult target, ParticleEngine manager) {
			return PipeParticleEffects.addHitEffects(state, level, target, manager);
		}

		@Override
		public boolean addDestroyEffects(BlockState state, Level level, BlockPos pos, ParticleEngine manager) {
			return PipeParticleEffects.addDestroyEffects(state, level, pos, manager);
		}
	};

	static void attach() {
		BuiltInRegistries.BLOCK.forEach(block -> {
			if (block instanceof LogisticsBlockGenericPipe) {
				block.renderProperties = PIPE_BLOCK;
			}
		});
	}
}
