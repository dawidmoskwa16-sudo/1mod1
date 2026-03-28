package com.example;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ExampleModClient implements ClientModInitializer {
    private static boolean espEnabled = false;
    private static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        // Rejestracja klawisza (Domyślnie G)
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.examplemod.toggle_esp",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.examplemod.esp"
        ));

        // Pętla logiki działająca co tick klienta
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Sprawdzanie i zmiana stanu ESP po wciśnięciu klawisza
            while (toggleKey.wasPressed()) {
                espEnabled = !espEnabled;
                if (client.player != null) {
                    client.player.sendMessage(
                        Text.literal("ESP " + (espEnabled ? "§aWŁĄCZONE" : "§cWYŁĄCZONE")),
                        true // true wysyła powiadomienie nad paskiem ekwipunku (Action Bar)
                    );
                }
            }

            // Aplikowanie efektu świecenia na jednostkach
            if (client.world != null) {
                for (Entity entity : client.world.getEntities()) {
                    // Wykluczamy samego siebie i podświetlamy tylko żyjące byty
                    if (entity instanceof LivingEntity && entity != client.player) {
                        entity.setGlowing(espEnabled);
                    }
                }
            }
        });
    }
}