package net.echotiers.mod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** config/echotiers.json */
public final class TierConfig {
    /** URL of a tiers.json (see README). Empty = only use the bundled snapshot. */
    public String apiUrl = "";
    /** "best" or one of: crystal, uhc, pot, nethop, diasmp, sword, axe, mace, spear, cart */
    public String gamemode = "best";
    public boolean showAboveHead = true;
    public boolean showInTabList = true;
    public int refreshMinutes = 30;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static volatile TierConfig instance = new TierConfig();

    public static TierConfig get() { return instance; }

    public static void load(Path dir) {
        Path file = dir.resolve("echotiers.json");
        try {
            if (Files.exists(file)) {
                TierConfig c = GSON.fromJson(Files.readString(file), TierConfig.class);
                if (c != null) instance = c;
            }
            TierConfig c = instance;
            if (c.apiUrl == null) c.apiUrl = "";
            if (c.gamemode == null || c.gamemode.isBlank()) c.gamemode = "best";
            c.gamemode = c.gamemode.toLowerCase();
            if (c.refreshMinutes < 1) c.refreshMinutes = 1;
            Files.createDirectories(dir);
            Files.writeString(file, GSON.toJson(c)); // writes defaults / fills missing keys
        } catch (IOException | RuntimeException e) {
            EchoTiersCore.LOGGER.warn("Could not read {}, using defaults: {}", file, e.toString());
        }
    }
}
