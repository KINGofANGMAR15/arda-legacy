package com.fizik.ardalegacy.artifact;

import com.fizik.ardalegacy.config.ArdaConfig;
import com.fizik.ardalegacy.dominion.Targeting;
import com.fizik.ardalegacy.race.RaceCapability;
import com.fizik.ardalegacy.race.RaceData;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Server-side implementations of the twenty artifact archetypes.
 */
public final class ArtifactAbilities {
    private ArtifactAbilities() {
    }

    /** @return true if the ability was used and should consume its cooldown. */
    public static boolean activate(ServerPlayer player, ArtifactDefinition definition) {
        ServerLevel level = player.serverLevel();
        ArtifactAbility ability = definition.ability();
        float power = power(player, definition);
        double radius = ability.radius();
        switch (ability) {
            case HOLY_NOVA -> holyNova(player, level, radius, power);
            case FIRE_NOVA -> fireNova(player, level, radius, power);
            case FROST_NOVA -> frostNova(player, level, radius, power);
            case LIGHTNING -> lightning(player, level, radius, power);
            case GROUND_SLAM -> groundSlam(player, level, radius, power);
            case WHIRLWIND -> whirlwind(player, level, radius, power);
            case DASH -> dash(player, level, radius, power);
            case SHIELD -> shield(player, radius, power);
            case HEAL -> heal(player, level, radius, power);
            case FEAR -> fear(player, level, radius);
            case RALLY -> rally(player, level, radius);
            case ARROW_RAIN -> arrowRain(player, level, radius, power);
            case STEALTH -> stealth(player, level);
            case LIFESTEAL -> lifesteal(player);
            case POISON -> poison(player, level, radius, power);
            case STONE_SKIN -> stoneSkin(player, level);
            case BEAST_CALL -> beastCall(player, level);
            case ARCANE -> arcane(player, level, radius, power);
            case GREED -> greed(player, level, radius);
            case LIGHT_OF_TREES -> lightOfTrees(player, level, radius, power);
        }
        return true;
    }

    private static float power(ServerPlayer player, ArtifactDefinition definition) {
        return ArtifactManager.isFavored(player, definition)
                ? (float) ArdaConfig.favoredRaceEffectMultiplier()
                : 1.0F;
    }

