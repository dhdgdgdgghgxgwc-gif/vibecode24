package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;
import java.util.Locale;

public final class ClickGuiScreen extends Screen {
    private static final String[] CATEGORIES = {"Combat", "Movement", "Render", "Player", "Misc", "Settings"};
    private static final String[] ICONS = {"+", ">", "o", "@", "#", "*"};
    private int selected;
    private float scale, left, top;
    private static final int W = 600, H = 340, SIDEBAR = 112;
    private static final FontDescription FONT = new FontDescription.Resource(Identifier.fromNamespaceAndPath("modid", "clickgui"));
    private static final int WHITE = 0xfff6f3fa, MUTED = 0xffa99db8, PURPLE = 0xffaa50fa;

    public ClickGuiScreen() { super(Component.literal("ClickGUI")); }

    private void layout() {
        scale = Math.min(1.0f, Math.min((width - 16f) / W, (height - 16f) / H));
        scale = Math.max(0.1f, scale);
        left = (width - W * scale) / 2;
        top = (height - H * scale) / 2;
    }

    private static void rounded(GuiGraphicsExtractor g, int x, int y, int w, int h, int radius, int color) {
        int r = Math.min(radius, Math.min(w, h) / 2);
        for (int row = 0; row < h; row++) {
            int dy = row < r ? r - row - 1 : row >= h - r ? row - (h - r) : 0;
            int inset = dy == 0 ? 0 : (int) Math.ceil(r - Math.sqrt(r * r - dy * dy));
            g.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        layout();
        g.fill(0, 0, width, height, 0x99000000);
        g.pose().pushMatrix();
        g.pose().translate(left, top);
        g.pose().scale(scale, scale);
        rounded(g, 0, 0, W, H, 13, 0xff725094);
        rounded(g, 1, 1, W - 2, H - 2, 12, 0xf21d1b29);
        rounded(g, 1, 1, SIDEBAR + 8, H - 2, 12, 0xff211b2b);
        g.fill(SIDEBAR, 1, SIDEBAR + 1, H - 1, 0xff39303f);
        g.centeredText(font, styled("✦"), 56, 18, 0xffc17cff);
        g.fill(14, 40, 98, 41, 0xff3b3242);
        for (int i = 0; i < CATEGORIES.length; i++) {
            int y = 54 + i * 36;
            if (selected == i) {
                rounded(g, 8, y, 96, 29, 7, 0xff3b2b4e);
                g.fill(8, y + 6, 10, y + 23, PURPLE);
            }
            g.text(font, styled(ICONS[i]), 19, y + 10, selected == i ? 0xffdcbcff : MUTED, false);
            g.text(font, styled(CATEGORIES[i]), 34, y + 10, selected == i ? WHITE : 0xffc7bed2, false);
        }
        g.text(font, styled(CATEGORIES[selected].toUpperCase(Locale.ROOT)), 130, 20, WHITE, false);
        g.text(font, styled(subtitle()), 130, 35, MUTED, false);
        rounded(g, 130, 49, 32, 3, 1, PURPLE);
        rounded(g, 502, 16, 82, 19, 5, 0xff53356b);
        rounded(g, 503, 17, 80, 17, 4, 0xff211b2a);
        g.text(font, styled("RIGHT SHIFT"), 511, 22, WHITE, false);
        if (selected == 0) {
            card(g, 130, 64, "Kill Aura", "Automatically attacks nearby targets", "Range", "CPS", "Target mode");
            card(g, 361, 64, "Velocity", "Reduces or cancels knockback", "Mode", "Horizontal", "Vertical");
            card(g, 130, 196, "Auto Clicker", "Automatically clicks at a set rate", "CPS", "Click mode", "Only on attack");
            card(g, 361, 196, "Criticals", "Automatically performs critical hits", "Mode", "Delay", "Only on ground");
        } else {
            rounded(g, 130, 66, 454, 96, 8, 0xff292534);
            g.text(font, styled("No modules yet"), 145, 85, WHITE, false);
            g.text(font, styled("Modules will appear here when added."), 145, 105, MUTED, false);
        }
        g.pose().popMatrix();
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    private static Component styled(String text) {
        return Component.literal(text).withStyle(style -> style.withFont(FONT));
    }

    private String subtitle() {
        return selected == 0 ? "Combat modules and settings" : "Browse " + CATEGORIES[selected].toLowerCase(Locale.ROOT) + " modules";
    }

    private void card(GuiGraphicsExtractor g, int x, int y, String title, String description, String one, String two, String three) {
        int w = 223, h = 120;
        rounded(g, x, y, w, h, 8, 0xff4b4355);
        rounded(g, x + 1, y + 1, w - 2, h - 2, 7, 0xff272331);
        rounded(g, x + 10, y + 10, 25, 25, 5, 0xff3a3045);
        g.centeredText(font, styled("+"), x + 22, y + 18, 0xffb7a3cb);
        g.text(font, styled(title), x + 43, y + 11, WHITE, false);
        g.text(font, styled(description), x + 43, y + 24, MUTED, false);
        rounded(g, x + w - 43, y + 12, 30, 14, 7, 0xff4b4253);
        rounded(g, x + w - 41, y + 14, 10, 10, 5, 0xff9f94a8);
        g.fill(x + 10, y + 44, x + w - 10, y + 45, 0xff3c3544);
        g.text(font, styled(one), x + 13, y + 53, 0xffb8aebf, false);
        g.text(font, styled(two), x + 13, y + 73, 0xffb8aebf, false);
        g.text(font, styled(three), x + 13, y + 93, 0xffb8aebf, false);
        for (int i = 0; i < 3; i++) {
            int cy = y + 56 + i * 20;
            rounded(g, x + 116, cy, 65, 3, 1, 0xff534b5f);
            rounded(g, x + 116, cy, 24 + i * 9, 3, 1, 0xff80529d);
            rounded(g, x + 136 + i * 9, cy - 2, 7, 7, 3, 0xffafa1b9);
        }
        g.text(font, styled("NOT AVAILABLE"), x + w - 82, y + 106, 0xffaa99b1, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        layout();
        double x = (event.x() - left) / scale, y = (event.y() - top) / scale;
        if (event.button() == 0 && x >= 8 && x < 104 && y >= 54) {
            int row = (int) (y - 54) / 36;
            if (row < CATEGORIES.length && (int) (y - 54) % 36 < 29) { selected = row; return true; }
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
