package dev.godmoder.combatvisuals;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    public static boolean hitboxes = true;
    public static boolean saturation = true;
    public static boolean playersOnly = false;
    public static double maxDistance = 24.0;
    public static float lineWidth = 2.5F;
    public static int normalColor = 0xFFFFFFFF;
    public static int reachColor = 0xFFFF3333;
    public static int hurtColor = 0xFFFFAA00;

    public static boolean useTeamColors = true;
    /** Player names are stored in lower case. */
    public static final Map<String, Integer> playerColors = new TreeMap<>();
    public static final Map<String, Integer> teamColors = new TreeMap<>();

    private Config() {
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("combatvisuals.properties");
    }

    public static void load() {
        Properties p = new Properties();
        if (Files.exists(file())) {
            try (Reader reader = Files.newBufferedReader(file())) {
                p.load(reader);
                hitboxes = Boolean.parseBoolean(p.getProperty("hitboxes", "true"));
                saturation = Boolean.parseBoolean(p.getProperty("saturation", "true"));
                playersOnly = Boolean.parseBoolean(p.getProperty("playersOnly", "false"));
                maxDistance = Double.parseDouble(p.getProperty("maxDistance", "24"));
                lineWidth = Float.parseFloat(p.getProperty("lineWidth", "2.5"));
                normalColor = color(p, "normalColor", normalColor);
                reachColor = color(p, "reachColor", reachColor);
                hurtColor = color(p, "hurtColor", hurtColor);
                useTeamColors = Boolean.parseBoolean(p.getProperty("useTeamColors", "true"));
                for (String key : p.stringPropertyNames()) {
                    if (key.startsWith("player.")) {
                        playerColors.put(key.substring(7), color(p, key, normalColor));
                    } else if (key.startsWith("team.")) {
                        teamColors.put(key.substring(5), color(p, key, normalColor));
                    }
                }
            } catch (IOException | IllegalArgumentException e) {
                System.err.println("[combatvisuals] Bad config, not overwriting it: " + e);
                return;
            }
        }
        save();
    }

    /** Colors are ARGB hex, for example FFFF3333. */
    private static int color(Properties p, String key, int fallback) {
        String value = p.getProperty(key);
        return value == null ? fallback : Integer.parseUnsignedInt(value.trim(), 16);
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("hitboxes", Boolean.toString(hitboxes));
        p.setProperty("saturation", Boolean.toString(saturation));
        p.setProperty("playersOnly", Boolean.toString(playersOnly));
        p.setProperty("maxDistance", Double.toString(maxDistance));
        p.setProperty("lineWidth", Float.toString(lineWidth));
        p.setProperty("normalColor", String.format("%08X", normalColor));
        p.setProperty("reachColor", String.format("%08X", reachColor));
        p.setProperty("hurtColor", String.format("%08X", hurtColor));
        p.setProperty("useTeamColors", Boolean.toString(useTeamColors));
        playerColors.forEach((name, c) -> p.setProperty("player." + name, String.format("%08X", c)));
        teamColors.forEach((name, c) -> p.setProperty("team." + name, String.format("%08X", c)));
        try (Writer writer = Files.newBufferedWriter(file())) {
            p.store(writer, "Combat Visuals. Colors are ARGB hex.");
        } catch (IOException e) {
            System.err.println("[combatvisuals] Could not save config: " + e);
        }
    }
}
