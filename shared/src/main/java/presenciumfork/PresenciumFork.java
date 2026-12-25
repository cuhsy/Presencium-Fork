package presenciumfork;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/** The part that is the same on every loader. */
public final class PresenciumFork {
    static final Logger LOGGER = LoggerFactory.getLogger("Presencium-Fork");
    private static final DiscordPresence PRESENCE = new DiscordPresence();

    private PresenciumFork() {}

    public static void start() {
        Config.load();
        Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "Presencium-Fork");
            thread.setDaemon(true); // lets the game close normally
            return thread;
        }).scheduleWithFixedDelay(PresenciumFork::tick, 5, 5, TimeUnit.SECONDS);
    }

    private static void tick() {
        try {
            if (!Config.rpcEnabled) {
                PRESENCE.disconnect();
                return;
            }
            String state = currentState();
            if (state != null) PRESENCE.update(state);
        } catch (Exception | LinkageError e) {
            LOGGER.warn("Could not update the Discord status", e);
        }
    }

    /** Returns null while the game is still loading. */
    private static String currentState() {
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.options == null) return null;

        if (client.hasSingleplayerServer()) return Lang.get("single_state");

        ServerData server = client.getCurrentServer();
        if (server == null) return Lang.get("main_state");
        if (server.isRealm()) return Lang.get("realm_state");
        if (Config.showServerIp) return Lang.get("multi_state") + ": " + server.ip;
        return Lang.get("multi_state");
    }
}
