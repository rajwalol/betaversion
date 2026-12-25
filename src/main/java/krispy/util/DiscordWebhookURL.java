package krispy.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import krispy.util.Title;

public class DiscordWebhookURL {
    private final String webhookUrl;
    private String content;
    private String username;
    private String avatarUrl;
    private boolean tts;
    private final List<Title> embeds = new ArrayList<Title>();

    public DiscordWebhookURL(String string) {
        this.webhookUrl = string;
    }

    public void a(String string) {
        this.content = string;
    }

    public void b(String string) {
        this.username = string;
    }

    public void c(String string) {
        this.avatarUrl = string;
    }

    public void a(boolean bl) {
        this.tts = bl;
    }

    public void addEmbed(Title title) {
        this.embeds.add(title);
    }

    public void execute() throws IOException {
        Object object2;
        if (this.webhookUrl == null || this.webhookUrl.isBlank()) {
            throw new IllegalArgumentException("Discord webhook URL is empty");
        }
        if (this.content == null && this.embeds.isEmpty()) {
            throw new IllegalArgumentException("Set content or add at least one embed");
        }
        JsonObject jsonObject = new JsonObject();
        if (this.content != null) {
            jsonObject.addProperty("content", this.content);
        }
        if (this.username != null) {
            jsonObject.addProperty("username", this.username);
        }
        if (this.avatarUrl != null) {
            jsonObject.addProperty("avatar_url", this.avatarUrl);
        }
        jsonObject.addProperty("tts", this.tts);
        if (!this.embeds.isEmpty()) {
            object2 = new JsonArray();
            for (Title object3 : this.embeds) {
                ((JsonArray)object2).add(object3.toJson());
            }
            jsonObject.add("embeds", (JsonElement)object2);
        }
        object2 = (HttpURLConnection)URI.create(this.webhookUrl).toURL().openConnection();
        ((HttpURLConnection)object2).setRequestMethod("POST");
        ((URLConnection)object2).setRequestProperty("Content-Type", "application/json; charset=utf-8");
        ((URLConnection)object2).setRequestProperty("User-Agent", "Krispy/1.0");
        ((URLConnection)object2).setConnectTimeout(10000);
        ((URLConnection)object2).setReadTimeout(10000);
        ((URLConnection)object2).setDoOutput(true);
        Object object4 = jsonObject.toString().getBytes(StandardCharsets.UTF_8);
        ((HttpURLConnection)object2).setFixedLengthStreamingMode(((byte[])object4).length);
        try (OutputStream n = ((URLConnection)object2).getOutputStream();){
            n.write((byte[])object4);
        }
        int n = ((HttpURLConnection)object2).getResponseCode();
        if (n < 200 || n >= 300) {
            String inputStream = DiscordWebhookURL.readResponse(((HttpURLConnection)object2).getErrorStream());
            ((HttpURLConnection)object2).disconnect();
            throw new IOException("Discord webhook returned HTTP " + n + (String)(inputStream.isBlank() ? "" : ": " + inputStream));
        }
        try (InputStream inputStream = ((URLConnection)object2).getInputStream();){
            if (inputStream == null) return;
            inputStream.transferTo(OutputStream.nullOutputStream());
            return;
        }
        finally {
            ((HttpURLConnection)object2).disconnect();
        }
    }

    private static String readResponse(InputStream inputStream) throws IOException {
        if (inputStream == null) {
            return "";
        }
        try (InputStream inputStream2 = inputStream;){
            String string = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            return string;
        }
    }
}
