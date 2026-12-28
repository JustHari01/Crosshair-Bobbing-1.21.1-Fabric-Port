package krash220.xbob.platform;

import net.fabricmc.api.ClientModInitializer;
import krash220.xbob.MainMod;

public final class FabricLoader implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        new MainMod();
    }
}
