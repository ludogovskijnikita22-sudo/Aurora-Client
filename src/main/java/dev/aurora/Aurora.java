package dev.aurora;

import dev.aurora.account.AccountManager;
import dev.aurora.config.ConfigManager;
import dev.aurora.event.EventBus;
import dev.aurora.module.ModuleManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.lwjgl.glfw.GLFW;

@Mod(Aurora.ID)
public class Aurora {
    public static final String ID = "aurora";
    public static final String NAME = "Aurora";
    public static final EventBus BUS = new EventBus();
    public static ModuleManager modules;
    public static ConfigManager config;
    public static AccountManager accounts;
    public static KeyBinding guiKey;

    public Aurora() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            FMLJavaModLoadingContext.get().getModEventBus().addListener(this::setup);
        }
    }

    private void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            guiKey = new KeyBinding("key.aurora.clickgui", GLFW.GLFW_KEY_RIGHT_SHIFT, "key.categories.aurora");
            ClientRegistry.registerKeyBinding(guiKey);
            modules = new ModuleManager();
            accounts = new AccountManager();
            config = new ConfigManager();
            config.load();
            MinecraftForge.EVENT_BUS.register(new ForgeBridge());
        });
    }
}
