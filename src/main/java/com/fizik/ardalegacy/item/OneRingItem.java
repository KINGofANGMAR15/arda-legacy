package com.fizik.ardalegacy.item;

import com.fizik.ardalegacy.dominion.DominionManager;
import com.fizik.ardalegacy.race.Race;
import com.fizik.ardalegacy.race.RaceCapability;
import com.fizik.ardalegacy.race.RaceData;
import com.fizik.ardalegacy.race.RingManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class OneRingItem extends Item {
    public OneRingItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            RingManager.toggle(serverPlayer);
        }
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player,
                                                  LivingEntity target, InteractionHand hand) {
        if (!player.level().isClientSide && player instanceof ServerPlayer serverPlayer
                && player.isShiftKeyDown() && target instanceof Mob mob) {
            RaceData data = RaceCapability.get(serverPlayer);
            if (data != null && data.getRace() == Race.MAIA && data.isRingActive()
                    && DominionManager.dominate(serverPlayer, mob)) {
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }
}
