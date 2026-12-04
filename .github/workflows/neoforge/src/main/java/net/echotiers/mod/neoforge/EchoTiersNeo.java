package net.echotiers.mod.neoforge;

import net.echotiers.mod.EchoTiersCore;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

@Mod(value = EchoTiersCore.MOD_ID, dist = Dist.CLIENT)
public final class EchoTiersNeo {
    public EchoTiersNeo() {
        EchoTiersCore.init(FMLPaths.CONFIGDIR.get());
    }
}
