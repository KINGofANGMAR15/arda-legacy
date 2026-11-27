package com.fizik.ardalegacy.race;

import com.fizik.ardalegacy.config.ArdaConfig;
import com.fizik.ardalegacy.dominion.DominionManager;
import com.fizik.ardalegacy.dominion.Targeting;
import com.fizik.ardalegacy.kingdom.Kingdom;
import com.fizik.ardalegacy.kingdom.KingdomData;
import com.fizik.ardalegacy.role.SpecialRole;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * The One Ring: activation, modes, corruption, the Dark Lord's link with the
 * Nine, and the active ring powers.
 */
public final class RingManager {
    private static final ResourceLocation ONE_RING_ID = new ResourceLocation("ardalegacy", "one_ring");

    public static Item oneRing() {
        return BuiltInRegistries.ITEM.get(ONE_RING_ID);
    }

    private static final UUID RING_ATTACK =
            UUID.nameUUIDFromBytes("ardalegacy:ring_attack".getBytes(StandardCharsets.UTF_8));
    private static final int CORRUPTION_INTERVAL = 30 * 20;
    private static final int CORRUPTION_DECAY_INTERVAL = 5 * 60 * 20;
    private static final int WRATH_COOLDOWN = 5 * 60 * 20;
    private static final int CALL_COOLDOWN = 10 * 60 * 20;
    private static final int TERROR_COOLDOWN = 60 * 20;
    private static final int HIDE_COOLDOWN = 90 * 20;

    private RingManager() {
    }

    /** Legacy helper used by the race definitions and tests. */
    public static RingMode modeFor(Race race) {
        if (race == null) {
            return null;
        }
        return race == Race.MAIA ? RingMode.MAIA_POWER : RingMode.STEALTH;
    }

    public static RingMode modeFor(RaceData data) {
        if (data == null) {
            return null;
        }
        SpecialRole role = data.getSpecialRole();
        if (role == SpecialRole.DARK_LORD) {
            return RingMode.DARK_LORD;
        }
        if (role == SpecialRole.NAZGUL) {
            return RingMode.WRAITH;
        }
        if (role == SpecialRole.ISTARI) {
            return RingMode.ISTARI;
        }
        return modeFor(data.getRace());
    }

    public static boolean toggle(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (!ArdaConfig.enableRaces() || data == null || data.getRace() == null) {
            player.displayClientMessage(Component.translatable("message.ardalegacy.race.required"), true);
            return false;
        }
        RingMode mode = modeFor(data);
        if (mode == null) {
            player.displayClientMessage(Component.translatable("message.ardalegacy.race.required"), true);
            return false;
        }
        if (player.getCooldowns().isOnCooldown(oneRing())) {
            return false;
        }
        if (!isRingInInventory(player)) {
            player.displayClientMessage(Component.translatable("message.ardalegacy.ring.not_held"), true);
            return false;
        }
        if (data.isRingActive()) {
            if (mode != RingMode.DARK_LORD && data.getRingCorruption() >= 10) {
                player.displayClientMessage(
                        Component.translatable("message.ardalegacy.ring.bound"), false);
                return false;
            }
            deactivate(player);
            player.displayClientMessage(Component.translatable("message.ardalegacy.ring.off"), true);
        } else {
            data.setRingActive(true);
            activate(player);
            player.displayClientMessage(
                    Component.translatable("message.ardalegacy.ring.on",
                            Component.translatable(mode.translationKey())), true);
        }
        player.getCooldowns().addCooldown(oneRing(), 20);
        RaceManager.sync(player);
        return true;
    }

