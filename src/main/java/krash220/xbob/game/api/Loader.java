package krash220.xbob.game.api;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.fabricmc.api.EnvType;

public class Loader {

    public static String getPlatform() {
        return "Fabric";
    }

    public static String getVersion() {
        return SharedConstants.getGameVersion().getName();
    }

    public static boolean isClient() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
    }
}
