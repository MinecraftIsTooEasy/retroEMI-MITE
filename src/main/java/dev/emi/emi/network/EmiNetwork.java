package dev.emi.emi.network;

import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.player.ServerPlayer;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class EmiNetwork {
	public static final ResourceLocation FILL_RECIPE = new ResourceLocation("emi:fill_recipe", false);
	public static final ResourceLocation CREATE_ITEM = new ResourceLocation("emi:create_item", false);
	public static final ResourceLocation COMMAND = new ResourceLocation("emi:command", false);
	public static final ResourceLocation CHESS = new ResourceLocation("emi:chess", false);
	public static final ResourceLocation PING = new ResourceLocation("emi:ping", false);
	private static BiConsumer<ServerPlayer, EmiPacket> clientSender;
	private static Consumer<EmiPacket> serverSender;
	
	public static void initServer(BiConsumer<ServerPlayer, EmiPacket> sender) {
		clientSender = sender;
	}
	
	public static void initClient(Consumer<EmiPacket> sender) {
		serverSender = sender;
	}
	
	public static void sendToClient(ServerPlayer player, EmiPacket packet) {
		clientSender.accept(player, packet);
	}
	
	public static void sendToServer(EmiPacket packet) {
		serverSender.accept(packet);
	}
}
