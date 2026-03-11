package me.viiral.antipilko.client;

import me.viiral.antipilko.client.listener.ChatListener;
import net.fabricmc.api.ClientModInitializer;

public class AntipilkoClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ChatListener.init();
    }
}
