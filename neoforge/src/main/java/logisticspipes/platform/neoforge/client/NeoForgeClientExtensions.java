package logisticspipes.platform.neoforge.client;

import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;

import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

import logisticspipes.renderer.LogisticsPipeItemRenderer;
import logisticspipes.renderer.LogisticsSolidBlockItemRenderer;
import logisticspipes.renderer.PipeParticleEffects;

/** Client extension objects, registered through RegisterClientExtensionsEvent. */
final class NeoForgeClientExtensions {

	private NeoForgeClientExtensions() {}

	static final IClientItemExtensions PIPE_ITEM = new IClientItemExtensions() {
		@Override
		public BlockEntityWithoutLevelRenderer getCustomRenderer() {
			return LogisticsPipeItemRenderer.instance();
		}
	};

	static final IClientItemExtensions SOLID_BLOCK_ITEM = new IClientItemExtensions() {
		@Override
		public BlockEntityWithoutLevelRenderer getCustomRenderer() {
			return LogisticsSolidBlockItemRenderer.instance();
		}
	};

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
