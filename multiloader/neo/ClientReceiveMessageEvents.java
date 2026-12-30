package io.github.playverse.adapter;

import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.common.NeoForge;

public interface ClientReceiveMessageEvents {
    Component modify(Component message, boolean overlay);

    ServerHooks.Hook<ClientReceiveMessageEvents> MODIFY_GAME = new ServerHooks.Hook<>(callback ->
        NeoForge.EVENT_BUS.addListener(ClientChatReceivedEvent.System.class, event ->
            event.setMessage(callback.modify(event.getMessage(), event.isOverlay()))));
}
