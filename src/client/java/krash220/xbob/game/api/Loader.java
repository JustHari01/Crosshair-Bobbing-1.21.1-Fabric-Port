package krash220.xbob.game.api;

import net.fabricmc.loader.api.FabricLoader;

public class Loader {

    public static String getPlatform() {
        return "Fabric";
    }

    public static String getVersion() {
        return FabricLoader.getInstance().getModContainer("fabricloader")
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
    }

    public static boolean isClient() {
        return true;
    }
}
