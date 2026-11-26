package com.fizik.ardalegacy.npc;

import com.fizik.ardalegacy.ArdaLegacy;
import com.fizik.ardalegacy.city.Capital;
import com.fizik.ardalegacy.city.CityManager;
import com.fizik.ardalegacy.kingdom.Kingdom;
import com.fizik.ardalegacy.network.S2COpenDialogue;
import com.fizik.ardalegacy.quest.Quest;
import com.fizik.ardalegacy.quest.QuestData;
import com.fizik.ardalegacy.quest.QuestManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/** Persistent villager NPCs and their small dialogue tree. */
@Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID)
public final class NpcManager {
    public static final String TAG_CITY = "ardalegacy_city";
    public static final String TAG_ROLE = "ardalegacy_role";

    public static final String ROLE_STEWARD = "steward";
    public static final String ROLE_CAPTAIN = "captain";
    public static final String ROLE_LOREMASTER = "loremaster";

    private NpcManager() {
    }

    public static void spawnForCity(ServerLevel level, Capital capital, int baseY) {
        AABB area = new AABB(capital.x() - capital.radius(), baseY - 10, capital.z() - capital.radius(),
                capital.x() + capital.radius(), baseY + 30, capital.z() + capital.radius());
        long existing = level.getEntitiesOfClass(Villager.class, area).stream()
                .filter(v -> capital.kingdom().id().equals(v.getPersistentData().getString(TAG_CITY)))
                .filter(v -> Math.abs(v.getY() - (baseY + 1)) <= 3.0D)
                .count();
        if (existing >= 3) {
            return;
        }
        spawn(level, capital, ROLE_STEWARD, 0, 9, baseY);
        spawn(level, capital, ROLE_CAPTAIN, 0, -10, baseY);
        spawn(level, capital, ROLE_LOREMASTER, 10, 10, baseY);
    }

    private static void spawn(ServerLevel level, Capital capital, String role, int ox, int oz, int baseY) {
        Villager villager = net.minecraft.world.entity.EntityType.VILLAGER.create(level);
        if (villager == null) {
            return;
        }
        villager.moveTo(capital.x() + ox + 0.5D, baseY + 1.0D, capital.z() + oz + 0.5D, 0.0F, 0.0F);
        villager.setNoAi(true);
        villager.setInvulnerable(true);
        villager.setPersistenceRequired();
        villager.setCustomName(Component.translatable("npc.ardalegacy." + role));
        villager.setCustomNameVisible(true);
        villager.getPersistentData().putString(TAG_CITY, capital.kingdom().id());
        villager.getPersistentData().putString(TAG_ROLE, role);
        level.addFreshEntity(villager);
    }

    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof Villager villager)
                || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        String city = villager.getPersistentData().getString(TAG_CITY);
        if (city.isBlank()) {
            return;
        }
        event.setCanceled(true);
        open(player, villager, city);
    }

    private static void open(ServerPlayer player, Villager villager, String cityId) {
        Kingdom kingdom = Kingdom.byId(cityId);
        if (kingdom == null) {
            return;
        }
        String role = villager.getPersistentData().getString(TAG_ROLE);
        if (role.isBlank()) {
            role = ROLE_STEWARD;
        }
        List<S2COpenDialogue.Option> options = new ArrayList<>();
        if (ROLE_STEWARD.equals(role)) {
            Quest quest = Quest.forKingdom(kingdom);
            QuestData data = QuestData.get(player.server);
            if (quest != null) {
                Quest active = data.active(player.getUUID());
                if (active == quest) {
                    if (data.progress(player.getUUID()) >= quest.required()) {
                        options.add(new S2COpenDialogue.Option(
                                "dialogue.ardalegacy.option.turnin", "quest_turnin", quest.id()));
                    } else {
                        options.add(new S2COpenDialogue.Option(
                                "dialogue.ardalegacy.option.in_progress", "close", ""));
                    }
                } else if (!data.isCompleted(player.getUUID(), quest)) {
                    options.add(new S2COpenDialogue.Option(
                            "dialogue.ardalegacy.option.quest_start", "quest_start", quest.id()));
                }
            }
        }
        options.add(new S2COpenDialogue.Option(
                "dialogue.ardalegacy.option.lore", "lore", kingdom.id()));
        options.add(new S2COpenDialogue.Option(
                "dialogue.ardalegacy.option.close", "close", ""));
        S2COpenDialogue.send(player, new S2COpenDialogue(
                "npc.ardalegacy." + role,
                "npc.ardalegacy." + role,
                "dialogue.ardalegacy." + role + ".text",
                options));
    }

    public static void handleAction(ServerPlayer player, String action, String value) {
        if ("quest_start".equals(action)) {
            Quest quest = Quest.byId(value);
            if (quest != null) {
                QuestManager.start(player, quest);
            }
        } else if ("quest_turnin".equals(action)) {
            Quest quest = Quest.byId(value);
            if (quest != null && QuestManager.questFor(player) == quest) {
                QuestManager.turnIn(player);
            }
        } else if ("lore".equals(action)) {
            Kingdom kingdom = Kingdom.byId(value);
            if (kingdom != null) {
                player.sendSystemMessage(Component.translatable(
                        "npc.ardalegacy.lore." + kingdom.id()));
            }
        }
    }

    public static boolean isCityNpc(Entity entity) {
        return entity instanceof Villager
                && !entity.getPersistentData().getString(TAG_CITY).isBlank();
    }
}
