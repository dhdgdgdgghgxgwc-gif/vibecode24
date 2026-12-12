package com.example.client;

import java.util.Locale;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** In-game overlay, drawn using the same font and palette as ClickGUI. */
public final class ClientHud {
    private static final FontDescription FONT = new FontDescription.Resource(Identifier.fromNamespaceAndPath("modid", "clickgui"));
    private static final int WHITE = 0xfff5f0f8, MUTED = 0xffb1a7b8, PURPLE = 0xffc46bff;
    private static KeyMapping openMenu;
    private ClientHud() {}

    public static void register(KeyMapping key) {
        openMenu = key;
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,
                Identifier.fromNamespaceAndPath("modid", "client_hud"), ClientHud::render);
    }

    private static Component text(String value) {
        return Component.literal(value).withStyle(s -> s.withFont(FONT));
    }

    private static void label(GuiGraphicsExtractor g, Minecraft client, String value, int x, int y, int color) {
        g.text(client.font, text(value), x, y, color, false);
    }

    private static void rounded(GuiGraphicsExtractor g, int x, int y, int w, int h, int radius, int color) {
        int r = Math.min(radius, Math.min(w, h) / 2);
        for (int row = 0; row < h; row++) {
            int dy = row < r ? r - row - 1 : row >= h - r ? row - (h - r) : 0;
            int inset = dy == 0 ? 0 : (int) Math.ceil(r - Math.sqrt(r * r - dy * dy));
            g.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
        }
    }

    private static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        rounded(g, x, y, w, h, 6, 0xc96a5b72);
        rounded(g, x + 1, y + 1, w - 2, h - 2, 5, 0xe718171d);
    }

    private static void render(GuiGraphicsExtractor g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!Modules.Module.HUD.enabled || mc.player == null || mc.level == null || mc.gui.hud.isHidden()) return;
        int w = g.guiWidth(), h = g.guiHeight();
        if (w < 180 || h < 110) return;
        var player = mc.player;
        PlayerInfo self = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(player.getUUID());
        String ping = self == null || mc.hasSingleplayerServer() ? "--" : self.getLatency() + " ms";
        String fps = Integer.toString(mc.getFps());
        int topWidth = 132 + mc.font.width(text(fps)) + mc.font.width(text(ping));
        panel(g, 6, 6, topWidth, 23);
        label(g, mc, "✦", 13, 13, PURPLE);
        label(g, mc, "CLIENT", 26, 13, WHITE);
        label(g, mc, "FPS:", 66, 13, MUTED);
        label(g, mc, fps, 91, 13, PURPLE);
        int pingX = 100 + mc.font.width(text(fps));
        label(g, mc, "Ping:", pingX, 13, MUTED);
        label(g, mc, ping, pingX + 27, 13, PURPLE);
        // Keep the header wide enough for the dynamic ping value.
        int y = 6;
        for (Modules.Module module : Modules.Module.values()) {
            if (!module.enabled || module == Modules.Module.HUD) continue;
            int boxWidth = Math.max(66, mc.font.width(text(module.label)) + 24);
            int x = w - boxWidth - 6;
            panel(g, x, y, boxWidth, 22);
            rounded(g, x + 6, y + 5, 3, 12, 1, PURPLE);
            label(g, mc, module.label, x + 15, y + 7, WHITE);
            y += 26;
        }
        int bottom = h - 48;
        panel(g, 6, bottom, 108, 42);
        label(g, mc, "X:", 13, bottom + 5, PURPLE);
        label(g, mc, Integer.toString((int)Math.floor(player.getX())), 27, bottom + 5, WHITE);
        label(g, mc, "Y:", 13, bottom + 17, PURPLE);
        label(g, mc, Integer.toString((int)Math.floor(player.getY())), 27, bottom + 17, WHITE);
        label(g, mc, "Z:", 13, bottom + 29, PURPLE);
        label(g, mc, Integer.toString((int)Math.floor(player.getZ())), 27, bottom + 29, WHITE);
        g.fill(80, bottom + 7, 81, bottom + 35, 0xff665a6b);
        String[] directions = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
        int direction = Math.floorMod((int)Math.floor((player.getYRot() + 22.5f) / 45.0f), 8);
        label(g, mc, directions[direction], 87, bottom + 17, PURPLE);
        int keyWidth = 124, keyX = w - keyWidth - 6;
        if (keyX > 120) {
            panel(g, keyX, bottom, keyWidth, 42);
            rounded(g, keyX + 6, bottom + 6, 3, 12, 1, PURPLE);
            label(g, mc, "KEYBINDS", keyX + 14, bottom + 8, WHITE);
            label(g, mc, "ClickGUI", keyX + 8, bottom + 26, MUTED);
            String key = openMenu.getTranslatedKeyMessage().getString();
            int keyTextWidth = mc.font.width(text(key));
            label(g, mc, key, keyX + keyWidth - 8 - keyTextWidth, bottom + 26, PURPLE);
        }
        if (mc.crosshairPickEntity instanceof LivingEntity target && target.isAlive() && w >= 320 && h >= 180) {
            int x = w / 2 - 82, targetY = h - 120;
            panel(g, x, targetY, 164, 45);
            if (target instanceof Player p && mc.getConnection() != null) {
                PlayerInfo info = mc.getConnection().getPlayerInfo(p.getUUID());
                if (info != null) PlayerFaceExtractor.extractRenderState(g, info.getSkin(), x + 6, targetY + 6, 31);
            }
            String name = target.getName().getString();
            while (name.length() > 1 && mc.font.width(text(name)) > 114) name = name.substring(0, name.length() - 1);
            label(g, mc, name, x + 44, targetY + 6, WHITE);
            String health = String.format(Locale.ROOT, "%.1f / %.1f", target.getHealth(), target.getMaxHealth());
            label(g, mc, health, x + 44, targetY + 19, MUTED);
            rounded(g, x + 44, targetY + 34, 110, 5, 2, 0xff504456);
            int bar = (int)(110 * Math.max(0, Math.min(1, target.getHealth() / Math.max(1, target.getMaxHealth()))));
            if (bar > 0) rounded(g, x + 44, targetY + 34, bar, 5, 2, PURPLE);
        }
    }
}
