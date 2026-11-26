package com.fizik.ardalegacy.artifact;

import com.fizik.ardalegacy.ArdaLegacy;
import com.fizik.ardalegacy.role.SpecialRole;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID, value = Dist.CLIENT)
public final class ArtifactTooltips {
    private ArtifactTooltips() {
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ArtifactDefinition definition = ArtifactRegistry.find(event.getItemStack());
        if (definition == null) {
            return;
        }
        List<Component> lines = event.getToolTip();
        lines.add(Component.translatable("artifact.ardalegacy.header")
                .withStyle(ChatFormatting.DARK_PURPLE));
        lines.add(Component.empty()
                .append(Component.translatable(definition.abilityTranslationKey())
                        .withStyle(ChatFormatting.AQUA))
                .append(Component.literal(" "))
                .append(Component.translatable("artifact.ardalegacy.type.active")
                        .withStyle(ChatFormatting.DARK_GRAY)));
        lines.add(Component.translatable("artifact.ardalegacy.cooldown",
                definition.cooldownSeconds()).withStyle(ChatFormatting.GRAY));
        if (!definition.favored().isEmpty()) {
            lines.add(Component.translatable("artifact.ardalegacy.favored",
                    favoredName(definition.favored())).withStyle(ChatFormatting.GREEN));
        }
        appendPassive(lines, definition.passive());
    }

    private static Component favoredName(String id) {
        if (SpecialRole.byId(id) != null) {
            return Component.translatable("role.ardalegacy." + id);
        }
        return Component.translatable("race.ardalegacy." + id);
    }

    private static void appendPassive(List<Component> lines, ArtifactDefinition.Passive passive) {
        if (!passive.hasAny()) {
            return;
        }
        lines.add(Component.translatable("artifact.ardalegacy.passive.header")
                .withStyle(ChatFormatting.GOLD));
        if (passive.maxHealth() != 0) {
            lines.add(stat("health", passive.maxHealth()));
        }
        if (passive.attack() != 0) {
            lines.add(stat("attack", passive.attack()));
        }
        if (passive.armor() != 0) {
            lines.add(stat("armor", passive.armor()));
        }
        if (passive.movementSpeed() != 0) {
            lines.add(stat("movement_speed", passive.movementSpeed() * 100.0D));
        }
        if (passive.attackSpeed() != 0) {
            lines.add(stat("attack_speed", passive.attackSpeed()));
        }
        if (passive.luck() != 0) {
            lines.add(stat("luck", passive.luck()));
        }
        if (passive.lifesteal() != 0) {
            lines.add(stat("lifesteal", passive.lifesteal() * 100.0D));
        }
        if (passive.nightVision()) {
            lines.add(booleanLine("night_vision"));
        }
        if (passive.slowFalling()) {
            lines.add(booleanLine("slow_falling"));
        }
        if (passive.haste()) {
            lines.add(booleanLine("haste"));
        }
        if (passive.undeadAura()) {
            lines.add(booleanLine("undead_aura"));
        }
        if (passive.animalFriend()) {
            lines.add(booleanLine("animal_friend"));
        }
    }

    private static Component stat(String key, double value) {
        return Component.translatable("artifact.ardalegacy.passive." + key, format(value))
                .withStyle(ChatFormatting.BLUE);
    }

    private static Component booleanLine(String key) {
        return Component.translatable("artifact.ardalegacy.passive." + key)
                .withStyle(ChatFormatting.BLUE);
    }

    private static String format(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.0001D) {
            return Long.toString(Math.round(value));
        }
        return String.format(java.util.Locale.ROOT, "%.1f", value);
    }
}
