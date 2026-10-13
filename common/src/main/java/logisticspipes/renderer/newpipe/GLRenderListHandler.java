package logisticspipes.renderer.newpipe;

import java.util.ArrayList;
import java.util.List;

// import net.minecraft.client.renderer.GLAllocation; // removed — display lists not available

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class GLRenderListHandler {

	private List<GLRenderList> collection = new ArrayList<>();
	private final Object lockCollection = new Object();

	public GLRenderList getNewRenderList() {
		GLRenderList list = new GLRenderList();
		synchronized (lockCollection) {
			collection.add(list);
		}
		return list;
	}

	@OnlyIn(Dist.CLIENT)
	@Environment(EnvType.CLIENT)
	public void tick() {
		synchronized (lockCollection) {
			List<GLRenderList> newCollection = new ArrayList<>(collection);
			collection.stream().filter(ref -> !ref.check()).forEach(ref -> {
				// GLAllocation.deleteDisplayLists removed in 1.20.1 — GL display lists not available
				newCollection.remove(ref);
			});
			if (newCollection.size() != collection.size()) {
				collection = newCollection;
			}
		}
	}
}
