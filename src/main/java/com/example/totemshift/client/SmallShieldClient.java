package com.example.totemshift.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class SmallShieldClient implements ClientModInitializer {

    public static KeyMapping freecamKey;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("smallshielduniversal", "main")
        );

        freecamKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.smallshielduniversal.freecam",
            InputConstants.Type.KEYSYM,
            InputConstants.KEY_NUMPAD1,
            category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (freecamKey.consumeClick()) {
                FreecamState.toggle(client);
            }
            if (client.player == null && FreecamState.active) {
                FreecamState.active = false;
            }
        });
    }
}
