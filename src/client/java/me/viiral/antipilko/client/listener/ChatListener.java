package me.viiral.antipilko.client.listener;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class ChatListener {

    private static boolean repeatingTaskActive = false;
    private static int timer = 0;

    public static void init() {
        // Listen for chat messages
        ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, receptionTimestamp) -> {
            handleMessage(message);
        });

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            handleMessage(message);
        });

        // Tick listener always registered, but does nothing unless repeatingTaskActive is true
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!repeatingTaskActive) return;

            if (timer > 0) {
                timer--;
            } else {
                if (client.player != null) {
                    client.player.networkHandler.sendChatCommand("server survival");
                }
                timer = 20 * 30; // reset 30 seconds
            }
        });
    }

    private static void handleMessage(Text message) {
        String msg = stripAmpersandCodes(message.getString());
        MinecraftClient client = MinecraftClient.getInstance();

        // Start repeating task on reboot message (with possible & color codes)
        if (msg.contains("Beacoland » Restarting... join back soon!")) { // replace with your server's reboot message without & codes
            if (!repeatingTaskActive) {
                repeatingTaskActive = true;
                timer = 20 * 30; // first delay 30 seconds
                if (client.player != null) {
                    Text reconnectMessage = Text.literal("AntiPilko").formatted(Formatting.RED)
                            .append(Text.literal(" » ").formatted(Formatting.DARK_GRAY))
                            .append(Text.literal("Auto-Join task has started").formatted(Formatting.GREEN));
                    client.player.sendMessage(reconnectMessage, false);
                }
            }
        }

        if (msg.contains("Welcome to Beacoland Survival")) {
            if (repeatingTaskActive) {
                repeatingTaskActive = false;
                if (client.player != null) {
                    Text joinedMessage = Text.literal("AntiPilko").formatted(Formatting.RED)
                            .append(Text.literal(" » ").formatted(Formatting.DARK_GRAY))
                            .append(Text.literal("You have successfully joined. Auto-Task joining stopped.")
                                    .formatted(Formatting.GREEN));
                    client.player.sendMessage(joinedMessage, false);
                }
            }
        }
    }

    // Utility: remove & color codes from server messages
    private static String stripAmpersandCodes(String msg) {
        return msg.replaceAll("&[0-9a-fk-orA-FK-OR]", "");
    }
}