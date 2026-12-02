package logisticspipes.platform.neoforge.client;

import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;

import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;

import logisticspipes.renderer.PipeParticleEffects;

/** Client extension objects, registered through RegisterClientExtensionsEvent. */
final class NeoForgeClientExtensions {

	private NeoForgeClientExtensions() {}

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
}
