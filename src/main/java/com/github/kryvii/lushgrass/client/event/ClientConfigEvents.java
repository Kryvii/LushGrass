package com.github.kryvii.lushgrass.client.event;

import com.github.kryvii.lushgrass.LushGrass;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;

public final class ClientConfigEvents {
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ClientConfigEvents::onConfigChanged);
    }

    private static void onConfigChanged(ModConfigEvent event) {
        if (event instanceof ModConfigEvent.Reloading
                && event.getConfig().getType() == ModConfig.Type.CLIENT
                && LushGrass.MOD_ID.equals(event.getConfig().getModId())) {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.execute(() -> {
                if (minecraft.level != null) {
                    minecraft.levelRenderer.invalidateCompiledGeometry(
                            minecraft.level,
                            minecraft.options,
                            minecraft.gameRenderer.mainCamera(),
                            minecraft.getBlockColors()
                    );
                }
            });
        }
    }

    private ClientConfigEvents() {
    }
}
