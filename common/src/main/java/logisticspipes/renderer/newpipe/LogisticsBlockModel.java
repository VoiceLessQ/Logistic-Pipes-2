package logisticspipes.renderer.newpipe;

// TODO: rendering deferred — LogisticsBlockModel needs full rewrite for 1.20.1
// Removed: IModel, IModelState, ICustomModelLoader, ItemOverrideList, ItemCameraTransforms,
//          VertexFormat (old), IResourceManager, javax.vecmath, ModelResourceLocation (old path)

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
@Environment(EnvType.CLIENT)
public class LogisticsBlockModel {
	// TODO: rendering deferred

	public static class Loader {
		// TODO: rendering deferred — was ICustomModelLoader
	}
}
