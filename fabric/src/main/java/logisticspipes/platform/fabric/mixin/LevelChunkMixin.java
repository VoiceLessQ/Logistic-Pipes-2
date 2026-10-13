package logisticspipes.platform.fabric.mixin;

import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import logisticspipes.platform.fabric.event.FabricBlockEntityHooks;

@Mixin(LevelChunk.class)
public abstract class LevelChunkMixin {

	@Shadow
	public abstract Level getLevel();

	@Shadow
	public abstract Map<BlockPos, BlockEntity> getBlockEntities();

	@Shadow
	public abstract BlockEntity getBlockEntity(BlockPos pos, LevelChunk.EntityCreationType creationType);

	@Shadow
	private boolean isInLevel() {
		throw new AssertionError();
	}

	@Inject(method = "addAndRegisterBlockEntity", at = @At("TAIL"))
	private void logisticspipes$queueLoad(BlockEntity blockEntity, CallbackInfo ci) {
		if (isInLevel()) FabricBlockEntityHooks.queueLoad(getLevel(), blockEntity);
	}

	@Inject(method = "registerAllBlockEntitiesAfterLevelLoad", at = @At("HEAD"))
	private void logisticspipes$queueLoadAll(CallbackInfo ci) {
		Level level = getLevel();
		for (BlockEntity blockEntity : getBlockEntities().values()) {
			FabricBlockEntityHooks.queueLoad(level, blockEntity);
		}
	}

	@Inject(method = "clearAllBlockEntities", at = @At("HEAD"))
	private void logisticspipes$chunkUnloaded(CallbackInfo ci) {
		for (BlockEntity blockEntity : getBlockEntities().values()) {
			FabricBlockEntityHooks.onChunkUnloaded(blockEntity);
		}
	}

	@ModifyArg(method = "replaceWithPacketData", at = @At(value = "INVOKE", target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V"))
	private Object logisticspipes$handleUpdateTag(Object output) {
		ClientboundLevelChunkPacketData.BlockEntityTagOutput vanilla = (ClientboundLevelChunkPacketData.BlockEntityTagOutput) output;
		return (ClientboundLevelChunkPacketData.BlockEntityTagOutput) (pos, type, tag) -> {
			BlockEntity blockEntity = getBlockEntity(pos, LevelChunk.EntityCreationType.IMMEDIATE);
			if (blockEntity == null || tag == null || blockEntity.getType() != type
					|| !FabricBlockEntityHooks.handleUpdateTag(blockEntity, tag, getLevel().registryAccess())) {
				vanilla.accept(pos, type, tag);
			}
		};
	}
}
