package logisticspipes.renderer;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import logisticspipes.pipes.basic.CoreUnroutedPipe;
import logisticspipes.pipes.basic.LogisticsBlockGenericPipe;
import logisticspipes.renderer.newpipe.LogisticsNewRenderPipe;

/**
 * Client-only hit and break particles for the pipe block. Each method returns true when
 * it handled the effect, so the loader skips the vanilla particles.
 */
public final class PipeParticleEffects {

	private PipeParticleEffects() {}

	/** LP1 addHitEffects: crack particles textured with the pipe's item icon. */
	public static boolean addHitEffects(BlockState state, Level level, HitResult target, ParticleEngine manager) {
		if (!(target instanceof BlockHitResult hit) || !(level instanceof ClientLevel clientLevel)) return false;
		BlockPos pos = hit.getBlockPos();
		CoreUnroutedPipe pipe = LogisticsBlockGenericPipe.getPipe(level, pos);
		if (pipe == null) return false;
		TextureAtlasSprite icon = pipe.getIconProvider().getIcon(pipe.getIconIndexForItem());
		if (icon == null) return false;
		// same placement as vanilla ParticleEngine.crack
		AABB box = state.getShape(level, pos).bounds();
		RandomSource rand = level.getRandom();
		double px = pos.getX() + rand.nextDouble() * (box.maxX - box.minX - 0.2) + 0.1 + box.minX;
		double py = pos.getY() + rand.nextDouble() * (box.maxY - box.minY - 0.2) + 0.1 + box.minY;
		double pz = pos.getZ() + rand.nextDouble() * (box.maxZ - box.minZ - 0.2) + 0.1 + box.minZ;
		switch (hit.getDirection()) {
			case DOWN -> py = pos.getY() + box.minY - 0.1;
			case UP -> py = pos.getY() + box.maxY + 0.1;
			case NORTH -> pz = pos.getZ() + box.minZ - 0.1;
			case SOUTH -> pz = pos.getZ() + box.maxZ + 0.1;
			case WEST -> px = pos.getX() + box.minX - 0.1;
			case EAST -> px = pos.getX() + box.maxX + 0.1;
		}
		manager.add(new TerrainParticle(clientLevel, px, py, pz, 0, 0, 0, state, pos) {
			{
				setSprite(icon);
			}
		}.setPower(0.2F).scale(0.6F));
		return true;
	}

	/** LP1 addDestroyEffects: the pipe model breaks into shards. */
	public static boolean addDestroyEffects(BlockState state, Level level, BlockPos pos, ParticleEngine manager) {
		CoreUnroutedPipe pipe = LogisticsBlockGenericPipe.getPipe(level, pos);
		if (pipe == null || pipe.container == null || pipe.container.renderState.cachedRenderer == null
				|| !(level instanceof ClientLevel clientLevel)) {
			return false;
		}
		LogisticsNewRenderPipe.renderDestruction(pipe, clientLevel, pos.getX(), pos.getY(), pos.getZ(), manager);
		return true;
	}
}
