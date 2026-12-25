package presenciumfork;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

final class Config {
    private static final Path FILE = Path.of("config", "presencium-fork.properties");

    static volatile boolean rpcEnabled = true;
    static volatile boolean showServerIp = false;

    private Config() {}

    static void load() {
        if (Files.notExists(FILE)) {
            save();
            return;
        }
        Properties props = new Properties();
        try (Reader reader = Files.newBufferedReader(FILE)) {
            props.load(reader);
        } catch (IOException | IllegalArgumentException e) {
            PresenciumFork.LOGGER.warn("Could not read config, using defaults", e);
        }
        rpcEnabled = Boolean.parseBoolean(props.getProperty("rpc_switcher", "true"));
        showServerIp = Boolean.parseBoolean(props.getProperty("show_server_ip", "false"));
    }

    static void save() {
        Properties props = new Properties();
        props.setProperty("rpc_switcher", String.valueOf(rpcEnabled));
        props.setProperty("show_server_ip", String.valueOf(showServerIp));
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                props.store(writer, "Presencium-Fork");
            }
        } catch (IOException e) {
            PresenciumFork.LOGGER.warn("Could not save config", e);
        }
    }
}
