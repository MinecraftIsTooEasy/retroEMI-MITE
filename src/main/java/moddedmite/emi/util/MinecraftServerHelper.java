package moddedmite.emi.util;

import net.fabricmc.api.EnvType;
import net.xiaoyu233.fml.FishLoader;

public final class MinecraftServerHelper {
    private MinecraftServerHelper() {}

    public static boolean isServer() {
        return FishLoader.getEnvironmentType() == EnvType.SERVER;
    }
}
