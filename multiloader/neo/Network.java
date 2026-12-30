package io.github.playverse.adapter;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class Network {
    private static final Map<Type<?>, Consumer<PayloadRegistrar>> registrations = new HashMap<>();
    private static final Map<Type<?>, Receiver<?>> receivers = new HashMap<>();

    public static void bind(IEventBus bus) {
        bus.addListener(RegisterPayloadHandlersEvent.class, event -> {
            var registrar = event.registrar("1").optional();
            registrations.values().forEach(register -> register.accept(registrar));
        });
    }

    public interface Receiver<T> {
        void receive(T payload, Context context);
    }

    public record Context(ServerPlayer player) {}

    public record PayloadTypeRegistry(boolean clientbound) {
        public static PayloadTypeRegistry playS2C() { return new PayloadTypeRegistry(true); }
        public static PayloadTypeRegistry playC2S() { return new PayloadTypeRegistry(false); }

        public <T extends CustomPacketPayload> void register(Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
            registrations.put(type, registrar -> {
                if (clientbound) {
                    registrar.playToClient(type, codec, (payload, context) -> receive(type, payload, null));
                } else {
                    registrar.playToServer(type, codec, (payload, context) -> receive(type, payload, (ServerPlayer) context.player()));
                }
            });
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends CustomPacketPayload> void receive(Type<T> type, T payload, ServerPlayer player) {
        var receiver = (Receiver<T>) receivers.get(type);
        if (receiver != null) receiver.receive(payload, new Context(player));
    }

    public static final class ServerPlayNetworking {
        public static <T extends CustomPacketPayload> void registerGlobalReceiver(Type<T> type, Receiver<T> receiver) {
            receivers.put(type, receiver);
        }

        public static boolean canSend(ServerPlayer player, Type<?> type) {
            return player.connection.hasChannel(type.id());
        }

        public static void send(ServerPlayer player, CustomPacketPayload payload) {
            PacketDistributor.sendToPlayer(player, payload);
        }
    }

    public static final class ClientPlayNetworking {
        public static <T extends CustomPacketPayload> void registerGlobalReceiver(Type<T> type, Receiver<T> receiver) {
            receivers.put(type, receiver);
        }

        public static boolean canSend(Type<?> type) {
            var connection = net.minecraft.client.Minecraft.getInstance().getConnection();
            return connection != null && connection.hasChannel(type.id());
        }

        public static void send(CustomPacketPayload payload) {
            PacketDistributor.sendToServer(payload);
        }
    }
}
