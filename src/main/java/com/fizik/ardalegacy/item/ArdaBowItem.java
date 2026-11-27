package com.fizik.ardalegacy.item;

import com.fizik.ardalegacy.gear.GearPiece;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class ArdaBowItem extends BowItem {
    private final GearPiece piece;

    public ArdaBowItem(GearPiece piece, Properties properties) {
        super(properties);
        this.piece = piece;
    }

    public GearPiece piece() {
        return piece;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(piece.set().translationKey()).withStyle(ChatFormatting.DARK_GRAY));
    }
}
