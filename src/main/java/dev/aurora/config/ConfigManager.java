package dev.aurora.config;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.aurora.Aurora;
import dev.aurora.hud.HudModule;
import dev.aurora.module.Module;
import dev.aurora.module.Setting;
import net.minecraft.client.Minecraft;
import org.apache.logging.log4j.LogManager;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class ConfigManager {
    private final Path file = Minecraft.getInstance().gameDirectory.toPath().resolve("config/aurora.json");

    public void load() {
        if (!Files.exists(file)) return;
        try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            JsonObject root = new JsonParser().parse(r).getAsJsonObject();
            JsonObject mods = root.getAsJsonObject("modules");
            for (Module m : Aurora.modules.all) {
                if (mods == null || !mods.has(m.name)) continue;
                JsonObject o = mods.getAsJsonObject(m.name);
                if (o.has("enabled")) m.setEnabled(o.get("enabled").getAsBoolean());
                for (Setting s : m.settings) if (o.has(s.name)) s.load(o.get(s.name));
                if (m instanceof HudModule && o.has("x") && o.has("y")) {
                    ((HudModule) m).x = o.get("x").getAsFloat();
                    ((HudModule) m).y = o.get("y").getAsFloat();
                }
            }
            if (root.has("accounts")) Aurora.accounts.load(root.getAsJsonObject("accounts"));
        } catch (Exception ex) {
            LogManager.getLogger().error("Aurora: конфиг повреждён, используются значения по умолчанию", ex);
        }
    }

    public void save() {
        JsonObject root = new JsonObject();
        JsonObject mods = new JsonObject();
        for (Module m : Aurora.modules.all) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.isEnabled());
            for (Setting s : m.settings) o.add(s.name, s.save());
            if (m instanceof HudModule) {
                o.addProperty("x", ((HudModule) m).x);
                o.addProperty("y", ((HudModule) m).y);
            }
            mods.add(m.name, o);
        }
        root.add("modules", mods);
        root.add("accounts", Aurora.accounts.save());
        try {
            Files.createDirectories(file.getParent());
            Path tmp = file.resolveSibling("aurora.json.tmp");
            Files.write(tmp, new GsonBuilder().setPrettyPrinting().create()
                    .toJson(root).getBytes(StandardCharsets.UTF_8));
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception ex) {
            LogManager.getLogger().error("Aurora: не удалось сохранить конфиг", ex);
        }
    }
}
