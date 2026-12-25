package presenciumfork;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

/** Reads our translations straight from the jar, because Fabric only loads them when Fabric API is installed. */
final class Lang {
    private static final String FALLBACK = "en_us";

    private static String loadedCode;
    private static JsonObject texts = new JsonObject();
    private static JsonObject english;

    private Lang() {}

    static synchronized String get(String key) {
        if (english == null) english = read(FALLBACK);

        String code = Minecraft.getInstance().options.languageCode;
        if (code != null && !code.equals(loadedCode)) {
            texts = read(code);
            loadedCode = code;
        }

        if (texts.has(key)) return texts.get(key).getAsString();
        if (english.has(key)) return english.get(key).getAsString();
        return key;
    }

    private static JsonObject read(String code) {
        try (InputStream in = Lang.class.getResourceAsStream("/assets/presencium/lang/" + code + ".json")) {
            if (in == null) return new JsonObject(); // we have no translation for this language
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(reader).getAsJsonObject();
            }
        } catch (IOException | RuntimeException e) {
            PresenciumFork.LOGGER.warn("Could not read the translation for " + code, e);
            return new JsonObject();
        }
    }
}
