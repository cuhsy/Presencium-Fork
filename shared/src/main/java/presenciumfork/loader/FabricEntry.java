package presenciumfork.loader;

import net.fabricmc.api.ClientModInitializer;
import presenciumfork.PresenciumFork;

public class FabricEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        PresenciumFork.start();
    }
}
