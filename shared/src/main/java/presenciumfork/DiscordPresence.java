package presenciumfork;

import com.google.gson.JsonObject;

import java.io.IOException;

final class DiscordPresence {
    private static final String CLIENT_ID = "1586050204824641751";

    private final long startedAt = System.currentTimeMillis() / 1000;
    private DiscordIpc discord;
    private String lastProblem;

    void update(String state) {
        try {
            if (discord == null) {
                discord = new DiscordIpc(CLIENT_ID);
                PresenciumFork.LOGGER.info("Connected to Discord");
            }
            discord.setActivity(activity(state));
            lastProblem = null;
        } catch (IOException | RuntimeException e) {
            // Discord is closed, or it refused the message: try again on the next update
            disconnect();
            logOnce(e);
        }
    }

    private JsonObject activity(String state) {
        JsonObject timestamps = new JsonObject();
        timestamps.addProperty("start", startedAt);

        JsonObject assets = new JsonObject();
        assets.addProperty("large_image", "logo");
        assets.addProperty("large_text", "Presencium-Fork");

        JsonObject activity = new JsonObject();
        activity.addProperty("state", state);
        activity.add("timestamps", timestamps);
        activity.add("assets", assets);
        activity.add("party", new JsonObject()); // το Discord δείχνει την κατάσταση δίπλα στον χρόνο
        return activity;
    }

    void disconnect() {
        if (discord == null) return;
        try {
            discord.close();
        } catch (IOException e) {
            PresenciumFork.LOGGER.debug("Could not close the connection", e);
        }
        discord = null;
    }

    private void logOnce(Exception e) {
        String problem = String.valueOf(e.getMessage());
        if (problem.equals(lastProblem)) return;
        lastProblem = problem;
        PresenciumFork.LOGGER.info("No Discord status: {}", problem);
    }
}
