package studio.pose;

import com.google.gson.Gson;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class StudioConfig {
    public int maxStudioActors=8, maxStudioProps=25;
    private static StudioConfig settings=new StudioConfig();
    public static final int MAX_BATCH=40;
    public static void load() {
        var file=FabricLoader.getInstance().getConfigDir().resolve("posestudio.json");
        try {if(Files.exists(file))settings=new Gson().fromJson(Files.readString(file),StudioConfig.class);}
        catch(IOException e){throw new UncheckedIOException(e);}
    }
    public static int maxActors(){return Math.clamp(settings.maxStudioActors,5,10);}
    public static int maxProps(){return Math.clamp(settings.maxStudioProps,20,30);}
    public static boolean prop(Entity entity){return !(entity instanceof LivingEntity);}
}
