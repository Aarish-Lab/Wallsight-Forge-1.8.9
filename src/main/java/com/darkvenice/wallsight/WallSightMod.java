package com.darkvenice.wallsight;

import com.darkvenice.wallsight.config.WallSightConfig;
import com.darkvenice.wallsight.gui.WallSightGui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = WallSightMod.MODID, name = "WallsSight-1.8.9-v1.0", version = "1.0.0",
     clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class WallSightMod {
    public static final String MODID = "wallsight";
    private static KeyBinding openMenu;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        WallSightConfig.load();
        openMenu = new KeyBinding("key.wallsight.menu", Keyboard.KEY_RSHIFT, "key.categories.wallsight");
        ClientRegistry.registerKeyBinding(openMenu);
        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new WallSightRenderer());
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (openMenu != null && openMenu.isPressed()) {
            Minecraft.getMinecraft().displayGuiScreen(new WallSightGui());
        }
    }

    @SubscribeEvent
    public void onWorldRender(RenderWorldLastEvent event) {
        // Renderer is registered independently to keep this mod entrypoint small.
    }
}
