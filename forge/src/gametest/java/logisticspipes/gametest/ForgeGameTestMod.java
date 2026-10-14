package logisticspipes.gametest;

import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod("logisticspipes_gametest")
public final class ForgeGameTestMod {

	public ForgeGameTestMod() {
		MinecraftForge.EVENT_BUS.addGenericListener(BlockEntity.class, ForgeTestTanks::attach);
		if (FMLEnvironment.dist.isClient()) {
			ForgeClientChecks.register(FMLJavaModLoadingContext.get().getModEventBus());
		}
	}
}
