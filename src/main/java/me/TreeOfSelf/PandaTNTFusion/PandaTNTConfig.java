package me.TreeOfSelf.PandaTNTFusion;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class PandaTNTConfig {
    private static final File CONFIG_FILE = new File("./config/PandaTNTFusion.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static int MaxTNTPrimed;
    // Over MaxTNTPrimed only big blasts are cut down: a blast counts as big when its TNT was already fused,
    // or when BigBlastTNT or more primed TNT are within BigBlastRadius blocks of it
    public static int BigBlastTNT = 16;
    public static int BigBlastRadius = 16;
    // Past this every chained TNT is cut down, so many small blasts spread out can't add up without limit
    public static int HardMaxTNTPrimed;
    // Explosion work allowed per tick, counted as entities in reach of each TNT blast. Past it, the rest of the
    // TNT waits a tick, so thousands of TNT going off at once can't freeze or crash the server. Under it, nothing changes
    public static int MaxExplosionWorkPerTick = 100000;
    // Projectiles faster than this (blocks per tick) whose path crosses unloaded chunks wait while those chunks
    // load in the background, then move exactly as vanilla. Stops pearl cannons freezing the server on chunk loads
    public static double FastProjectileSpeed = 32.0;
    // A fast projectile whose path needs more unloaded chunks than this is removed instead: loading that many at once
    // (a pearl cannon fired low at hundreds of thousands of blocks per tick needs ~14k) runs the server out of memory
    public static int MaxProjectileChunkLoads = 4096;


    public static void loadOrGenerateConfig() {
        File configDir = CONFIG_FILE.getParentFile();
        if (!configDir.exists()) {
            configDir.mkdirs();
        }

        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                JsonObject json = GSON.fromJson(reader, JsonObject.class);
                if (json == null) {
                    generateConfig();
                } else if (json.has("MaxTNTPrimed")) {
                    MaxTNTPrimed = json.get("MaxTNTPrimed").getAsInt();
                    if (json.has("BigBlastTNT")) BigBlastTNT = json.get("BigBlastTNT").getAsInt();
                    if (json.has("BigBlastRadius")) BigBlastRadius = json.get("BigBlastRadius").getAsInt();
                    if (json.has("HardMaxTNTPrimed")) HardMaxTNTPrimed = json.get("HardMaxTNTPrimed").getAsInt();
                    if (json.has("MaxExplosionWorkPerTick")) MaxExplosionWorkPerTick = json.get("MaxExplosionWorkPerTick").getAsInt();
                    if (json.has("FastProjectileSpeed")) FastProjectileSpeed = json.get("FastProjectileSpeed").getAsDouble();
                    if (json.has("MaxProjectileChunkLoads")) MaxProjectileChunkLoads = json.get("MaxProjectileChunkLoads").getAsInt();
                    if (!json.has("BigBlastTNT") || !json.has("BigBlastRadius") || !json.has("HardMaxTNTPrimed")
                            || !json.has("MaxExplosionWorkPerTick") || !json.has("FastProjectileSpeed")
                            || !json.has("MaxProjectileChunkLoads")) {
                        generateConfig();
                    }
                } else if (json.has("MaxTNNTPrimed")) {
                    MaxTNTPrimed = json.get("MaxTNNTPrimed").getAsInt();
                    generateConfig();
                } else {
                    generateConfig();
                }
            } catch (IOException | JsonSyntaxException | NumberFormatException e) {
                generateConfig();
            }
        } else {
            generateConfig();
        }
    }

    private static void generateConfig() {
        JsonObject json = new JsonObject();
        json.addProperty("MaxTNTPrimed", MaxTNTPrimed > 0 ? MaxTNTPrimed : 100);
        if (MaxTNTPrimed <= 0) {
            MaxTNTPrimed = 100;
        }
        if (HardMaxTNTPrimed <= 0) {
            HardMaxTNTPrimed = MaxTNTPrimed * 2;
        }
        json.addProperty("BigBlastTNT", BigBlastTNT);
        json.addProperty("BigBlastRadius", BigBlastRadius);
        json.addProperty("HardMaxTNTPrimed", HardMaxTNTPrimed);
        json.addProperty("MaxExplosionWorkPerTick", MaxExplosionWorkPerTick);
        json.addProperty("FastProjectileSpeed", FastProjectileSpeed);
        json.addProperty("MaxProjectileChunkLoads", MaxProjectileChunkLoads);

        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(json, writer);
        } catch (IOException ignored) {
        }
    }
}