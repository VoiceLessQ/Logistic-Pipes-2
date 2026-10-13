package logisticspipes.platform.fabric.mixin;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import logisticspipes.platform.fabric.event.FabricBlockEntityHooks;
import logisticspipes.platform.fabric.event.FabricGameEvents;
import logisticspipes.platform.fabric.event.FreshBlockEntityQueue;

@Mixin(Level.class)
public abstract class LevelMixin implements FreshBlockEntityQueue {

	@Unique
	private List<BlockEntity> logisticspipes$freshBlockEntities = new ArrayList<>();

	@Override
	public void logisticspipes$addFreshBlockEntity(BlockEntity blockEntity) {
		logisticspipes$freshBlockEntities.add(blockEntity);
	}

	@Inject(method = "tickBlockEntities", at = @At("HEAD"))
	private void logisticspipes$loadFreshBlockEntities(CallbackInfo ci) {
		if (logisticspipes$freshBlockEntities.isEmpty()) return;
		List<BlockEntity> fresh = logisticspipes$freshBlockEntities;
		logisticspipes$freshBlockEntities = new ArrayList<>();
		FabricBlockEntityHooks.runLoad(fresh);
	}

	@ModifyReturnValue(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At("RETURN"))
	private boolean logisticspipes$captureBlockPlacement(boolean changed, @Local(argsOnly = true) BlockPos pos) {
		if (changed) FabricGameEvents.onBlockSet((Level) (Object) this, pos);
		return changed;
	}
}
