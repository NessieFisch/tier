package net.echotiers.mod;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.nio.file.Path;

/** Loader-independent entry point. Both the Fabric and NeoForge entrypoints call init(). */
public final class EchoTiersCore {
    public static final String MOD_ID = "echotiers";
    public static final Logger LOGGER = LogUtils.getLogger();

    private EchoTiersCore() {}

    public static void init(Path configDir) {
        TierConfig.load(configDir);
        TierData.loadBundled();
        TierData.startRefresh();
        LOGGER.info("Echo TierTagger loaded (gamemode={}, remote={})",
                TierConfig.get().gamemode, TierConfig.get().apiUrl.isBlank() ? "off" : "on");
    }
}
