package logisticspipes.platform.forge;

import java.util.UUID;
import javax.annotation.Nonnull;

import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.stats.Stat;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;

import com.mojang.authlib.GameProfile;

@SuppressWarnings("EntityConstructor")
public class ForgeFakePlayer extends ServerPlayer {

	public static GameProfile LPPLAYER = new GameProfile(UUID.fromString("e7d8e347-3828-4f39-b76f-ea519857c004"), "[LogisticsPipes]");

	public String myName = "[LogisticsPipes]";

	public ForgeFakePlayer(ServerLevel world) {
		super(world.getServer(), world, LPPLAYER, ClientInformation.createDefault());
		this.connection = new NetHandler(this);
		this.setPos(0, 0, 0);
	}

	@Nonnull
	@Override
	public Component getDisplayName() {
		return Component.literal(myName);
	}

	@Override
	public void tick() { }

	@Override
	public void displayClientMessage(Component message, boolean actionBar) { }

	@Override
	public void awardStat(Stat<?> stat, int amount) { }

	@Override
	public boolean isInvulnerableTo(net.minecraft.server.level.ServerLevel level, DamageSource source) {
		return true;
	}

	@Override
	public boolean canHarmPlayer(Player player) {
		return false;
	}

	@Override
	public void die(DamageSource source) { }

	@Override
	public void updateOptions(ClientInformation information) { }

	private static final class NetHandler extends ServerGamePacketListenerImpl {

		NetHandler(ServerPlayer player) {
			super(player.getServer(), new Connection(PacketFlow.SERVERBOUND), player, CommonListenerCookie.createInitial(player.getGameProfile(), false));
		}

		@Override
		public void tick() { }

		@Override
		public void resetPosition() { }

		@Override
		public void disconnect(Component message) { }

		@Override
		public void send(Packet<?> packet) { }

		@Override
		public void send(Packet<?> packet, PacketSendListener listener) { }
	}
}
