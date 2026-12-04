package net.echotiers.mod;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

/** Builds the "HT1 | Name" text. Colors match the website. */
public final class TierText {
    private TierText() {}

    private static int color(String tier) {
        return switch (tier.charAt(2)) {
            case '1' -> 0xF5C518; // gold
            case '2' -> 0xE8E8E8; // white
            case '3' -> 0xD9822B; // orange
            case '4' -> 0x8C8C8C; // grey
            default -> 0x666666;
        };
    }

    private static MutableComponent tier(String tier) {
        return Component.literal(tier).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(color(tier))));
    }

    /** Above the head: "HT1 | Name" */
    public static Component withBar(String tier, Component name) {
        return Component.empty().append(tier(tier))
                .append(Component.literal(" | ").withStyle(ChatFormatting.GRAY))
                .append(name);
    }

    /** Tab list: "HT1 Name" */
    public static Component withSpace(String tier, Component name) {
        return Component.empty().append(tier(tier)).append(Component.literal(" ")).append(name);
    }
}
