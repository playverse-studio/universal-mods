package io.github.playverse.adapter

import net.minecraft.server.packs.resources.ResourceManagerReloadListener
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.packs.PackType
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent
import net.neoforged.neoforge.common.NeoForge
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import com.mojang.brigadier.CommandDispatcher

object ClientCommandRegistrationCallback {
    val EVENT = Hook<(CommandDispatcher<CommandSourceStack>, CommandBuildContext) -> Unit> { callback ->
        NeoForge.EVENT_BUS.addListener(RegisterClientCommandsEvent::class.java) { callback(it.dispatcher, it.buildContext) }
    }
}

interface SimpleSynchronousResourceReloadListener : ResourceManagerReloadListener {
    fun getFabricId(): ResourceLocation
}

object ResourceManagerHelper {
    fun get(type: PackType): ResourceManagerHelper {
        require(type == PackType.CLIENT_RESOURCES)
        return this
    }

    fun registerReloadListener(listener: ResourceManagerReloadListener) {
        ClientHooks.bus.addListener(RegisterClientReloadListenersEvent::class.java) { it.registerReloadListener(listener) }
    }
}
