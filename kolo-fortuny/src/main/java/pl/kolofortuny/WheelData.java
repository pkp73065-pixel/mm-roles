package pl.kolofortuny;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Dane zapisywane w config/kolofortuny.json */
public class WheelData {
    private static final Logger LOG = LoggerFactory.getLogger("kolofortuny");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public List<String> entries = new ArrayList<>();
    public double volume = 0.8;
    public boolean soundEnabled = true;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("kolofortuny.json");
    }

    public static WheelData load() {
        Path path = file();
        if (!Files.exists(path)) return new WheelData();
        try {
            WheelData d = GSON.fromJson(Files.readString(path, StandardCharsets.UTF_8), WheelData.class);
            if (d == null) return new WheelData();
            if (d.entries == null) d.entries = new ArrayList<>();
            d.entries.removeIf(Objects::isNull);
            d.volume = Math.max(0, Math.min(1, d.volume));
            return d;
        } catch (Exception e) {
            LOG.error("Uszkodzony plik konfiguracji, robie kopie .bak", e);
            try {
                Files.copy(path, path.resolveSibling("kolofortuny.json.bak"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ex) {
                LOG.error("Nie udalo sie zrobic kopii", ex);
            }
            return new WheelData();
        }
    }

    public void save() {
        try {
            Path path = file();
            Path tmp = path.resolveSibling("kolofortuny.json.tmp");
            Files.createDirectories(path.getParent());
            Files.writeString(tmp, GSON.toJson(this), StandardCharsets.UTF_8);
            Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            LOG.error("Nie udalo sie zapisac listy", e);
        }
    }
}
