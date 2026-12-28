package mmroles;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class Config {
    public boolean hud = true;
    public boolean showRoles = true;
    public boolean readServerMessages = false;
    public Map<Role, Integer> colors = new EnumMap<>(Role.class);
    /** Regex: group 1 = player name. Keep the ^ so player chat cannot fake a role. */
    public Map<Role, String> patterns = new LinkedHashMap<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mmroles.json");

    private void fillDefaults() {
        for (Role r : Role.values()) colors.putIfAbsent(r, r.defaultColor);
        patterns.putIfAbsent(Role.MURDERER, "^\\s*(?:Murderer|Morderca):\\s*([A-Za-z0-9_]{3,16})");
        patterns.putIfAbsent(Role.DETECTIVE, "^\\s*(?:Detective|Detektyw):\\s*([A-Za-z0-9_]{3,16})");
    }

    public static Config load() {
        Config c = null;
        try {
            if (Files.exists(FILE)) c = GSON.fromJson(Files.readString(FILE), Config.class);
        } catch (IOException | RuntimeException e) {
            System.err.println("[mmroles] Bad config, using defaults: " + e.getMessage());
            c = new Config();
            c.fillDefaults();
            return c; // do not overwrite the user's broken file
        }
        if (c == null) c = new Config();
        c.fillDefaults();
        c.save();
        return c;
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            System.err.println("[mmroles] Cannot save config: " + e.getMessage());
        }
    }
}
