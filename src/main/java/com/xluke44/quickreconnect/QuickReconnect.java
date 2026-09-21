package com.xluke44.quickreconnect;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

@Mod(modid = QuickReconnect.MOD_ID, name = QuickReconnect.NAME, version = QuickReconnect.VERSION, clientSideOnly = true, acceptedMinecraftVersions = "[1.12.2]")
public class QuickReconnect {
    public static final String MOD_ID = "quickreconnect";
    public static final String NAME = "Quick Reconnect";
    public static final String VERSION = "1.0.0";

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        if (event.getSide().isClient()) {
            MinecraftForge.EVENT_BUS.register(new ClientHandler());
        }
    }
}
