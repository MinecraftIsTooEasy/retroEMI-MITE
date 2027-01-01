package shims.java.com.unascribed.retroemi;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.runtime.EmiDrawContext;
import dev.emi.emi.screen.EmiScreen;
import shims.java.net.minecraft.client.gui.tooltip.TooltipBackgroundRenderer;
import shims.java.net.minecraft.client.gui.tooltip.TooltipComponent;
import shims.java.net.minecraft.client.gui.tooltip.TooltipPositioner;
import shims.java.net.minecraft.client.util.math.Vec2i;
import shims.java.net.minecraft.tag.WildcardItemTag;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.client.Minecraft;
import net.minecraft.potion.PotionEffect;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.util.StringTranslate;
import net.minecraft.client.renderer.Tessellator;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static org.lwjgl.opengl.GL11.*;


public class RetroEMI {
	private static final List<Runnable> tickQueue = new ArrayList<>();

	// RenderBlocks captures Minecraft.getMinecraft() in its constructor. Fish loads
	// the common helpers before the client singleton is ready.
	private static class ClientRenderer {
		private static final RenderItem INSTANCE = new RenderItem();
	}

	public static RenderItem itemRenderer() {
		return ClientRenderer.INSTANCE;
	}

	public static boolean isSideLit(ItemStack item) {
		if (item.itemID < Block.blocksList.length) {
			Block b = Block.blocksList[item.itemID];
			if (b != null) {
				return RetroEMI.doesRenderIDRenderItemIn3D(b.getRenderType());
			}
		}
		return false;
	}
	
	public static void executeOnMainThread(Runnable r) {
		synchronized (tickQueue) {
			tickQueue.add(r);
		}
	}
	
	public static void tick() {
		Runnable[] queue;
		synchronized (tickQueue) {
			queue = tickQueue.toArray(new Runnable[tickQueue.size()]);
			tickQueue.clear();
		}
		for (Runnable r : queue) {
			r.run();
		}
	}
	
	public static Collection<PotionEffect> getEffects(EmiStack stack) {
		if (stack.getItemStack().getItem() instanceof ItemPotion) {
			ItemPotion p = (ItemPotion) stack.getItemStack().getItem();
			return p.getEffects(stack.getItemStack());
		}
		return Collections.emptyList();
	}
	
	public static List<String> wrapLines(String str, int cols) {
		ArrayList<String> li = new ArrayList<String>();
		StringBuilder buf = new StringBuilder();
		for (String line : str.split("\n")) {
			int w = -1;
			for (String word : line.split(" ")) {
				if (w + 1 + word.length() > cols) {
					li.add(buf.toString());
					buf.setLength(0);
					w = 0;
				} else {
					if (w != -1) {
						buf.append(" ");
					}
					w++;
				}
				while (word.length() > cols) {
					li.add(word.substring(0, cols));
					word = word.substring(cols);
				}
				buf.append(word);
				w += word.length();
			}
			if (buf.length() > 0) {
				li.add(buf.toString());
			}
			buf.setLength(0);
		}
		return li;
	}
	
	public static String join(List<String> strs, String delim) {
		StringBuilder sb = new StringBuilder();
		boolean first = true;
		for (String s : strs) {
			if (first) {
				first = false;
			}
			else {
				sb.append(delim);
			}
			sb.append(s);
		}
		return sb.toString();
	}
	
	public static void offerOrDrop(EntityPlayer player, ItemStack stack) {
		if (!player.inventory.addItemStackToInventory(stack)) {
			player.dropPlayerItem(stack);
		}
	}
	
	public static boolean canCombine(ItemStack a, ItemStack b) {
		return a == null || b == null ? a == b : a.itemID == b.itemID && a.getItemDamage() == b.getItemDamage() && ItemStack.areItemStackTagsEqual(a, b);
	}
	
