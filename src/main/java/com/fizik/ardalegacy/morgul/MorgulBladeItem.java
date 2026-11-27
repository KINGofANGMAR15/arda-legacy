package com.fizik.ardalegacy.morgul;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class MorgulBladeItem extends SwordItem {
    public MorgulBladeItem(Properties properties) {
        super(Tiers.NETHERITE, 4, -2.2F, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level,
                                List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.ardalegacy.morgul.restricted")
                .withStyle(ChatFormatting.DARK_GREEN));
        tooltip.add(Component.translatable("tooltip.ardalegacy.morgul.decay")
                .withStyle(ChatFormatting.GRAY));
        if (stack.hasTag() && stack.getTag().getBoolean("MorgulUsed")) {
            tooltip.add(Component.translatable("tooltip.ardalegacy.morgul.used")
                    .withStyle(ChatFormatting.RED));
        }
    }
}
