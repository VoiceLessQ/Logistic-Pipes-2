package logisticspipes.platform.fabric.client.mixin;

import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.TextureAtlas;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import logisticspipes.platform.fabric.client.FabricClientEvents;

@Mixin(TextureAtlas.class)
public abstract class TextureAtlasMixin {

	@Inject(method = "upload", at = @At("TAIL"))
	private void logisticspipes$onTextureAtlasStitched(SpriteLoader.Preparations preparations, CallbackInfo ci) {
		FabricClientEvents.onTextureAtlasStitched((TextureAtlas) (Object) this);
	}
}
