package presenciumfork;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class SettingsScreen extends OptionsSubScreen {
    public SettingsScreen(Screen parent) {
        super(parent, Minecraft.getInstance().options, Component.literal("Presencium-Fork"));
    }

    @Override
    protected void addOptions() {
        this.list.addSmall(
                toggle("rpc_switcher", () -> Config.rpcEnabled, value -> Config.rpcEnabled = value),
                toggle("show_server_ip", () -> Config.showServerIp, value -> Config.showServerIp = value)
        );
    }

    // Plain buttons instead of OptionInstance, which changed between 26.1 and 26.4
    private static Button toggle(String key, BooleanSupplier current, Consumer<Boolean> save) {
        return Button.builder(label(key, current.getAsBoolean()), button -> {
            boolean value = !current.getAsBoolean();
            save.accept(value);
            button.setMessage(label(key, value));
        }).build();
    }

    private static Component label(String key, boolean value) {
        return Component.literal(Lang.get(key) + ": " + I18n.get(value ? "options.on" : "options.off"));
    }

    @Override
    public void removed() {
        Config.save();
    }
}
