package studio.pose;

import net.fabricmc.api.ModInitializer;
import studio.pose.network.StudioNetwork;
import studio.pose.server.FreezeService;

public final class PoseStudio implements ModInitializer {
    public static final String ID="studiocamera";
    @Override public void onInitialize() {StudioConfig.load();StudioNetwork.register();FreezeService.register();}
}
