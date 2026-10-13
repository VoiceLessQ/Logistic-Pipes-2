package logisticspipes.platform.fabric.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import logisticspipes.platform.fabric.event.FabricBlockEntityHooks;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {

	@Inject(method = "handleBlockEntityData", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/util/thread/BlockableEventLoop;)V", shift = At.Shift.AFTER), cancellable = true)
	private void logisticspipes$onDataPacket(ClientboundBlockEntityDataPacket packet, CallbackInfo ci) {
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) return;
		BlockEntity blockEntity = level.getBlockEntity(packet.getPos(), packet.getType()).orElse(null);
		if (blockEntity == null) return;
		ClientPacketListener self = (ClientPacketListener) (Object) this;
		if (FabricBlockEntityHooks.onDataPacket(blockEntity, self.getConnection(), packet, self.registryAccess())) ci.cancel();
	}
}
