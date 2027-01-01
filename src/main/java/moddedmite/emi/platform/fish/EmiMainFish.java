package moddedmite.emi.platform.fish;

import dev.emi.emi.network.EmiNetwork;
import dev.emi.emi.network.PingS2CPacket;
import dev.emi.emi.platform.EmiMain;
import net.minecraft.server.integrated.IntegratedServer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.fabricmc.api.ModInitializer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.xiaoyu233.fml.ModResourceManager;

public class EmiMainFish implements ModInitializer {

    @Override
    public void onInitialize() {
        EmiAgnosFish.poke();
        EmiMain.init();
        EmiNetwork.initServer((player, packet) -> {
            var payload = EmiPayload.encode(packet);
            if (NetworkRegistry.hasChannel(player, payload.type())) PacketDistributor.sendToPlayer(player, payload);
        });
        ModResourceManager.addResourcePackDomain("emi");
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedInEvent.class, event -> {
            var player = event.getEntity();
            var server = player.mcServer;
            boolean multiplayer = server.isDedicatedServer() || (server instanceof IntegratedServer integrated && integrated.getPublic());
            EmiNetwork.sendToClient(player, new PingS2CPacket(multiplayer));
        });
    }
}