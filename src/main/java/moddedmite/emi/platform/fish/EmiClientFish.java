package moddedmite.emi.platform.fish;

import net.minecraft.world.item.crafting.RecipeManager;
import dev.emi.emi.data.EmiData;
import dev.emi.emi.input.EmiInput;
import dev.emi.emi.network.EmiNetwork;
import dev.emi.emi.platform.EmiClient;
import dev.emi.emi.runtime.EmiReloadManager;
import dev.emi.emi.runtime.EmiDrawContext;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import org.lwjglx.input.Keyboard;
import dev.emi.emi.screen.EmiScreenManager;
import moddedmite.emi.screen.EmiInventoryEffects;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import shims.java.com.unascribed.retroemi.RetroEMI;

import static net.neoforged.neoforge.common.NeoForge.EVENT_BUS;

public class EmiClientFish implements ClientModInitializer {
    private RecipeManager indexedRecipes;

    @Override
    public void onInitializeClient() {
        EmiClient.init();
        EmiData.init();
        EmiNetwork.initClient(packet -> {
            var handler = Minecraft.getMinecraft().getNetHandler();
            var payload = EmiPayload.encode(packet);
            if (handler != null && NetworkRegistry.hasChannel(handler, payload.type())) {
                ClientPacketDistributor.sendToServer(payload);
            }
        });
        EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> {
            // Fish publishes a new immutable generation after login, sync and data pack reload.
            var current = Minecraft.getMinecraft().theWorld == null ? null : RecipeManager.current();
            if (current != indexedRecipes) {
                indexedRecipes = current;
                if (current == null) {
                    EmiReloadManager.clear();
                    EmiClient.onServer = false;
                } else {
                    EmiReloadManager.reload();
                }
            }
            RetroEMI.tick();
        });
        registerInput();
        // Fish also suppresses the native MITE tooltip hitboxes when this event is canceled.
        EVENT_BUS.addListener(ScreenEvent.RenderInventoryMobEffects.class, event -> {
            if (event.getScreen() instanceof InventoryEffectRenderer) event.setCanceled(true);
        });
        EVENT_BUS.addListener(ScreenEvent.Render.Post.class, event -> {
            if (event.getScreen() instanceof InventoryEffectRenderer screen) {
                EmiInventoryEffects.render(screen, event.getMouseX(), event.getMouseY());
            }
        });
        EVENT_BUS.addListener(ScreenEvent.Init.Post.class, event -> {
            if (event.getScreen() instanceof InventoryEffectRenderer screen) EmiInventoryEffects.init(screen);
            if (event.getScreen() instanceof GuiContainer screen && Minecraft.getMinecraft().currentScreen == screen) {
                EmiScreenManager.addWidgets(screen);
            }
        });
        EVENT_BUS.addListener(ScreenEvent.Render.Background.class, event -> {
            if (event.getScreen() instanceof GuiContainer) {
                EmiScreenManager.drawBackground(EmiDrawContext.instance(), event.getMouseX(), event.getMouseY(), event.getPartialTick());
            }
        });
        EVENT_BUS.addListener(ScreenEvent.Render.Foreground.class, event -> {
            if (!(event.getScreen() instanceof GuiContainer)) return;
            // Fish posts this after popping the slot matrix, in screen coordinates.
            EmiDrawContext context = EmiDrawContext.instance();
            context.push();
            try {
                EmiScreenManager.render(context, event.getMouseX(), event.getMouseY(), event.getPartialTick());
            } finally {
                context.pop();
            }
            context.push();
            try {
                EmiScreenManager.drawForeground(context, event.getMouseX(), event.getMouseY(), event.getPartialTick());
            } finally {
                context.pop();
            }
        });
    }

    private static void registerInput() {
        EVENT_BUS.addListener(ScreenEvent.MouseButtonPressed.Pre.class, e -> {
            if (e.getScreen() instanceof GuiContainer && EmiScreenManager.mouseClicked(e.getMouseX(), e.getMouseY(), e.getButton())) e.setCanceled(true);
        });
        EVENT_BUS.addListener(ScreenEvent.MouseButtonReleased.Pre.class, e -> {
            if (e.getScreen() instanceof GuiContainer && EmiScreenManager.mouseReleased(e.getMouseX(), e.getMouseY(), e.getButton())) e.setCanceled(true);
        });
        EVENT_BUS.addListener(ScreenEvent.MouseDragged.Pre.class, e -> {
            if (e.getScreen() instanceof GuiContainer && EmiScreenManager.mouseDragged(e.getMouseX(), e.getMouseY(), e.getButton(), 0, 0)) e.setCanceled(true);
        });
        EVENT_BUS.addListener(ScreenEvent.MouseScrolled.Pre.class, e -> {
            if (e.getScreen() instanceof GuiContainer && EmiScreenManager.mouseScrolled(e.getMouseX(), e.getMouseY(), e.getScrollDelta() / 120D)) e.setCanceled(true);
        });
        EVENT_BUS.addListener(ScreenEvent.KeyPressed.Pre.class, e -> {
            if (!(e.getScreen() instanceof GuiContainer)) return;
            // Fish dispatches the key before the character. Let search consume text first.
            char c = Keyboard.getEventCharacter();
            int mods = EmiInput.getCurrentModifiers();
            if ((Character.isDefined(c) && !Character.isISOControl(c) && EmiScreenManager.search.charTyped(c, mods))
                    || EmiScreenManager.keyPressed(e.getKeyCode(), 0, mods)) e.setCanceled(true);
        });
        EVENT_BUS.addListener(ScreenEvent.CharacterTyped.Pre.class, e -> {
            if (e.getScreen() instanceof GuiContainer && Keyboard.getEventKey() == 0
                    && EmiScreenManager.search.charTyped(e.getCharacter(), EmiInput.getCurrentModifiers())) e.setCanceled(true);
        });
    }
}
