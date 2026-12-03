package logisticspipes.platform.fabric.mixin;

import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import logisticspipes.platform.fabric.event.FabricCommonEvents;

@Mixin(SerializableChunkData.class)
public abstract class ChunkSerializerMixin {

	@Inject(method = "parse", at = @At("RETURN"))
	private static void logisticspipes$onChunkDataLoad(LevelHeightAccessor level, RegistryAccess registries, CompoundTag tag, CallbackInfoReturnable<SerializableChunkData> cir) {
		if (cir.getReturnValue() != null) FabricCommonEvents.onChunkDataLoad(cir.getReturnValue().blockEntities());
	}
}
