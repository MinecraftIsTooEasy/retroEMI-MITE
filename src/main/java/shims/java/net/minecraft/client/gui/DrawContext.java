package shims.java.net.minecraft.client.gui;

import dev.emi.emi.EmiRenderHelper;
import dev.emi.emi.runtime.EmiDrawContext;
import shims.java.com.unascribed.retroemi.RetroEMI;
import shims.java.net.minecraft.client.gui.tooltip.TooltipComponent;
import shims.java.net.minecraft.client.util.math.MatrixStack;
import shims.java.net.minecraft.text.Text;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.client.Minecraft;

import java.util.List;
import java.util.stream.Collectors;

import static org.lwjgl.opengl.GL11.*;

public class DrawContext {
	
	public static final DrawContext INSTANCE = new DrawContext();

	private DrawContext() {}
	
	public MatrixStack getMatrices() {
		return MatrixStack.INSTANCE;
	}

	public void drawItem(ItemStack stack, int x, int y) {
		if (stack == null) return;
		var renderer = RetroEMI.itemRenderer();
		Minecraft client = Minecraft.getMinecraft();
		float previous = renderer.zLevel;
		try {
			renderer.zLevel += 100;
			renderer.renderItemAndEffectIntoGUI(client.fontRenderer, client.renderEngine, stack, x, y);
		} finally {
			renderer.zLevel = previous;
			glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
		}
	}

	public void drawItemInSlot(FontRenderer fontRenderer, ItemStack stack, int x, int y) {
		var renderer = RetroEMI.itemRenderer();
		float previous = renderer.zLevel;
		int count = stack.stackSize;
		try {
			renderer.zLevel += 200;
			stack.stackSize = 1;
			renderer.renderItemOverlayIntoGUI(fontRenderer, Minecraft.getMinecraft().renderEngine, stack, x, y);
		} finally {
			stack.stackSize = count;
			renderer.zLevel = previous;
		}
	}

	public void drawTooltip(FontRenderer fontRenderer, List<Text> txt, int mouseX, int mouseY) {
		EmiRenderHelper.drawTooltip(Minecraft.getMinecraft().currentScreen, EmiDrawContext.instance(), txt.stream().map(TooltipComponent::of).collect(Collectors.toList()), mouseX, mouseY);
	}
}
