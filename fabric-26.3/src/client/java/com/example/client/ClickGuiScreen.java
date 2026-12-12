package com.example.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.platform.InputConstants;

/** The category browser is ready for modules to be added as they are implemented. */
public final class ClickGuiScreen extends Screen {
    private static final String[] CATEGORIES = {"Combat", "Movement", "Render", "Player", "Misc", "Settings"};
    private int selected;
    private int left, top, panelWidth, panelHeight;

    public ClickGuiScreen() { super(Component.literal("ClickGUI")); }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        panelWidth = Math.min(600, width - 20);
        panelHeight = Math.min(360, height - 20);
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;
        int sidebar = Math.min(120, panelWidth / 3);
        graphics.fill(0, 0, width, height, 0x99000000);
        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xf21c1a28);
        graphics.outline(left, top, panelWidth, panelHeight, 0xff7646ad);
        graphics.fill(left + 1, top + 1, left + sidebar, top + panelHeight - 1, 0xff201b2a);
        graphics.text(font, "✦  CLIENT", left + 14, top + 18, 0xffc47cff, false);
        int rowHeight = Math.min(34, Math.max(16, (panelHeight - 58) / CATEGORIES.length));
        for (int i = 0; i < CATEGORIES.length; i++) {
            int y = top + 50 + i * rowHeight;
            if (i == selected) {
                graphics.fill(left + 7, y, left + sidebar - 7, y + rowHeight - 4, 0xff3c2b50);
                graphics.fill(left + 7, y, left + 10, y + rowHeight - 4, 0xffa54cff);
            }
            graphics.text(font, CATEGORIES[i], left + 18, y + (rowHeight - 12) / 2, i == selected ? 0xffffffff : 0xffbdb3c9, false);
        }
        int contentX = left + sidebar + 18;
        graphics.text(font, CATEGORIES[selected].toUpperCase(java.util.Locale.ROOT), contentX, top + 20, 0xffffffff, false);
        graphics.fill(contentX, top + 38, contentX + 35, top + 40, 0xffaa4cff);
        if (panelWidth > 350) graphics.text(font, "RIGHT SHIFT  /  CLOSE", left + panelWidth - 125, top + 20, 0xffb9a9c9, false);
        int cardTop = top + 58;
        graphics.fill(contentX, cardTop, left + panelWidth - 16, cardTop + 72, 0xff292535);
        graphics.outline(contentX, cardTop, panelWidth - sidebar - 34, 72, 0xff483e55);
        graphics.text(font, "No modules yet", contentX + 14, cardTop + 15, 0xfff1ebf8, false);
        graphics.text(font, "Modules will appear here when added.", contentX + 14, cardTop + 34, 0xffa99cb6, false);
        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int sidebar = Math.min(120, panelWidth / 3);
        int rowHeight = Math.min(34, Math.max(16, (panelHeight - 58) / CATEGORIES.length));
        if (event.button() == 0 && event.x() >= left + 7 && event.x() < left + sidebar - 7) {
            int relativeY = (int) event.y() - (top + 50);
            if (relativeY >= 0 && relativeY / rowHeight < CATEGORIES.length && relativeY % rowHeight < rowHeight - 4) {
                selected = relativeY / rowHeight;
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_RSHIFT) { onClose(); return true; }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
