package logisticspipes.platform.fabric.mixin;

import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import logisticspipes.platform.fabric.event.FabricGameEvents;

@Mixin(ChunkMap.class)
public abstract class ChunkMapMixin {

	@Inject(method = "markChunkPendingToSend(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/level/chunk/LevelChunk;)V", at = @At("TAIL"))
	private static void logisticspipes$onChunkWatch(ServerPlayer player, LevelChunk chunk, CallbackInfo ci) {
		FabricGameEvents.onChunkWatch(player, chunk.getPos());
	}

	@Inject(method = "dropChunk", at = @At("HEAD"))
	private static void logisticspipes$onChunkUnWatch(ServerPlayer player, ChunkPos pos, CallbackInfo ci) {
		FabricGameEvents.onChunkUnWatch(player, pos);
	}
}
