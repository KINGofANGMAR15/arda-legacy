package com.fizik.ardalegacy.quest;

import com.fizik.ardalegacy.ArdaLegacy;
import com.fizik.ardalegacy.city.Capital;
import com.fizik.ardalegacy.city.CityManager;
import com.fizik.ardalegacy.config.ArdaConfig;
import com.fizik.ardalegacy.network.S2CQuestSync;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Server-side quest progress and rewards. */
public final class QuestManager {
    private QuestManager() {
    }

    public static void sync(ServerPlayer player) {
        QuestData data = QuestData.get(player.server);
        Quest active = data.active(player.getUUID());
        if (active == null) {
            S2CQuestSync.send(player, new S2CQuestSync(null, 0, 0, data.completedCount(player.getUUID())));
            return;
        }
        S2CQuestSync.send(player, new S2CQuestSync(active.id(),
                data.progress(player.getUUID()), active.required(), data.completedCount(player.getUUID())));
    }

    public static boolean start(ServerPlayer player, Quest quest) {
        if (!ArdaConfig.questsEnabled() || quest == null) {
            player.sendSystemMessage(Component.translatable("quest.ardalegacy.disabled"));
            return false;
        }
        QuestData data = QuestData.get(player.server);
        if (data.isCompleted(player.getUUID(), quest)) {
            player.sendSystemMessage(Component.translatable("quest.ardalegacy.already_done"));
            return false;
        }
        if (!data.start(player.getUUID(), quest)) {
            player.sendSystemMessage(Component.translatable("quest.ardalegacy.busy"));
            return false;
        }
        player.sendSystemMessage(Component.translatable("quest.ardalegacy.started",
                Component.translatable(quest.translationKey())));
        sync(player);
        return true;
    }

    public static boolean turnIn(ServerPlayer player) {
        QuestData data = QuestData.get(player.server);
        Quest active = data.active(player.getUUID());
        if (active == null) {
            player.sendSystemMessage(Component.translatable("quest.ardalegacy.none"));
            return false;
        }
        if (data.progress(player.getUUID()) < active.required()) {
            player.sendSystemMessage(Component.translatable("quest.ardalegacy.incomplete",
                    data.progress(player.getUUID()), active.required()));
            return false;
        }
        if (active.type() == Quest.Type.COLLECT && !consume(player, active.target(), active.required())) {
            player.sendSystemMessage(Component.translatable("quest.ardalegacy.incomplete",
                    count(player, active.target()), active.required()));
            return false;
        }
        Item item = BuiltInRegistries.ITEM.get(new ResourceLocation(active.rewardItem()));
        if (item != null && item != net.minecraft.world.item.Items.AIR) {
            ItemStack reward = new ItemStack(item, active.rewardCount());
            if (!player.getInventory().add(reward)) {
                player.drop(reward, false);
            }
        }
        player.giveExperiencePoints(active.rewardXp());
        data.complete(player.getUUID(), active);
        player.sendSystemMessage(Component.translatable("quest.ardalegacy.completed",
                Component.translatable(active.translationKey()), active.rewardXp()));
        sync(player);
        return true;
    }

    public static void onKill(ServerPlayer player, LivingEntity victim) {
        if (!ArdaConfig.questsEnabled() || victim == null) {
            return;
        }
        QuestData data = QuestData.get(player.server);
        Quest active = data.active(player.getUUID());
        if (active == null || active.type() != Quest.Type.KILL) {
            return;
        }
        boolean match = switch (active.target()) {
            case "#monster" -> victim instanceof Monster;
            case "#undead" -> victim.getMobType() == net.minecraft.world.entity.MobType.UNDEAD;
            default -> BuiltInRegistries.ENTITY_TYPE.getKey(victim.getType()).toString().equals(active.target());
        };
        if (!match) {
            return;
        }
        int progress = Math.min(active.required(), data.progress(player.getUUID()) + 1);
        data.setProgress(player.getUUID(), active, progress);
        if (progress == active.required()) {
            player.sendSystemMessage(Component.translatable("quest.ardalegacy.ready",
                    Component.translatable(active.translationKey())));
        }
        sync(player);
    }

    public static void tick(ServerPlayer player) {
        if (!ArdaConfig.questsEnabled()) {
            return;
        }
        QuestData data = QuestData.get(player.server);
        Quest active = data.active(player.getUUID());
        if (active == null) {
            return;
        }
        int next = data.progress(player.getUUID());
        if (active.type() == Quest.Type.COLLECT) {
            next = Math.min(active.required(), count(player, active.target()));
        } else if (active.type() == Quest.Type.VISIT) {
            Capital capital = Capital.of(active.kingdom());
            BlockPos pos = player.blockPosition();
            if (Math.abs(pos.getX() - capital.x()) <= capital.radius()
                    && Math.abs(pos.getZ() - capital.z()) <= capital.radius()) {
                next = active.required();
            }
        }
        if (next != data.progress(player.getUUID())) {
            data.setProgress(player.getUUID(), active, next);
            if (next >= active.required()) {
                player.sendSystemMessage(Component.translatable("quest.ardalegacy.ready",
                        Component.translatable(active.translationKey())));
            }
            sync(player);
        }
    }

    private static boolean consume(ServerPlayer player, String itemId, int amount) {
        if (count(player, itemId) < amount) {
            return false;
        }
        int remaining = amount;
        for (ItemStack stack : player.getInventory().items) {
            if (remaining <= 0) {
                break;
            }
            if (BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(itemId)) {
                int taken = Math.min(remaining, stack.getCount());
                stack.shrink(taken);
                remaining -= taken;
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (remaining <= 0) {
                break;
            }
            if (BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(itemId)) {
                int taken = Math.min(remaining, stack.getCount());
                stack.shrink(taken);
                remaining -= taken;
            }
        }
        return remaining <= 0;
    }

    private static int count(ServerPlayer player, String itemId) {
        int total = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(itemId)) {
                total += stack.getCount();
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(itemId)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    public static Quest questFor(ServerPlayer player) {
        return QuestData.get(player.server).active(player.getUUID());
    }
}
