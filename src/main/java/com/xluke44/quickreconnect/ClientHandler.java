package com.xluke44.quickreconnect;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

@SideOnly(Side.CLIENT)
public class ClientHandler {
    private static final KeyBinding QUICK_RECONNECT = new KeyBinding(
            "Quick Reconnect",
            Keyboard.KEY_Q,
            "Quick Reconnect"
    );

    private boolean quickKeyWasDown;
    private boolean mouseWasDown;

    public ClientHandler() {
        ClientRegistry.registerKeyBinding(QUICK_RECONNECT);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        handleKeyboardEdge();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onGuiKeyboardInput(GuiScreenEvent.KeyboardInputEvent.Pre event) {
        if (event.getGui() instanceof GuiIngameMenu && handleKeyboardEdge()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onMouseInput(InputEvent.MouseInputEvent event) {
        handleMouseEdge();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onGuiMouseInput(GuiScreenEvent.MouseInputEvent.Pre event) {
        if (event.getGui() instanceof GuiIngameMenu && handleMouseEdge()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        boolean keyboardDown = isKeyboardBindingDown();
        boolean mouseDown = isMouseBindingDown();

        if (isPauseMenu()) {
            if (keyboardDown && !quickKeyWasDown) {
                reconnect();
            }
            if (mouseDown && !mouseWasDown) {
                reconnect();
            }
        }

        quickKeyWasDown = keyboardDown;
        mouseWasDown = mouseDown;
    }

    private boolean handleKeyboardEdge() {
        if (!isPauseMenu() || !isKeyboardBindingEvent()) {
            return false;
        }

        boolean down = Keyboard.getEventKeyState();
        if (down && !quickKeyWasDown) {

            quickKeyWasDown = true;
            return reconnect();
        } else if (!down) {
            quickKeyWasDown = false;
        }
        return false;
    }

    private boolean handleMouseEdge() {
        if (!isPauseMenu() || !isMouseBindingEvent()) {
            return false;
        }

        boolean down = Mouse.getEventButtonState();
        if (down && !mouseWasDown) {
            mouseWasDown = true;
            reconnect();
            return true;
        } else if (!down) {
            mouseWasDown = false;
        }
        return false;
    }

    private boolean isKeyboardBindingEvent() {
        int keyCode = QUICK_RECONNECT.getKeyCode();
        return keyCode >= 0 && Keyboard.getEventKey() == keyCode;
    }

    private boolean isMouseBindingEvent() {
        int keyCode = QUICK_RECONNECT.getKeyCode();
        if (keyCode > -100 || keyCode < -115) {
            return false;
        }
        return Mouse.getEventButton() == keyCode + 100;
    }

    private boolean isKeyboardBindingDown() {
        int keyCode = QUICK_RECONNECT.getKeyCode();
        return keyCode >= 0 && Keyboard.isKeyDown(keyCode);
    }

    private boolean isMouseBindingDown() {
        int keyCode = QUICK_RECONNECT.getKeyCode();
        if (keyCode > -100 || keyCode < -115) {
            return false;
        }
        return Mouse.isButtonDown(keyCode + 100);
    }

    private boolean isPauseMenu() {
        Minecraft minecraft = Minecraft.getMinecraft();
        return minecraft.currentScreen instanceof GuiIngameMenu
                && !minecraft.isSingleplayer()
                && minecraft.player != null
                && minecraft.world != null
                && minecraft.getCurrentServerData() != null;
    }

    private boolean reconnect() {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (!isPauseMenu()) {
            return false;
        }

        ServerData serverData = minecraft.getCurrentServerData();
        if (serverData == null) {
            return false;
        }

        minecraft.displayGuiScreen(new GuiConnecting(null, minecraft, serverData));
        return true;
    }
}
