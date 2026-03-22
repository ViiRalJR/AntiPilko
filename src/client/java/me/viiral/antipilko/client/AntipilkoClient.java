package me.viiral.antipilko.client;

import me.viiral.antipilko.client.listener.ChatListener;
import me.viiral.antipilko.client.torch.TorchManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class AntipilkoClient implements ClientModInitializer {

    private TorchManager torchManager;

    @Override
    public void onInitializeClient() {

        // For auto reconnect
        ChatListener.init();

        // Auto torch placement
        this.torchManager = new TorchManager();
        ClientTickEvents.END_CLIENT_TICK.register(this.torchManager::tick);
    }

    public TorchManager getTorchManager() {
        return torchManager;
    }
}
