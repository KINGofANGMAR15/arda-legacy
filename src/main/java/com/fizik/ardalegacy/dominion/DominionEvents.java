package com.fizik.ardalegacy.dominion;

import com.fizik.ardalegacy.ArdaLegacy;
import com.fizik.ardalegacy.race.RingManager;
import com.fizik.ardalegacy.race.TimedAttributes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Optional;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID)
public final class DominionEvents {
    private DominionEvents() {
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        Entity source = event.getSource().getEntity();
        if (!(source instanceof LivingEntity attacker)) {
            return;
        }
        LivingEntity target = event.getEntity();
        UUID attackerOwner = DominionManager.ownerOf(attacker).orElse(null);
        UUID targetOwner = DominionManager.ownerOf(target).orElse(null);

        if (attackerOwner != null
                && target instanceof Player player && player.getUUID().equals(attackerOwner)) {
            event.setCanceled(true);
            return;
        }
        if (targetOwner != null
                && attacker instanceof Player player && player.getUUID().equals(targetOwner)) {
            event.setCanceled(true);
            return;
        }
        if (attackerOwner != null && attackerOwner.equals(targetOwner)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Mob mob)) {
            return;
        }
        Optional<UUID> ownerId = DominionManager.ownerOf(mob);
        if (ownerId.isEmpty()) {
            return;
        }
        MinecraftServer server = mob.getServer();
        LivingEntity newTarget = event.getNewTarget();
        if (server == null || newTarget == null) {
            return;
        }
        ServerPlayer owner = server.getPlayerList().getPlayer(ownerId.get());
        if (owner != null && !Targeting.isServantTarget(owner, newTarget)) {
            event.setNewTarget(null);
        }
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity instanceof ServerPlayer player) {
            RingManager.deactivate(player);
            DominionManager.releaseAll(player);
            return;
        }
        if (DominionManager.ownerOf(entity).isPresent()
                && entity.level() instanceof ServerLevel level) {
            DominionManager.release(level, entity.getUUID());
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            RingManager.deactivate(player);
            TimedAttributes.clear(player);
            DominionManager.releaseAll(player);
        }
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            DominionManager.releaseAll(player);
        }
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        MinecraftServer server = mob.getServer();
        if (server == null) {
            return;
        }
        DominionData.Entry entry = DominionData.get(server).get(mob.getUUID());
        if (entry == null) {
            return;
        }
        mob.setPersistenceRequired();
        PlayerTeam team = level.getScoreboard().getPlayerTeam(entry.teamName());
        if (team == null) {
            team = level.getScoreboard().addPlayerTeam(entry.teamName());
            team.setAllowFriendlyFire(false);
        }
        level.getScoreboard().addPlayerToTeam(mob.getStringUUID(), team);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.getServer().getTickCount() % 10 == 0) {
            DominionManager.tick(event.getServer());
        }
    }
}
