package shims.java.net.minecraft.util;

import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.item.ItemDye;

import static net.minecraft.block.BlockColored.getBlockFromDye;

public enum DyeColor {
	WHITE,
	ORANGE,
	MAGENTA,
	LIGHT_BLUE,
	YELLOW,
	LIME,
	PINK,
	GRAY,
	LIGHT_GRAY,
	CYAN,
	PURPLE,
	BLUE,
	BROWN,
	GREEN,
	RED,
	BLACK,
	;

	public float[] getColorComponents() {
		return EntitySheep.fleeceColorTable[getBlockFromDye(ordinal())];
	}

	public int getFireworkColor() {
		return ItemDye.dyeColors[ordinal()];
	}
}
