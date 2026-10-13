package logisticspipes.platform.fabric;

import java.util.UUID;
import javax.annotation.Nonnull;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

import net.fabricmc.fabric.api.entity.FakePlayer;

import com.mojang.authlib.GameProfile;

@SuppressWarnings("EntityConstructor")
public class FabricFakePlayer extends FakePlayer {

	public static GameProfile LPPLAYER = new GameProfile(UUID.fromString("e7d8e347-3828-4f39-b76f-ea519857c004"), "[LogisticsPipes]");

	public String myName = "[LogisticsPipes]";

	public FabricFakePlayer(ServerLevel world) {
		super(world, LPPLAYER);
		this.setPos(0, 0, 0);
	}

	@Nonnull
	@Override
	public Component getDisplayName() {
		return Component.literal(myName == null ? LPPLAYER.getName() : myName);
	}

	@Override
	public void tick() { }
}
