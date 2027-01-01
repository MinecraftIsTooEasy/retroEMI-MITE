package dev.emi.emi.search;

import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.config.EmiConfig;
import net.minecraft.client.Minecraft;
import net.xiaoyu233.fml.FishLoader;

import java.util.Objects;
import java.util.regex.Pattern;

public class RegexPinyinQuery extends Query {
    private final Pattern pattern;

    public RegexPinyinQuery(String name) {
        Pattern p = null;
        try {
            p = Pattern.compile(name, Pattern.CASE_INSENSITIVE);
        }
        catch (Exception e) {
        }
        pattern = p;
    }

    @Override
    public boolean matches(EmiStack stack) {
        if (this.pattern == null) {
            return false;
        }
        String text = PinyinQuery.getText(stack).getString();
        if (FishLoader.hasMod("pinin") && EmiConfig.searchNameByPinyin && Objects.equals(Minecraft.theMinecraft.gameSettings.language, "zh_CN")) {
            try {
                text = (String) Class.forName("me.towdium.pinin.PinyinMatch")
                        .getMethod("toPinyin", String.class).invoke(null, text);
            } catch (ReflectiveOperationException ignored) {
                // Fall back to the original item name.
            }
        }
        return pattern.matcher(text).find();
    }
}
