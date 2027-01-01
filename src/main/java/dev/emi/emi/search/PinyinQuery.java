package dev.emi.emi.search;

import com.google.common.collect.Sets;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.config.EmiConfig;
import net.minecraft.client.Minecraft;
import net.xiaoyu233.fml.FishLoader;
import shims.java.net.minecraft.text.Text;

import java.util.Objects;
import java.util.Set;

public class PinyinQuery extends Query {
    private final String name;
    private final Set<EmiStack> valid;

    public PinyinQuery(String name) {
        this.name = name.toLowerCase();
        this.valid = Sets.newHashSet(EmiSearch.names.findAll(name.toLowerCase()));
    }

    @Override
    public boolean matches(EmiStack stack) {
        boolean contains = false;
        if (FishLoader.hasMod("pinin") && EmiConfig.searchNameByPinyin && Objects.equals(Minecraft.theMinecraft.gameSettings.language, "zh_CN")) {
            try {
                contains = (boolean) Class.forName("me.towdium.pinin.PinyinMatch")
                        .getMethod("contains", String.class, String.class).invoke(null, PinyinQuery.getText(stack).getString(), this.name);
            }
            catch (Exception ignored) {
            }
            if (!contains) {
                contains = valid.contains(stack);
            }
        } else {
            contains = valid.contains(stack);
        }
        return contains;
    }

//    @Override
//    public boolean matchesUnbaked(EmiStack stack) {
//        return PinyinMatch.toPinyin(getText(stack).getString()).contains(name);
//    }

    public static Text getText(EmiStack stack) {
        return stack.getName();
    }
}
