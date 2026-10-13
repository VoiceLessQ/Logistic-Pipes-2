package logisticspipes.platform.fabric.mixin;

import java.util.EnumSet;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import logisticspipes.platform.fabric.event.FabricGameEvents;

@Mixin(DiodeBlock.class)
public abstract class DiodeBlockMixin {

	@Inject(method = "updateNeighborsInFront", at = @At("HEAD"))
	private void logisticspipes$onNeighborNotify(Level level, BlockPos pos, BlockState state, CallbackInfo ci) {
		FabricGameEvents.onNeighborNotify(level, pos, EnumSet.of(state.getValue(DiodeBlock.FACING).getOpposite()));
	}
}
