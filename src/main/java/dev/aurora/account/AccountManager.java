package dev.aurora.account;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Session;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import org.apache.logging.log4j.LogManager;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Офлайн-ники (только для одиночной игры и серверов с online-mode=false). */
public class AccountManager {
    public final List<String> names = new ArrayList<>();
    private final Session original = Minecraft.getInstance().getUser();
    private String current = "";

    public String currentName() { return Minecraft.getInstance().getUser().getName(); }
    public static boolean isValid(String name) { return name.matches("[A-Za-z0-9_]{3,16}"); }

    public void use(String name) {
        UUID id = UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
        if (setSession(new Session(name, id.toString().replace("-", ""), "0", "legacy"))) current = name;
    }

    public void useOriginal() {
        if (setSession(original)) current = "";
    }

    private boolean setSession(Session session) {
        try {
            // field_71449_j: SRG-имя Minecraft.user
            ObfuscationReflectionHelper.findField(Minecraft.class, "field_71449_j")
                    .set(Minecraft.getInstance(), session);
            return true;
        } catch (Exception ex) {
            LogManager.getLogger().error("Aurora: не удалось сменить ник", ex);
            return false;
        }
    }

    public JsonObject save() {
        JsonObject o = new JsonObject();
        JsonArray a = new JsonArray();
        names.forEach(a::add);
        o.add("names", a);
        o.addProperty("current", current);
        return o;
    }

    public void load(JsonObject o) {
        names.clear();
        if (o.has("names")) for (JsonElement e : o.getAsJsonArray("names")) names.add(e.getAsString());
        if (o.has("current") && isValid(o.get("current").getAsString())) use(o.get("current").getAsString());
    }
}
