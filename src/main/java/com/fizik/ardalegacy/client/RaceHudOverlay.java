package com.fizik.ardalegacy.client;

import com.fizik.ardalegacy.ArdaLegacy;
import com.fizik.ardalegacy.config.ArdaConfig;
import com.fizik.ardalegacy.kingdom.Kingdom;
import com.fizik.ardalegacy.quest.Quest;
import com.fizik.ardalegacy.race.Race;
import com.fizik.ardalegacy.race.RaceDefinitions;
import com.fizik.ardalegacy.role.SpecialRole;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public class RaceHudOverlay implements IGuiOverlay {
    @Override
    public void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        Race race = ClientRaceCache.race();
        if (!ArdaConfig.hudEnabled() || race == null) {
            return;
        }

        int x = ArdaConfig.hudX();
        int y = height - 40 + ArdaConfig.hudY();
        float scale = (float) ArdaConfig.hudScale();
        SpecialRole specialRole = ClientRaceCache.specialRole();
        Kingdom kingdom = ClientRaceCache.kingdom();
        String questId = ClientRaceCache.questId();
        Quest quest = Quest.byId(questId);

        int rows = 1;
        if (specialRole != null) {
            rows++;
        }
        if (kingdom != null) {
            rows++;
        }
        if (ArdaConfig.showRingStatus()) {
            rows++;
        }
        if (quest != null) {
            rows++;
        }
        int boxHeight = 16 + rows * 10;

        graphics.pose().pushPose();
        graphics.pose().scale(scale, scale, 1.0f);

        graphics.fill(x, y, x + 190, y + boxHeight, 0xAA000000);
        graphics.fill(x, y, x + 190, y + 1, 0xFFFFCC33);
        ResourceLocation icon = new ResourceLocation(
                ArdaLegacy.MOD_ID, "textures/gui/races/" + race.id() + ".png");
        graphics.blit(icon, x + 4, y + 6, 0.0f, 0.0f, 16, 16, 16, 16);

        graphics.drawString(Minecraft.getInstance().font,
                Component.translatable(race.translationKey()), x + 24, y + 4, 0xFFFFCC33, false);

        int denominator = Math.max(1, RaceDefinitions.get(race).activeAbility().cooldownTicks());
        if (specialRole != null && specialRole.ability() != null) {
            denominator = Math.max(1, specialRole.ability().cooldownTicks());
        }
        float readyFraction = 1.0f - (float) ClientRaceCache.cooldownTicks() / denominator;
        readyFraction = Math.max(0.0f, Math.min(1.0f, readyFraction));
        graphics.fill(x + 24, y + 16, x + 100, y + 20, 0xFF333333);
        graphics.fill(x + 24, y + 16, x + 24 + (int) (76 * readyFraction), y + 20,
                readyFraction >= 1.0f ? 0xFF44FF44 : 0xFFFFAA00);
        graphics.drawString(Minecraft.getInstance().font, Component.literal("R"),
                x + 104, y + 14, 0xFFFFFF, false);

        int rowY = y + 24;
        if (specialRole != null) {
            graphics.drawString(Minecraft.getInstance().font,
                    Component.translatable(specialRole.translationKey()),
                    x + 6, rowY, 0xFFB388FF, false);
            rowY += 10;
        }
        if (kingdom != null) {
            graphics.drawString(Minecraft.getInstance().font,
                    Component.translatable(kingdom.translationKey()),
                    x + 6, rowY, 0xFF7CFC9A, false);
            rowY += 10;
        }
        if (ArdaConfig.showRingStatus()) {
            boolean showMode = ClientRaceCache.ringActive() && ClientRaceCache.ringMode() != null;
            Component ring = showMode
                    ? Component.translatable("hud.ardalegacy.ring.active",
                    Component.translatable(ClientRaceCache.ringMode().translationKey()),
                    ClientRaceCache.ringCorruption())
                    : Component.translatable("hud.ardalegacy.ring.off");
            graphics.drawString(Minecraft.getInstance().font, ring,
                    x + 6, rowY, ClientRaceCache.ringActive() ? 0xFFFFCC33 : 0xFF888888, false);
            rowY += 10;
        }
        if (quest != null) {
            int progress = Math.min(ClientRaceCache.questProgress(), quest.required());
            graphics.drawString(Minecraft.getInstance().font,
                    Component.translatable("hud.ardalegacy.quest",
                            Component.translatable(quest.translationKey()), progress, quest.required()),
                    x + 6, rowY, 0xFFDDA0DD, false);
        }

        graphics.pose().popPose();
    }
}
