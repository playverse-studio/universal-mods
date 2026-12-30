package io.github.playverse.adapter

import net.minecraft.client.Minecraft
import net.minecraft.client.KeyMapping
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.DeltaTracker
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.client.event.*
import net.neoforged.neoforge.common.NeoForge
import java.util.WeakHashMap

class Hook<T>(private val subscribe: (T) -> Unit) {
    fun register(callback: T) = subscribe(callback)
}

object ClientHooks {
    lateinit var bus: IEventBus
}

object ClientLifecycleEvents {
    val CLIENT_STARTED = Hook<(Minecraft) -> Unit> { callback ->
        ClientHooks.bus.addListener(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent::class.java) {
            it.enqueueWork(Runnable { callback(Minecraft.getInstance()) })
        }
    }
}

object KeyBindingHelper {
    fun registerKeyBinding(key: KeyMapping) {
        ClientHooks.bus.addListener(RegisterKeyMappingsEvent::class.java) { it.register(key) }
    }
}

object ClientTickEvents {
    val END_CLIENT_TICK = Hook<(Minecraft) -> Unit> { callback ->
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post::class.java) { callback(Minecraft.getInstance()) }
    }
}

object ClientPlayConnectionEvents {
    @JvmField val DISCONNECT = Hook<java.util.function.BiConsumer<Any?, Minecraft>> { callback ->
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut::class.java) { callback.accept(it.connection, Minecraft.getInstance()) }
    }
    val JOIN = Hook<(Any?, Any?, Minecraft) -> Unit> { callback ->
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingIn::class.java) { callback(it.connection, null, Minecraft.getInstance()) }
    }
}

object HudRenderCallback {
    val EVENT = Hook<(GuiGraphics, DeltaTracker) -> Unit> { callback ->
        NeoForge.EVENT_BUS.addListener(RenderGuiEvent.Post::class.java) { callback(it.guiGraphics, it.partialTick) }
    }
}

private typealias Render = (Screen, GuiGraphics, Int, Int, Float) -> Unit

object ScreenEvents {
    private val before = WeakHashMap<Screen, Render>()
    private val after = WeakHashMap<Screen, Render>()
    val AFTER_INIT = Hook<(Minecraft, Screen, Int, Int) -> Unit> { callback ->
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Init.Post::class.java) {
            val screen = it.screen
            Screens.current = it
            try {
                callback(Minecraft.getInstance(), screen, screen.width, screen.height)
            } finally {
                Screens.current = null
            }
        }
    }

    init {
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Render.Pre::class.java) {
            before[it.screen]?.invoke(it.screen, it.guiGraphics, it.mouseX, it.mouseY, it.partialTick)
        }
        NeoForge.EVENT_BUS.addListener(ScreenEvent.Render.Post::class.java) {
            after[it.screen]?.invoke(it.screen, it.guiGraphics, it.mouseX, it.mouseY, it.partialTick)
        }
    }

    fun beforeRender(screen: Screen) = Hook<Render> { before[screen] = it }
    fun afterRender(screen: Screen) = Hook<Render> { after[screen] = it }
}

object Screens {
    var current: ScreenEvent.Init.Post? = null

    fun getButtons(screen: Screen): Screens {
        check(current?.screen === screen)
        return this
    }

    operator fun plusAssign(button: net.minecraft.client.gui.components.Button) {
        checkNotNull(current).addListener(button)
    }
}
