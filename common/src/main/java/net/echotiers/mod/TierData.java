package net.echotiers.mod;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * Holds player tiers. Format of tiers.json:
 * { "players": { "Name": { "crystal": "HT1", "sword": "LT2", ... } } }
 */
public final class TierData {
    public static final List<String> MODES =
            List.of("crystal", "uhc", "pot", "nethop", "diasmp", "sword", "axe", "mace", "spear", "cart");
    private static final Map<String, Integer> POINTS = Map.of(
            "HT1", 20, "LT1", 16, "HT2", 12, "LT2", 9, "HT3", 6, "LT3", 4, "HT4", 3, "LT4", 2, "HT5", 1, "LT5", 1);
    private static final Pattern TIER = Pattern.compile("^(HT|LT)[1-5]$");

    /** lower-case player name -> (mode -> tier) */
    private static volatile Map<String, Map<String, String>> players = Map.of();
    private static volatile boolean started;

    private TierData() {}

    /** Tier text to show for this player ("HT1"), or null when the player is unranked. */
    public static String tierFor(String playerName) {
        if (playerName == null) return null;
        Map<String, String> t = players.get(playerName.toLowerCase(Locale.ROOT));
        if (t == null) return null;
        String mode = TierConfig.get().gamemode;
        if (!"best".equals(mode)) return t.get(mode);
        String best = null;
        for (String v : t.values()) {
            if (best == null || POINTS.get(v) > POINTS.get(best)) best = v;
        }
        return best;
    }

    public static void loadBundled() {
        try (InputStream in = TierData.class.getResourceAsStream("/echotiers_tiers.json")) {
            if (in == null) return;
            parse(JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)));
        } catch (Exception e) {
            EchoTiersCore.LOGGER.warn("Could not read bundled tiers: {}", e.toString());
        }
    }

    public static synchronized void startRefresh() {
        if (started || TierConfig.get().apiUrl.isBlank()) return;
        started = true;
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
        ScheduledExecutorService ex = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread th = new Thread(r, "EchoTiers-refresh");
            th.setDaemon(true);
            return th;
        });
        ex.scheduleWithFixedDelay(() -> {
            try {
                HttpRequest req = HttpRequest.newBuilder(URI.create(TierConfig.get().apiUrl))
                        .timeout(Duration.ofSeconds(10)).GET().build();
                HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
                if (res.statusCode() == 200) parse(JsonParser.parseString(res.body()));
                else EchoTiersCore.LOGGER.warn("tiers.json request returned HTTP {}", res.statusCode());
            } catch (Exception e) {
                EchoTiersCore.LOGGER.warn("Could not refresh tiers: {}", e.toString());
            }
        }, 0, Math.max(1, TierConfig.get().refreshMinutes), TimeUnit.MINUTES);
    }

    private static void parse(JsonElement root) {
        Map<String, Map<String, String>> out = new HashMap<>();
        JsonObject all = root.getAsJsonObject().getAsJsonObject("players");
        for (Map.Entry<String, JsonElement> p : all.entrySet()) {
            Map<String, String> tiers = new HashMap<>();
            for (Map.Entry<String, JsonElement> m : p.getValue().getAsJsonObject().entrySet()) {
                if (!m.getValue().isJsonPrimitive()) continue;
                String v = m.getValue().getAsString().toUpperCase(Locale.ROOT);
                if (TIER.matcher(v).matches()) tiers.put(m.getKey().toLowerCase(Locale.ROOT), v);
            }
            if (!tiers.isEmpty()) out.put(p.getKey().toLowerCase(Locale.ROOT), Map.copyOf(tiers));
        }
        players = Map.copyOf(out);
    }
}
