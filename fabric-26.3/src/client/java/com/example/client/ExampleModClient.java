package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

public class ExampleModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping openMenu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.modid.clickgui", InputConstants.Type.KEYBOARD, InputConstants.KEY_RSHIFT,
                KeyMapping.Category.MISC));
        ClientHud.register(openMenu);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Modules.tick(client);
            while (openMenu.consumeClick()) {
                if (client.player != null && client.canInterruptScreen()) client.setScreenAndShow(new ClickGuiScreen());
            }
        });
    }
}
