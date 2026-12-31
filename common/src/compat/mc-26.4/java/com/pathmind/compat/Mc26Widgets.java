package com.pathmind.compat;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;

/**
 * Extracts vanilla widgets on Minecraft 26.4, where they read the mouse from the graphics
 * extractor instead of taking it as arguments.
 */
public final class Mc26Widgets {
    private Mc26Widgets() {
    }

    /**
     * Pathmind passes off-screen coordinates to widgets that a popup covers, and remapped ones to
     * widgets drawn in scaled space. Neither may fall back to the real cursor position, or the
     * widget would report hover where the caller asked for none.
     */
    public static void extract(Renderable widget, GuiGraphics context, int mouseX, int mouseY) {
        if (mouseX == context.mouseX() && mouseY == context.mouseY()) {
            widget.extractRenderState(context);
        } else {
            context.extractWithoutMouse(() -> widget.extractRenderState(context));
        }
    }
}
