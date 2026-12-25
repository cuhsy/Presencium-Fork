package presenciumfork;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.Closeable;
import java.io.EOFException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.ByteChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/** A tiny client for Discord's local connection. Every message is: type, length, JSON text. */
final class DiscordIpc implements Closeable {
    private static final int HANDSHAKE = 0;
    private static final int FRAME = 1;
    private static final int CLOSE = 2;
    private static final int PING = 3;
    private static final int PONG = 4;
    private static final int MAX_LENGTH = 1024 * 1024;

    private final ByteChannel channel;

    DiscordIpc(String clientId) throws IOException {
        channel = open();
        try {
            JsonObject hello = new JsonObject();
            hello.addProperty("v", 1);
            hello.addProperty("client_id", clientId);
            write(HANDSHAKE, hello.toString());
            read(); // Discord answers "READY", or closes if the ID is wrong
        } catch (IOException | RuntimeException e) {
            close();
            throw e;
        }
    }

    void setActivity(JsonObject activity) throws IOException {
        JsonObject args = new JsonObject();
        args.addProperty("pid", ProcessHandle.current().pid());
        args.add("activity", activity);

        JsonObject command = new JsonObject();
        command.addProperty("cmd", "SET_ACTIVITY");
        command.add("args", args);
        command.addProperty("nonce", UUID.randomUUID().toString());

        write(FRAME, command.toString());
        read();
    }

    private JsonObject read() throws IOException {
        while (true) {
            ByteBuffer header = readFully(8);
            int type = header.getInt();
            int length = header.getInt();
            if (length < 0 || length > MAX_LENGTH) throw new IOException("Bad message length: " + length);
            String text = StandardCharsets.UTF_8.decode(readFully(length)).toString();

            if (type == PING) {
                write(PONG, text);
                continue;
            }
            if (type == CLOSE) throw new DiscordException(text);

            JsonObject reply = JsonParser.parseString(text).getAsJsonObject();
            if (reply.has("evt") && !reply.get("evt").isJsonNull() && reply.get("evt").getAsString().equals("ERROR")) {
                throw new DiscordException(text);
            }
            return reply;
        }
    }

    private ByteBuffer readFully(int length) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(length).order(ByteOrder.LITTLE_ENDIAN);
        while (buffer.hasRemaining()) {
            if (channel.read(buffer) < 0) throw new EOFException("Discord was closed");
        }
        return buffer.flip();
    }

    private void write(int type, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.allocate(8 + bytes.length).order(ByteOrder.LITTLE_ENDIAN);
        buffer.putInt(type).putInt(bytes.length).put(bytes).flip();
        while (buffer.hasRemaining()) channel.write(buffer);
    }

    private static ByteChannel open() throws IOException {
        boolean windows = System.getProperty("os.name").startsWith("Windows");
        for (int i = 0; i < 10; i++) {
            try {
                if (windows) return new RandomAccessFile("\\\\.\\pipe\\discord-ipc-" + i, "rw").getChannel();
                for (String folder : new String[]{"", "app/com.discordapp.Discord", "snap.discord"}) {
                    Path socket = socketFolder().resolve(folder).resolve("discord-ipc-" + i);
                    if (Files.exists(socket)) return SocketChannel.open(UnixDomainSocketAddress.of(socket));
                }
            } catch (IOException ignored) {
                // nothing is listening here: try the next number
            }
        }
        throw new IOException("Discord is not running");
    }

    private static Path socketFolder() {
        for (String name : new String[]{"XDG_RUNTIME_DIR", "TMPDIR", "TMP", "TEMP"}) {
            String value = System.getenv(name);
            if (value != null) return Path.of(value);
        }
        return Path.of("/tmp");
    }

    @Override
    public void close() throws IOException {
        channel.close();
    }

    /** Discord is open, but it refused what we sent. */
    @SuppressWarnings("serial")
    static final class DiscordException extends IOException {
        DiscordException(String message) {
            super(message);
        }
    }
}