    private static void holyNova(ServerPlayer player, ServerLevel level, double radius, float power) {
        for (LivingEntity enemy : Targeting.nearbyEnemies(player, radius)) {
            float damage = enemy.getMobType() == MobType.UNDEAD ? 10.0F : 6.0F;
            enemy.hurt(player.damageSources().magic(), damage * power);
            if (enemy.getMobType() == MobType.UNDEAD) {
                enemy.setSecondsOnFire(4);
            }
        }
        for (LivingEntity ally : Targeting.nearbyAllies(player, radius)) {
            ally.heal(6.0F * power);
        }
        particles(level, player.position(), ParticleTypes.END_ROD, 50, 3.0D);
        level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP,
                SoundSource.PLAYERS, 1.0F, 0.7F);
    }

    private static void fireNova(ServerPlayer player, ServerLevel level, double radius, float power) {
        for (LivingEntity enemy : Targeting.nearbyEnemies(player, radius)) {
            enemy.hurt(player.damageSources().magic(), 8.0F * power);
            enemy.setSecondsOnFire(5);
        }
        particles(level, player.position(), ParticleTypes.FLAME, 70, 2.5D);
        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE,
                SoundSource.PLAYERS, 0.8F, 1.4F);
    }

    private static void frostNova(ServerPlayer player, ServerLevel level, double radius, float power) {
        for (LivingEntity enemy : Targeting.nearbyEnemies(player, radius)) {
            enemy.hurt(player.damageSources().magic(), 7.0F * power);
            enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
            enemy.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 100, 0));
        }
        particles(level, player.position(), ParticleTypes.SNOWFLAKE, 80, 2.5D);
        level.playSound(null, player.blockPosition(), SoundEvents.GLASS_BREAK,
                SoundSource.PLAYERS, 1.0F, 1.6F);
    }

    private static void lightning(ServerPlayer player, ServerLevel level, double range, float power) {
        Vec3 look = player.getLookAngle();
        LivingEntity primary = Targeting.nearbyEnemies(player, range).stream()
                .filter(enemy -> enemy.position()
                        .add(0.0D, enemy.getBbHeight() * 0.5D, 0.0D)
                        .subtract(player.getEyePosition())
                        .normalize()
                        .dot(look) >= 0.35D)
                .filter(player::hasLineOfSight)
                .findFirst()
                .orElse(null);
        Vec3 target = primary != null
                ? primary.position()
                : player.pick(range, 1.0F, false).getLocation();

        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(target.x, target.y, target.z);
            bolt.setCause(player);
            level.addFreshEntity(bolt);
        }
        if (primary != null) {
            primary.hurt(player.damageSources().magic(), 8.0F * power);
        }
        for (LivingEntity enemy : Targeting.nearbyEnemies(player, range)) {
            if (enemy != primary && enemy.distanceToSqr(target.x, target.y, target.z) <= 16.0D) {
                enemy.hurt(player.damageSources().magic(), 4.0F * power);
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER,
                SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private static void groundSlam(ServerPlayer player, ServerLevel level, double radius, float power) {
        for (LivingEntity enemy : Targeting.nearbyEnemies(player, radius)) {
            enemy.hurt(player.damageSources().magic(), 8.0F * power);
            enemy.knockback(0.7D, player.getX() - enemy.getX(), player.getZ() - enemy.getZ());
            enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
        }
        particles(level, player.position(), ParticleTypes.CRIT, 60, 2.5D);
        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE,
                SoundSource.PLAYERS, 0.7F, 0.8F);
    }

    private static void whirlwind(ServerPlayer player, ServerLevel level, double radius, float power) {
        for (LivingEntity enemy : Targeting.nearbyEnemies(player, radius)) {
            enemy.hurt(player.damageSources().playerAttack(player), 7.0F * power);
            enemy.knockback(0.5D, player.getX() - enemy.getX(), player.getZ() - enemy.getZ());
        }
        particles(level, player.position().add(0, 1, 0), ParticleTypes.SWEEP_ATTACK, 12, 2.0D);
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP,
                SoundSource.PLAYERS, 1.0F, 0.8F);
    }

    private static void dash(ServerPlayer player, ServerLevel level, double radius, float power) {
        Vec3 look = player.getLookAngle();
        player.push(look.x * 1.5D, 0.25D, look.z * 1.5D);
        player.hurtMarked = true;
        RaceData data = RaceCapability.get(player);
        if (data != null) {
            data.setFallImmuneUntil(level.getGameTime() + 80);
        }
        for (LivingEntity enemy : Targeting.nearbyEnemies(player, radius)) {
            enemy.hurt(player.damageSources().playerAttack(player), 3.0F * power);
        }
        particles(level, player.position(), ParticleTypes.CLOUD, 25, 1.0D);
        level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT,
                SoundSource.PLAYERS, 0.6F, 1.4F);
    }

    private static void shield(ServerPlayer player, double radius, float power) {
        for (LivingEntity ally : Targeting.nearbyAllies(player, radius)) {
            ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,
                    (int) (200 * power), 1));
            ally.addEffect(new MobEffectInstance(MobEffects.ABSORPTION,
                    (int) (240 * power), 1));
        }
    }

    private static void heal(ServerPlayer player, ServerLevel level, double radius, float power) {
        for (LivingEntity ally : Targeting.nearbyAllies(player, radius)) {
            ally.heal(8.0F * power);
            ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
        }
        particles(level, player.position(), ParticleTypes.HEART, 30, 2.0D);
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP,
                SoundSource.PLAYERS, 0.7F, 1.5F);
    }

    private static void fear(ServerPlayer player, ServerLevel level, double radius) {
        for (LivingEntity enemy : Targeting.nearbyEnemies(player, radius)) {
            enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 1));
            enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 1));
            if (enemy instanceof Mob mob) {
                mob.setTarget(null);
            }
        }
        particles(level, player.position(), ParticleTypes.SOUL, 50, 2.5D);
        level.playSound(null, player.blockPosition(), SoundEvents.WITHER_SHOOT,
                SoundSource.PLAYERS, 1.0F, 0.7F);
    }

    private static void rally(ServerPlayer player, ServerLevel level, double radius) {
        for (LivingEntity ally : Targeting.nearbyAllies(player, radius)) {
            ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 1));
            ally.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 0));
        }
        particles(level, player.position(), ParticleTypes.TOTEM_OF_UNDYING, 30, 2.0D);
        level.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE,
                SoundSource.PLAYERS, 0.8F, 1.2F);
    }

    private static void arrowRain(ServerPlayer player, ServerLevel level, double radius, float power) {
        for (LivingEntity enemy : Targeting.nearbyEnemies(player, radius)) {
            Arrow arrow = new Arrow(level, player);
            arrow.setPos(enemy.getX(), enemy.getY() + 12.0D, enemy.getZ());
            arrow.shoot(0, -1, 0, 1.8F, 0.5F);
            arrow.setBaseDamage(4.0F * power);
            level.addFreshEntity(arrow);
        }
        particles(level, player.position().add(0, 4, 0), ParticleTypes.CRIT, 60, 3.0D);
        level.playSound(null, player.blockPosition(), SoundEvents.ARROW_SHOOT,
                SoundSource.PLAYERS, 1.0F, 0.7F);
    }

    private static void stealth(ServerPlayer player, ServerLevel level) {
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 200, 0));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1));
        particles(level, player.position(), ParticleTypes.SMOKE, 30, 1.0D);
        level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT,
                SoundSource.PLAYERS, 0.5F, 1.8F);
    }

    private static void lifesteal(ServerPlayer player) {
        RaceData data = RaceCapability.get(player);
        if (data != null) {
            data.setLifestealUntil(player.serverLevel().getGameTime() + 200);
        }
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 0));
    }

    private static void poison(ServerPlayer player, ServerLevel level, double radius, float power) {
        for (LivingEntity enemy : Targeting.nearbyEnemies(player, radius)) {
            enemy.hurt(player.damageSources().magic(), 3.0F * power);
            enemy.addEffect(new MobEffectInstance(MobEffects.POISON, 160, 1));
        }
        particles(level, player.position(), ParticleTypes.WITCH, 50, 2.5D);
        level.playSound(null, player.blockPosition(), SoundEvents.SPIDER_HURT,
                SoundSource.PLAYERS, 0.8F, 0.6F);
    }

    private static void stoneSkin(ServerPlayer player, ServerLevel level) {
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 240, 1));
        player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 240, 0));
        RaceData data = RaceCapability.get(player);
        if (data != null) {
            data.setFallImmuneUntil(level.getGameTime() + 240);
        }
        particles(level, player.position(), ParticleTypes.ENCHANT, 40, 1.5D);
    }

    private static void beastCall(ServerPlayer player, ServerLevel level) {
        for (int index = 0; index < 2; index++) {
            Wolf wolf = EntityType.WOLF.create(level);
            if (wolf == null) {
                continue;
            }
            double angle = index * Math.PI;
            wolf.moveTo(player.getX() + Math.cos(angle) * 2.0D, player.getY(),
                    player.getZ() + Math.sin(angle) * 2.0D, player.getYRot(), 0.0F);
            wolf.setTame(true);
            wolf.setOwnerUUID(player.getUUID());
            level.addFreshEntity(wolf);
        }
        particles(level, player.position(), ParticleTypes.HEART, 20, 1.5D);
        level.playSound(null, player.blockPosition(), SoundEvents.WOLF_HOWL,
                SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    private static void arcane(ServerPlayer player, ServerLevel level, double radius, float power) {
        MobEffect[] effects = {
                MobEffects.WEAKNESS, MobEffects.MOVEMENT_SLOWDOWN,
                MobEffects.POISON, MobEffects.BLINDNESS, MobEffects.LEVITATION
        };
        for (LivingEntity enemy : Targeting.nearbyEnemies(player, radius)) {
            enemy.hurt(player.damageSources().magic(), 7.0F * power);
            MobEffect effect = effects[player.getRandom().nextInt(effects.length)];
            enemy.addEffect(new MobEffectInstance(effect, 100, 1));
        }
        particles(level, player.position(), ParticleTypes.ENCHANT, 80, 3.0D);
        particles(level, player.position(), ParticleTypes.WITCH, 40, 2.0D);
        level.playSound(null, player.blockPosition(), SoundEvents.EVOKER_CAST_SPELL,
                SoundSource.PLAYERS, 1.0F, 1.2F);
    }

    private static void greed(ServerPlayer player, ServerLevel level, double radius) {
        player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 400, 1));
        player.addEffect(new MobEffectInstance(MobEffects.LUCK, 400, 1));
        for (LivingEntity enemy : Targeting.nearbyEnemies(player, radius)) {
            enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 0));
        }
        particles(level, player.position(), ParticleTypes.ENCHANT, 60, 2.0D);
        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS, 1.0F, 0.8F);
    }

    private static void lightOfTrees(ServerPlayer player, ServerLevel level, double radius,
                                     float power) {
        for (LivingEntity enemy : Targeting.nearbyEnemies(player, radius)) {
            if (enemy.getMobType() == MobType.UNDEAD || enemy instanceof Enemy) {
                enemy.hurt(player.damageSources().magic(), 12.0F * power);
            }
            enemy.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0));
        }
        for (LivingEntity ally : Targeting.nearbyAllies(player, radius)) {
            ally.heal(8.0F * power);
            ally.removeEffect(MobEffects.WITHER);
            ally.removeEffect(MobEffects.POISON);
        }
        particles(level, player.position(), ParticleTypes.END_ROD, 120, 4.0D);
        particles(level, player.position(), ParticleTypes.TOTEM_OF_UNDYING, 40, 3.0D);
        level.playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                SoundSource.PLAYERS, 0.8F, 1.0F);
    }

    private static void particles(ServerLevel level, Vec3 center, ParticleOptions type,
                                  int count, double spread) {
        level.sendParticles(type, center.x, center.y + 1.0D, center.z, count,
                spread, 1.0D, spread, 0.02D);
    }
}
