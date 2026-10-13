package logisticspipes.platform.fabric.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.storage.ChunkSerializer;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import logisticspipes.platform.fabric.event.FabricCommonEvents;

@Mixin(ChunkSerializer.class)
public abstract class ChunkSerializerMixin {

	@Inject(method = "read", at = @At("RETURN"))
	private static void logisticspipes$onChunkDataLoad(ServerLevel level, PoiManager poiManager, RegionStorageInfo storageInfo, ChunkPos pos, CompoundTag tag, CallbackInfoReturnable<ProtoChunk> cir) {
		FabricCommonEvents.onChunkDataLoad(tag);
	}
}
