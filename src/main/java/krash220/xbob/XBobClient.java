package krash220.xbob;

import net.fabricmc.api.ClientModInitializer;

public final class XBobClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        new MainMod();
    }
}