	public static void renderModernTooltip(GuiScreen screen, List<TooltipComponent> components, int x, int y, int maxWidth, TooltipPositioner positioner) {
		FontRenderer textRenderer = Minecraft.getMinecraft().fontRenderer;
		TooltipComponent tooltipComponent2;
		int r;
		if (components.isEmpty()) {
			return;
		}
		int i = 0;
		int j = components.size() == 1 ? -2 : 0;
		for (TooltipComponent tooltipComponent : components) {
			int k = tooltipComponent.getWidth(textRenderer);
			if (k > i) {
				i = k;
			}
			j += tooltipComponent.getHeight();
		}
		int l = i;
		int m = j;
		Vec2i vector2ic = positioner.getPosition(screen, x, y, l, m);
		int n = vector2ic.x();
		int o = vector2ic.y();
		glPushMatrix();
		int p = 400;
		Tessellator tess = Tessellator.instance;
		glDisable(GL_TEXTURE_2D);
		glEnable(GL_DEPTH_TEST);
		glEnable(GL_BLEND);
		glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
		EmiDrawContext.instance().context.zLevel += 300;
		TooltipBackgroundRenderer.render(
				(builder, startX, startY, endX, endY, z, colorStart, colorEnd) -> EmiDrawContext.instance().context.drawGradientRect(startX, startY, endX, endY,
						colorStart, colorEnd), tess, n, o, l, m, 400);
		EmiDrawContext.instance().context.zLevel -= 300;
		glTranslatef(0.0f, 0.0f, 400.0f);
		int q = o;
		for (r = 0; r < components.size(); ++r) {
			tooltipComponent2 = components.get(r);
			tooltipComponent2.drawText(textRenderer, n, q);
			q += tooltipComponent2.getHeight() + (r == 0 ? 2 : 0);
		}
		q = o;
		for (r = 0; r < components.size(); ++r) {
			tooltipComponent2 = components.get(r);
			tooltipComponent2.drawItems(textRenderer, n, q);
			q += tooltipComponent2.getHeight() + (r == 0 ? 2 : 0);
		}
		glPopMatrix();
	}
	
	public static Object emify(GuiScreen screen) {
		if (screen instanceof EmiScreen es) {
			return es;
		}
		if (screen instanceof GuiContainer hs) {
			return new EmiScreen() {
				
				@Override
				public int emi$getLeft() {
					return hs.guiLeft;
				}
				
				@Override
				public int emi$getRight() {
					return hs.guiLeft + hs.xSize;
				}
				
				@Override
				public int emi$getTop() {
					return hs.guiTop;
				}
				
				@Override
				public int emi$getBottom() {
					return hs.guiTop + hs.ySize;
				}
				
			};
		}
		return screen;
	}
	
	public static EmiIngredient wildcardIngredient(ItemStack stack) {
		if (stack != null && stack.getItemSubtype() == 32767) {
			EmiIngredient item = EmiIngredient.of(new WildcardItemTag(stack.getItem()));
			if (item.getEmiStacks().size() == 1) {
				return item;
			} else {
				return EmiIngredient.of(List.of(item), 65); // Stack size of 1
			}
		}
		return EmiStack.of(stack, 1);
	}
	
	public static EmiIngredient wildcardIngredientWithStackSize(ItemStack stack) {
		if (stack != null && stack.getItemSubtype() == 32767) {
			EmiIngredient item = EmiIngredient.of(new WildcardItemTag(stack.getItem()));
			if (item.getEmiStacks().size() == 1) {
				return item;
			} else {
				return EmiIngredient.of(List.of(item), stack.stackSize + 64);
			}
		}
		return EmiStack.of(stack);
	}
	
	public static String translate(String s) {
		return StringTranslate.getInstance().translateKey(s);
	}
	
	public static String translate(String s, Object... arg) {
		return StringTranslate.getInstance().translateKeyFormat(s, arg);
	}

	public static boolean doesRenderIDRenderItemIn3D(int par0) {
		return par0 == 0 || (par0 == 31 || (par0 == 39 || (par0 == 13 || (par0 == 10 || (par0 == 11 || (par0 == 27 || (par0 == 22 || (par0 == 21 || (par0 == 16 || (par0 == 26 || (par0 == 32 || (par0 == 34 || par0 == 35))))))))))));
	}
}