    public static void activate(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null || data.getRace() == null) {
            return;
        }
        RingMode mode = modeFor(data);
        if (mode == null) {
            return;
        }
        data.setRingActive(true);
        data.setRingMode(mode.id());
        if (data.getRingCorruptionUpdatedAt() == 0) {
            data.setRingCorruptionUpdatedAt(player.serverLevel().getGameTime());
        }
        applyEffects(player, mode);
        updateAttackModifier(player, mode);
    }

    /**
     * Forcefully deactivates the Ring. The public toggle refuses to do this at
     * corruption 10; death, race changes and administrative cleanup use this.
     */
    public static void deactivate(ServerPlayer player) {
        removeEffects(player);
        removeAttackModifier(player);
        DominionManager.releaseAll(player);
        RaceData data = RaceCapability.get(player);
        if (data != null) {
            data.setRingActive(false);
            data.setRingMode(null);
            if (data.getRingCorruption() > 0) {
                data.setRingCorruptionUpdatedAt(player.serverLevel().getGameTime());
            }
        }
    }

    public static void tick(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null) {
            return;
        }
        long now = player.serverLevel().getGameTime();
        if (!data.isRingActive()) {
            decayCorruption(player, data, now);
            return;
        }
        if (data.getRace() == null || !isRingInInventory(player)) {
            deactivate(player);
            RaceManager.sync(player);
            return;
        }
        RingMode mode = modeFor(data);
        if (mode == null) {
            deactivate(player);
            return;
        }
        if (!mode.id().equals(data.getRingMode())) {
            deactivate(player);
            data.setRingActive(true);
            activate(player);
            RaceManager.sync(player);
        }

        applyEffects(player, mode);
        updateAttackModifier(player, mode);
        switch (mode) {
            case DARK_LORD -> tickDarkLord(player, data, now);
            case WRAITH -> {
                tickWraith(player);
                HearingManager.tick(player);
                tickCorruption(player, data, now);
            }
            case ISTARI -> tickIstari(player);
            case STEALTH -> {
                HearingManager.tick(player);
                tickCorruption(player, data, now);
            }
            case MAIA_POWER -> {
                for (LivingEntity enemy : Targeting.nearbyEnemies(player, 8.0)) {
                    enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, true, false));
                }
            }
        }
    }

    private static void tickDarkLord(ServerPlayer player, RaceData data, long now) {
        for (LivingEntity enemy : Targeting.nearbyEnemies(player, 12.0)) {
            enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, true, false));
        }
        linkNazgul(player);
        if (player.getHealth() <= player.getMaxHealth() * 0.4f && now >= data.getRingWrathReadyAt()) {
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 3, true, true));
            player.displayClientMessage(
                    Component.translatable("message.ardalegacy.ring.wrath"), false);
            player.serverLevel().sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    player.getX(), player.getY() + 1.0, player.getZ(),
                    40, 0.8, 1.0, 0.8, 0.03);
            player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.5f, 0.7f);
            data.setRingWrathReadyAt(now + WRATH_COOLDOWN);
        }
    }

    private static void tickWraith(ServerPlayer player) {
        if (player.level().isDay() && player.level().canSeeSky(player.blockPosition())) {
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, true, false));
        }
    }

    private static void tickIstari(ServerPlayer player) {
        for (LivingEntity ally : Targeting.nearbyAllies(player, 8.0)) {
            if (ally != player) {
                ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 0, true, false));
            }
        }
    }

    private static void linkNazgul(ServerPlayer darkLord) {
        MinecraftServer server = darkLord.getServer();
        if (server == null) {
            return;
        }
        for (ServerPlayer other : server.getPlayerList().getPlayers()) {
            if (other == darkLord || SpecialRole.NAZGUL != roleOf(other)) {
                continue;
            }
            double distance = darkLord.distanceToSqr(other);
            if (distance <= 64.0 * 64.0) {
                other.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, true, false));
            }
            if (distance <= 16.0 * 16.0) {
                other.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, true, false));
                other.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, true, false));
            }
        }
    }

    private static void tickCorruption(ServerPlayer player, RaceData data, long now) {
        int corruption = data.getRingCorruption();
        long updated = data.getRingCorruptionUpdatedAt();
        if (updated == 0) {
            data.setRingCorruptionUpdatedAt(now);
        } else if (corruption < 10 && now - updated >= CORRUPTION_INTERVAL) {
            int next = corruption + 1;
            data.setRingCorruption(next);
            data.setRingCorruptionUpdatedAt(now);
            player.displayClientMessage(Component.translatable(
                    "message.ardalegacy.ring.corruption", next), true);
            RaceManager.sync(player);
        }
        applyCorruption(player, data.getRingCorruption(), now);
    }

    private static void applyCorruption(ServerPlayer player, int corruption, long now) {
        if (corruption <= 0) {
            return;
        }
        if (corruption <= 3) {
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 60, 0, true, false));
        } else if (corruption <= 6) {
            player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 60, 1, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100, 0, true, false));
        } else {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,
                    60, corruption >= 10 ? 1 : 0, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,
                    60, corruption >= 10 ? 1 : 0, true, false));
            if (corruption >= 7 && player.getRandom().nextInt(15) == 0) {
                player.sendSystemMessage(Component.translatable("message.ardalegacy.ring.whisper"));
            }
        }
    }

    private static void decayCorruption(ServerPlayer player, RaceData data, long now) {
        int corruption = data.getRingCorruption();
        if (corruption <= 0) {
            return;
        }
        long updated = data.getRingCorruptionUpdatedAt();
        if (updated == 0) {
            data.setRingCorruptionUpdatedAt(now);
            return;
        }
        if (now - updated >= CORRUPTION_DECAY_INTERVAL) {
            data.setRingCorruption(corruption - 1);
            data.setRingCorruptionUpdatedAt(now);
            RaceManager.sync(player);
        }
    }

    /** Dark Lord only: calls every online Nazgul to his position. */
    public static boolean callNazgul(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null || roleOf(player) != SpecialRole.DARK_LORD || !data.isRingActive()) {
            player.displayClientMessage(
                    Component.translatable("message.ardalegacy.ring.call_forbidden"), true);
            return false;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }
        Kingdom kingdom = KingdomData.get(server).kingdom(player.getUUID());
        if (kingdom != Kingdom.MORDOR && kingdom != Kingdom.ANGMAR) {
            player.displayClientMessage(
                    Component.translatable("message.ardalegacy.ring.call_kingdom"), true);
            return false;
        }
        long now = player.serverLevel().getGameTime();
        if (now < data.getRingCallReadyAt()) {
            player.displayClientMessage(Component.translatable(
                    "message.ardalegacy.ring.call_cooldown",
                    Math.max(1, (data.getRingCallReadyAt() - now) / 20)), true);
            return false;
        }
        data.setRingCallReadyAt(now + CALL_COOLDOWN);
        int called = 0;
        for (ServerPlayer other : server.getPlayerList().getPlayers()) {
            if (roleOf(other) == SpecialRole.NAZGUL) {
                other.displayClientMessage(Component.translatable(
                        "message.ardalegacy.ring.call",
                        player.getDisplayName(),
                        player.getBlockX(), player.getBlockY(), player.getBlockZ()), false);
                other.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0, true, false));
                called++;
            }
        }
        player.displayClientMessage(
                Component.translatable("message.ardalegacy.ring.call_sent", called), true);
        return true;
    }

    /** Shift-right-click ring ability for Wraiths and Istari. */
    public static boolean useAbility(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data == null || !data.isRingActive()) {
            player.displayClientMessage(
                    Component.translatable("message.ardalegacy.ring.not_active"), true);
            return false;
        }
        RingMode mode = modeFor(data);
        long now = player.serverLevel().getGameTime();
        if (now < data.getRingAbilityReadyAt()) {
            player.displayClientMessage(Component.translatable(
                    "message.ardalegacy.ring.ability_cooldown",
                    Math.max(1, (data.getRingAbilityReadyAt() - now) / 20)), true);
            return false;
        }
        if (mode == RingMode.WRAITH) {
            for (LivingEntity enemy : Targeting.nearbyEnemies(player, 8.0)) {
                enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 0, true, false));
                enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 0, true, false));
            }
            player.serverLevel().sendParticles(ParticleTypes.SOUL,
                    player.getX(), player.getY() + 1.0, player.getZ(),
                    50, 1.2, 1.0, 1.2, 0.02);
            player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 0.9f, 0.6f);
            data.setRingAbilityReadyAt(now + TERROR_COOLDOWN);
            announceAbility(player, "terror");
            return true;
        }
        if (mode == RingMode.ISTARI) {
            for (Mob mob : player.serverLevel().getEntitiesOfClass(
                    Mob.class, player.getBoundingBox().inflate(16.0), Mob::isAlive)) {
                mob.setTarget(null);
                mob.setLastHurtByMob(null);
            }
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 200, 0, true, false));
            player.serverLevel().sendParticles(ParticleTypes.END_ROD,
                    player.getX(), player.getY() + 1.0, player.getZ(),
                    30, 0.8, 1.0, 0.8, 0.02);
            player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8f, 1.2f);
            data.setRingAbilityReadyAt(now + HIDE_COOLDOWN);
            announceAbility(player, "hide");
            return true;
        }
        player.displayClientMessage(
                Component.translatable("message.ardalegacy.ring.no_ability"), true);
        return false;
    }

    private static void announceAbility(ServerPlayer player, String ability) {
        player.displayClientMessage(Component.translatable(
                "message.ardalegacy.ring.ability_used",
                Component.translatable("ring.ardalegacy.ability." + ability)), true);
    }

    /** Called on death: the Ring slips free and all corruption is burned away. */
    public static void handleDeath(ServerPlayer player) {
        deactivate(player);
        RaceData data = RaceCapability.get(player);
        if (data == null) {
            return;
        }
        data.setRingCorruption(0);
        data.setRingCorruptionUpdatedAt(0);
        data.setRingWrathReadyAt(0);
        data.setRingCallReadyAt(0);
        data.setRingAbilityReadyAt(0);
        RaceManager.sync(player);
        if (roleOf(player) == SpecialRole.NAZGUL) {
            MinecraftServer server = player.getServer();
            if (server != null) {
                for (ServerPlayer other : server.getPlayerList().getPlayers()) {
                    if (roleOf(other) == SpecialRole.DARK_LORD) {
                        other.sendSystemMessage(Component.translatable(
                                "message.ardalegacy.ring.nazgul_death", player.getDisplayName()));
                    }
                }
            }
        }
    }

    public static void cleanse(ServerPlayer player) {
        deactivate(player);
        RaceData data = RaceCapability.get(player);
        if (data != null) {
            data.setRingCorruption(0);
            data.setRingCorruptionUpdatedAt(0);
            data.setRingWrathReadyAt(0);
            data.setRingCallReadyAt(0);
            data.setRingAbilityReadyAt(0);
            RaceManager.sync(player);
        }
    }

    private static void applyEffects(ServerPlayer player, RingMode mode) {
        switch (mode) {
            case DARK_LORD -> {
                add(player, MobEffects.DAMAGE_BOOST, 2);
                add(player, MobEffects.DAMAGE_RESISTANCE, 1);
                add(player, MobEffects.REGENERATION, 0);
                add(player, MobEffects.FIRE_RESISTANCE, 0);
                add(player, MobEffects.MOVEMENT_SPEED, 1);
            }
            case WRAITH -> {
                add(player, MobEffects.INVISIBILITY, 0);
                add(player, MobEffects.MOVEMENT_SPEED, 1);
                add(player, MobEffects.DAMAGE_RESISTANCE, 0);
                add(player, MobEffects.NIGHT_VISION, 0);
                add(player, MobEffects.WATER_BREATHING, 0);
            }
            case ISTARI -> {
                add(player, MobEffects.INVISIBILITY, 0);
                add(player, MobEffects.MOVEMENT_SPEED, 0);
                add(player, MobEffects.REGENERATION, 0);
            }
            case STEALTH -> {
                add(player, MobEffects.INVISIBILITY, 0);
                add(player, MobEffects.MOVEMENT_SPEED, 1);
            }
            case MAIA_POWER -> {
                add(player, MobEffects.DAMAGE_BOOST, 2);
                add(player, MobEffects.DAMAGE_RESISTANCE, 1);
                add(player, MobEffects.REGENERATION, 0);
                add(player, MobEffects.FIRE_RESISTANCE, 0);
                add(player, MobEffects.MOVEMENT_SPEED, 1);
            }
        }
    }

    private static void add(ServerPlayer player, MobEffect effect, int amplifier) {
        player.addEffect(new MobEffectInstance(effect, 60, amplifier, true, false));
    }

    private static void removeEffects(ServerPlayer player) {
        player.removeEffect(MobEffects.INVISIBILITY);
        player.removeEffect(MobEffects.MOVEMENT_SPEED);
        player.removeEffect(MobEffects.DAMAGE_BOOST);
        player.removeEffect(MobEffects.DAMAGE_RESISTANCE);
        player.removeEffect(MobEffects.REGENERATION);
        player.removeEffect(MobEffects.FIRE_RESISTANCE);
        player.removeEffect(MobEffects.NIGHT_VISION);
        player.removeEffect(MobEffects.WATER_BREATHING);
    }

    private static void updateAttackModifier(ServerPlayer player, RingMode mode) {
        AttributeInstance attack = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack == null) {
            return;
        }
        attack.removeModifier(RING_ATTACK);
        double bonus = switch (mode) {
            case DARK_LORD -> 6.0 * ArdaConfig.ringPowerMultiplier();
            case ISTARI -> 2.0 * ArdaConfig.ringPowerMultiplier();
            default -> 0.0;
        };
        if (bonus > 0.0) {
            attack.addTransientModifier(new AttributeModifier(
                    RING_ATTACK,
                    "ardalegacy.ring_attack",
                    bonus,
                    AttributeModifier.Operation.ADDITION));
        }
    }

    private static void removeAttackModifier(ServerPlayer player) {
        AttributeInstance attack = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack != null) {
            attack.removeModifier(RING_ATTACK);
        }
    }

    private static SpecialRole roleOf(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        return data == null ? null : data.getSpecialRole();
    }

    public static boolean isRingInInventory(ServerPlayer player) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(oneRing())) {
                return true;
            }
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (stack.is(oneRing())) {
                return true;
            }
        }
        return false;
    }
}
