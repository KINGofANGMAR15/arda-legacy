package com.fizik.ardalegacy.item;

import com.fizik.ardalegacy.ring.ArdaRing;
import com.fizik.ardalegacy.ring.RingEquipment;
import com.fizik.ardalegacy.ring.RingTier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * One of the Three, Seven or Nine. Right-click to wear or remove it.
 */
public class RingItem extends Item {
    private final ArdaRing ring;

    public RingItem(ArdaRing ring, Properties properties) {
        super(properties);
        this.ring = ring;
    }

    public ArdaRing ring() {
        return ring;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            RingEquipment.toggle(serverPlayer, ring);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level,
                                List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(ring.tier().typeKey())
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(ring.descriptionKey())
                .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable(ring.effectKey())
                .withStyle(ChatFormatting.BLUE));
        if (ring.tier() == RingTier.MAN) {
            tooltip.add(Component.translatable("ring.ardalegacy.man_only")
                    .withStyle(ChatFormatting.RED));
            tooltip.add(Component.translatable("ring.ardalegacy.soulbound")
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
        tooltip.add(Component.translatable("ring.ardalegacy.equip_hint")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
