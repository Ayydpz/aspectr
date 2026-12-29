package com.example.aspect43;

import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = "aspect43", name = "Aspect 4:3", version = "1.0.0", clientSideOnly = true)
public class Aspect43Mod {
    public static final float MIN_RATIO = 0.75F;
    public static final float MAX_RATIO = 2.40F;

    private static Configuration config;
    private static Property customRatioProp;
    private static Property useNativeProp;

    public static float customRatio = 4.0F / 3.0F;
    public static boolean useNative = false;

    private static KeyBinding openGuiKey;

    public static float resolveAspect(float nativeAspect) {
        return useNative ? nativeAspect : customRatio;
    }

    public static void setCustomRatio(float ratio) {
        float clamped = Math.max(MIN_RATIO, Math.min(MAX_RATIO, ratio));
        customRatio = Math.round(clamped * 100.0F) / 100.0F;
        useNative = false;
        saveConfig();
    }

    public static void setUseNative(boolean nativeMode) {
        useNative = nativeMode;
        saveConfig();
    }

    private static void saveConfig() {
        if (config == null || customRatioProp == null || useNativeProp == null) {
            return;
        }
        customRatioProp.set((double) customRatio);
        useNativeProp.set(useNative);
        config.save();
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        File configFile = new File(event.getModConfigurationDirectory(), "aspect43.cfg");
        config = new Configuration(configFile);
        config.load();

        customRatioProp = config.get(
                Configuration.CATEGORY_GENERAL,
                "aspectRatio",
                (double) (4.0F / 3.0F),
                "Saved custom world aspect ratio (width / height)"
        );
        useNativeProp = config.get(
                Configuration.CATEGORY_GENERAL,
                "useNative",
                false,
                "Whether to use the monitor's native aspect ratio instead of aspectRatio"
        );

        float loaded = (float) customRatioProp.getDouble(4.0D / 3.0D);
        customRatio = Math.max(MIN_RATIO, Math.min(MAX_RATIO, Math.round(loaded * 100.0F) / 100.0F));
        useNative = useNativeProp.getBoolean(false);

        if (config.hasChanged()) {
            config.save();
        }
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        openGuiKey = new KeyBinding("Open Aspect Ratio Menu", Keyboard.KEY_APOSTROPHE, "Aspect 4:3");
        ClientRegistry.registerKeyBinding(openGuiKey);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen == null && openGuiKey.isPressed()) {
            mc.displayGuiScreen(new GuiAspectRatio());
        }
    }
}
