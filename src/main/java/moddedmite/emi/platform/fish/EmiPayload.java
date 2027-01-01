package moddedmite.emi.platform.fish;

import dev.emi.emi.network.*;
import net.fabricmc.api.EnvType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import shims.java.net.minecraft.network.PacketByteBuf;

import java.io.*;

@EventBusSubscriber(modid = "emi")
public record EmiPayload(Type<EmiPayload> type, byte[] bytes) implements CustomPacketPayload {
    private static final Type<EmiPayload> FILL = typeOf(EmiNetwork.FILL_RECIPE);
    private static final Type<EmiPayload> CREATE = typeOf(EmiNetwork.CREATE_ITEM);
    private static final Type<EmiPayload> CHESS = typeOf(EmiNetwork.CHESS);
    private static final Type<EmiPayload> PING = typeOf(EmiNetwork.PING);
    private static final Type<EmiPayload> COMMAND = typeOf(EmiNetwork.COMMAND);

    private static Type<EmiPayload> typeOf(ResourceLocation id) {
        return new Type<>(Identifier.parse(id.getResourceDomain() + ":" + id.getResourcePath()));
    }

    static EmiPayload encode(EmiPacket packet) {
        var output = new ByteArrayOutputStream();
        packet.write(PacketByteBuf.out(new DataOutputStream(output)));
        return new EmiPayload(typeOf(packet.getId()), output.toByteArray());
    }

    private PacketByteBuf input() {
        return PacketByteBuf.in(new DataInputStream(new ByteArrayInputStream(bytes)));
    }

    private static StreamCodec<StreamCodec.IO, EmiPayload> codec(Type<EmiPayload> type) {
        return StreamCodec.composite(ByteBufCodecs.byteArray(32767), EmiPayload::bytes, bytes -> new EmiPayload(type, bytes));
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1").optional();
        registrar.playToServer(FILL, codec(FILL), (p, ctx) -> new FillRecipeC2SPacket(p.input()).apply(ctx.player()));
        registrar.playToServer(CREATE, codec(CREATE), (p, ctx) -> new CreateItemC2SPacket(p.input()).apply(ctx.player()));
        registrar.playBidirectional(CHESS, codec(CHESS), (p, ctx) -> new EmiChessPacket.C2S(p.input()).apply(ctx.player()));
        registrar.playToClient(PING, codec(PING));
        registrar.playToClient(COMMAND, codec(COMMAND));
    }

    @EventBusSubscriber(modid = "emi", value = EnvType.CLIENT)
    public static final class Client {
        @SubscribeEvent
        public static void register(RegisterClientPayloadHandlersEvent event) {
            event.register(PING, (p, ctx) -> new PingS2CPacket(p.input()).apply(ctx.player()));
            event.register(CHESS, (p, ctx) -> new EmiChessPacket.S2C(p.input()).apply(ctx.player()));
            event.register(COMMAND, (p, ctx) -> new CommandS2CPacket(p.input()).apply(ctx.player()));
        }
    }
}
