package presenciumfork.loader;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import presenciumfork.PresenciumFork;
import presenciumfork.SettingsScreen;

@Mod(value = "presencium_fork", dist = Dist.CLIENT)
public class NeoForgeEntry {
    public NeoForgeEntry(ModContainer container) {
        IConfigScreenFactory screen = (mod, parent) -> new SettingsScreen(parent);
        container.registerExtensionPoint(IConfigScreenFactory.class, screen);
        PresenciumFork.start();
    }
}
