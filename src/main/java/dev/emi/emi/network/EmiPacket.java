package dev.emi.emi.network;

import shims.java.net.minecraft.network.PacketByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

public interface EmiPacket {
	
	void write(PacketByteBuf buf);
	
	void apply(EntityPlayer player);
	
	ResourceLocation getId();
}
