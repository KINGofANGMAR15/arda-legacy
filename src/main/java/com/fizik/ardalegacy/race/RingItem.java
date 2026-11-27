package com.fizik.ardalegacy.race;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import com.fizik.ardalegacy.ring.ArdaRing;
import com.fizik.ardalegacy.ring.RingTier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import javax.annotation.Nullable;
import java.util.List;

/**
 * One of the Three, Seven or Nine, worn in the Curios ring slot.
 */
public class RingItem extends Item implements ICurioItem {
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
            RaceData data = RaceCapability.get(serverPlayer);
            if (data != null) {
                if (data.getNazgulRing() != null) {
                    if (ring.id().equals(data.getNazgulRing())) {
                        serverPlayer.displayClientMessage(Component.translatable(
                                "message.ardalegacy.ring.bound",
                                Component.translatable(ring.translationKey())), true);
                    } else {
                        serverPlayer.displayClientMessage(Component.translatable(
                                "message.ardalegacy.ring.other_bound",
                                Component.translatable("item.ardalegacy." + data.getNazgulRing())), true);
                    }
                } else if (!RingEquipment.canUse(data, ring)) {
                    serverPlayer.displayClientMessage(Component.translatable(
                            "message.ardalegacy.ring.man_only"), true);
                } else if (RingEquipment.hasOtherRing(serverPlayer, ring)) {
                    serverPlayer.displayClientMessage(Component.translatable(
                            "message.ardalegacy.ring.slot_busy"), true);
                }
            }
        }
        // Curios handles the actual right-click equip through canEquipFromUse.
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public boolean canEquip(SlotContext context, ItemStack stack) {
        if (!(context.entity() instanceof Player player) || !"ring".equals(context.identifier())) {
            return false;
        }
        return RingEquipment.canEquip(player, ring);
    }

    @Override
    public boolean canUnequip(SlotContext context, ItemStack stack) {
        return !(context.entity() instanceof Player player) || RingEquipment.canUnequip(player, ring);
    }

    @Override
    public void onEquip(SlotContext context, ItemStack previous, ItemStack stack) {
        if (context.entity() instanceof ServerPlayer player) {
            RingEquipment.onCurioEquipped(player, ring, false);
        }
    }

    @Override
    public void onEquipFromUse(SlotContext context, ItemStack stack) {
        if (context.entity() instanceof ServerPlayer player) {
            RingEquipment.onCurioEquipped(player, ring, true);
        }
    }

    @Override
    public void onUnequip(SlotContext context, ItemStack stack, ItemStack newStack) {
        if (context.entity() instanceof ServerPlayer player) {
            RingEquipment.onCurioUnequipped(player, ring, true);
        }
    }

    @Override
    public boolean canEquipFromUse(SlotContext context, ItemStack stack) {
        if (!(context.entity() instanceof ServerPlayer player)) {
            return false;
        }
        if (!RingEquipment.canEquip(player, ring)) {
            return false;
        }
        return CuriosApi.getCuriosInventory(player)
                .map(handler -> handler.findCurio(context.identifier(), context.index())
                        .map(found -> found.stack().isEmpty())
                        .orElse(true))
                .orElse(true);
    }

    @Override
    public ICurio.DropRule getDropRule(SlotContext context, DamageSource source,
                                       int looting, boolean recentlyHit, ItemStack stack) {
        if (context.entity() instanceof Player player) {
            RaceData data = RaceCapability.get(player);
            if (RingEquipment.isBound(data)) {
                return ICurio.DropRule.ALWAYS_KEEP;
            }
        }
        return ICurio.DropRule.DEFAULT;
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
