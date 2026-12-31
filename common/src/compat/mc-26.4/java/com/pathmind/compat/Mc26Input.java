package com.pathmind.compat;

import com.mojang.blaze3d.platform.InputConstants;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.lwjgl.sdl.SDLMouse;

/**
 * SDL-backed input helpers for Minecraft 26.4, which dropped MouseHandler's
 * isLeftPressed/isMiddlePressed/isRightPressed state.
 */
public final class Mc26Input {
    // MouseHandler now only tracks the most recently pressed button. It also covers clicks that
    // Pathmind dispatches itself, which SDL's physical button state never sees.
    private static final Field ACTIVE_BUTTON = resolveActiveButton();

    private Mc26Input() {
    }

    public static boolean isMouseButtonPressed(Minecraft client, int buttonCode) {
        if (client == null || client.mouseHandler == null) {
            return false;
        }
        MouseButtonInfo activeButton = activeButton(client.mouseHandler);
        if (activeButton != null && activeButton.button() == buttonCode) {
            return true;
        }
        return isPhysicallyPressed(buttonCode);
    }

    private static boolean isPhysicallyPressed(int sdlButton) {
        if (sdlButton < 1 || sdlButton > Integer.SIZE) {
            return false;
        }
        // SDL_BUTTON_MASK(button) is 1 << (button - 1).
        int pressedMask = SDLMouse.SDL_GetMouseState(null, null);
        return (pressedMask & (1 << (sdlButton - 1))) != 0;
    }

    private static MouseButtonInfo activeButton(MouseHandler mouse) {
        if (ACTIVE_BUTTON == null) {
            return null;
        }
        try {
            return ACTIVE_BUTTON.get(mouse) instanceof MouseButtonInfo button ? button : null;
        } catch (IllegalAccessException ignored) {
            return null;
        }
    }

    private static Field resolveActiveButton() {
        try {
            Field field = MouseHandler.class.getDeclaredField("activeButton");
            field.setAccessible(true);
            return field;
        } catch (NoSuchFieldException | SecurityException ignored) {
            return null;
        }
    }

    public static void warpCursor(long windowHandle, double x, double y) {
        SDLMouse.SDL_WarpMouseInWindow(windowHandle, (float) x, (float) y);
    }

    public static int legacyButton(int sdlButton) {
        return switch (sdlButton) {
            case InputConstants.MOUSE_BUTTON_LEFT -> 0;
            case InputConstants.MOUSE_BUTTON_RIGHT -> 1;
            case InputConstants.MOUSE_BUTTON_MIDDLE -> 2;
            default -> Math.max(0, sdlButton - 1);
        };
    }

    public static void hideCursor() {
        SDLMouse.SDL_HideCursor();
    }

    public static void showCursor() {
        SDLMouse.SDL_ShowCursor();
    }
}
