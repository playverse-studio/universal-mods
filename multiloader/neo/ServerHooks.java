package io.github.playverse.adapter;

import java.util.function.Consumer;
import java.util.function.BiConsumer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.CommandDispatcher;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.*;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.minecraft.server.level.ServerPlayer;

public final class ServerHooks {
    public record Hook<T>(Consumer<T> subscribe) {
        public void register(T callback) { subscribe.accept(callback); }
    }

    public interface CommandRegistrationCallback {
        void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context, Commands.CommandSelection selection);
        Hook<CommandRegistrationCallback> EVENT = new Hook<>(callback ->
            NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, event ->
                callback.registerCommands(event.getDispatcher(), event.getBuildContext(), event.getCommandSelection())));
    }

    public interface Join {
        void join(ServerGamePacketListenerImpl handler, Object sender, MinecraftServer server);
    }

    public static final class ServerPlayConnectionEvents {
        public static final Hook<Join> JOIN = new Hook<>(callback ->
            NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedInEvent.class, event -> {
                if (event.getEntity() instanceof ServerPlayer player) callback.join(player.connection, null, player.server);
            }));
        public static final Hook<BiConsumer<ServerGamePacketListenerImpl, MinecraftServer>> DISCONNECT = new Hook<>(callback ->
            NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedOutEvent.class, event -> {
                if (event.getEntity() instanceof ServerPlayer player) callback.accept(player.connection, player.server);
            }));
    }

    public interface Save {
        void save(MinecraftServer server, boolean flush, boolean forced);
    }

    public interface Reload {
        void reload(MinecraftServer server, Object resources, boolean success);
    }

    public static final class ServerLifecycleEvents {
        public static final Hook<Consumer<MinecraftServer>> SERVER_STARTING = lifecycle(ServerStartingEvent.class);
        public static final Hook<Consumer<MinecraftServer>> SERVER_STARTED = lifecycle(ServerStartedEvent.class);
        public static final Hook<Consumer<MinecraftServer>> SERVER_STOPPING = lifecycle(ServerStoppingEvent.class);
        public static final Hook<Consumer<MinecraftServer>> SERVER_STOPPED = lifecycle(ServerStoppedEvent.class);
        public static final Hook<Save> AFTER_SAVE = new Hook<>(callback ->
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.level.LevelEvent.Save.class, event -> {
                if (event.getLevel() instanceof net.minecraft.server.level.ServerLevel level && level == level.getServer().overworld())
                    callback.save(level.getServer(), false, false);
            }));
        public static final Hook<Reload> END_DATA_PACK_RELOAD = new Hook<>(callback ->
            NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.OnDatapackSyncEvent.class, event -> {
                if (event.getPlayer() == null) callback.reload(event.getPlayerList().getServer(), null, true);
            }));

        private static <T extends ServerLifecycleEvent> Hook<Consumer<MinecraftServer>> lifecycle(Class<T> type) {
            return new Hook<>(callback -> NeoForge.EVENT_BUS.addListener(type, event -> callback.accept(event.getServer())));
        }
    }

    public static final class ServerTickEvents {
        public static final Hook<Consumer<MinecraftServer>> END_SERVER_TICK = new Hook<>(callback ->
            NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> callback.accept(event.getServer())));
    }
}
