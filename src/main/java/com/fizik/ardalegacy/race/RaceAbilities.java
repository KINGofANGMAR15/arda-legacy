package com.fizik.ardalegacy.race;

import com.fizik.ardalegacy.config.ArdaConfig;
import com.fizik.ardalegacy.dominion.Targeting;
import com.fizik.ardalegacy.role.SpecialRole;
import com.fizik.ardalegacy.role.SpecialRoleAbility;
import com.fizik.ardalegacy.role.SpecialRoleManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public final class RaceAbilities {
    private RaceAbilities() {
    }

    public static boolean canUse(RaceData data, long gameTime) {
        return data.getRace() != null && gameTime >= data.getRaceAbilityReadyAt();
    }

    public static boolean use(ServerPlayer player) {
        if (!ArdaConfig.enableRaces()) {
            return false;
        }
        ServerLevel level = player.serverLevel();
        long now = level.getGameTime();
        RaceData data = RaceCapability.get(player);
        if (data == null || data.getRace() == null) {
            player.displayClientMessage(Component.translatable("message.ardalegacy.race.required"), true);
            return false;
        }
        if (!canUse(data, now)) {
            return false;
        }
        SpecialRole role = data.getSpecialRole();
        SpecialRoleAbility roleAbility = role == null ? null : role.ability();
        if (roleAbility != null) {
            if (!SpecialRoleManager.useAbility(player, roleAbility)) {
                return false;
            }
            data.setRaceAbilityReadyAt(now + roleAbility.cooldownTicks());
            player.displayClientMessage(Component.translatable(roleAbility.translationKey()), true);
            RaceManager.sync(player);
            return true;
        }
        RaceAbility ability = RaceDefinitions.get(data.getRace()).activeAbility();
        boolean applied = switch (ability) {
            case AINURS_PRESENCE -> ainursPresence(player);
            case LAST_STAND -> lastStand(player);
            case ELVEN_GRACE -> elvenGrace(player);
            case STONEFORM -> stoneform(player);
            case SECOND_BREAKFAST -> secondBreakfast(player);
            case BLOODLUST -> bloodlust(player);
            case BERSERK -> berserk(player);
            case CAVE_STALKER -> caveStalker(player);
            case SCUTTLE -> scuttle(player);
            case BEAR_FORM -> bearForm(player);
            case TWILIGHT_GRACE -> twilightGrace(player);
            case STONEHIDE -> stonehide(player);
        };
        if (!applied) {
            return false;
        }
        data.setRaceAbilityReadyAt(now + ability.cooldownTicks());
        player.displayClientMessage(Component.translatable(ability.translationKey()), true);
        RaceManager.sync(player);
        return true;
    }

    private static boolean ainursPresence(ServerPlayer player) {
        for (LivingEntity ally : Targeting.nearbyAllies(player, 8)) {
            ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0, false, true));
            ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 0, false, true));
        }
        for (LivingEntity enemy : Targeting.nearbyEnemies(player, 8)) {
            enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 0, false, true));
        }
        player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,
                player.getX(), player.getY() + 1.0, player.getZ(), 40, 2.0, 1.0, 2.0, 0.05);
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8f, 1.2f);
        return true;
    }

    private static boolean lastStand(ServerPlayer player) {
        boolean low = player.getHealth() < player.getMaxHealth() * 0.5f;
        int amplifier = low ? 1 : 0;
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, amplifier, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, amplifier, false, true));
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.8f, 0.9f);
        return true;
    }

    private static boolean elvenGrace(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.JUMP, 200, 1, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, false, true));
        return true;
    }

    private static boolean stoneform(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 1, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 200, 1, false, true));
        TimedAttributes.apply(player, Attributes.KNOCKBACK_RESISTANCE, "stoneform", 0.5,
                AttributeModifier.Operation.ADDITION, 200);
        return true;
    }

    private static boolean secondBreakfast(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 1, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.SATURATION, 120, 0, false, true));
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.8f, 1.0f);
        return true;
    }

    private static boolean bloodlust(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 160, 0, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 160, 0, false, true));
        RaceData data = RaceCapability.get(player);
        if (data != null) {
            data.setLifestealUntil(player.serverLevel().getGameTime() + 160);
        }
        return true;
    }

    private static boolean berserk(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 1, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 0, false, true));
        TimedAttributes.apply(player, Attributes.KNOCKBACK_RESISTANCE, "berserk", 0.5,
                AttributeModifier.Operation.ADDITION, 200);
        return true;
    }

    private static boolean caveStalker(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 200, 0, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 200, 0, false, true));
        return true;
    }

    private static boolean scuttle(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 2, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.JUMP, 120, 2, false, true));
        RaceData data = RaceCapability.get(player);
        if (data != null) {
            data.setFallImmuneUntil(player.serverLevel().getGameTime() + 160);
        }
        return true;
    }

    private static boolean bearForm(ServerPlayer player) {
        int duration = ArdaConfig.beorningBearFormSeconds() * 20;
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, duration, 1, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, duration, 1, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 0, false, true));
        RaceData data = RaceCapability.get(player);
        if (data != null) {
            data.setBearFormUntil(player.serverLevel().getGameTime() + duration);
        }
        player.refreshDimensions();
        player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE,
                player.getX(), player.getY() + 1.0, player.getZ(), 30, 0.8, 1.0, 0.8, 0.02);
        player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.POLAR_BEAR_WARNING, SoundSource.PLAYERS, 1.0f, 0.9f);
        RaceManager.broadcastRace(player);
        return true;
    }

    private static boolean twilightGrace(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 0, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 0, false, true));
        return true;
    }

    private static boolean stonehide(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 160, 2, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 0, false, true));
        return true;
    }
}
