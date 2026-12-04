package net.echotiers.mod.fabric;

import net.echotiers.mod.EchoTiersCore;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class EchoTiersFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EchoTiersCore.init(FabricLoader.getInstance().getConfigDir());
    }
}
