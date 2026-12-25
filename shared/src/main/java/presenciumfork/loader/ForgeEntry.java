package presenciumfork.loader;

import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import presenciumfork.PresenciumFork;
import presenciumfork.SettingsScreen;

@Mod("presencium_fork")
public class ForgeEntry {
    public ForgeEntry(FMLJavaModLoadingContext context) {
        context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory(parent -> new SettingsScreen(parent)));
        PresenciumFork.start();
    }
}
