package com.fizik.ardalegacy.client;

import com.fizik.ardalegacy.network.ArdaNetwork;
import com.fizik.ardalegacy.network.C2SChooseRace;
import com.fizik.ardalegacy.race.Race;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class RaceSelectionScreen extends Screen {
    private static final int PER_PAGE = 6;
    private static final List<Race> RACES = Race.selectableRaces();
    private static final int PAGES = Math.max(1, (RACES.size() + PER_PAGE - 1) / PER_PAGE);

    private int page;
    private Race selected;

    public RaceSelectionScreen() {
        super(Component.translatable("screen.ardalegacy.race.title"));
    }

    @Override
    protected void init() {
        super.init();
        int start = page * PER_PAGE;
        for (int i = 0; i < PER_PAGE; i++) {
            int index = start + i;
            if (index >= RACES.size()) {
                break;
            }
            Race race = RACES.get(index);
            int col = i % 2;
            int row = i / 2;
            int x = width / 2 - 150 + col * 155;
            int y = height / 2 - 70 + row * 26;
            addRenderableWidget(Button.builder(
                            Component.translatable(race.translationKey()),
                            button -> {
                                selected = race;
                                rebuildWidgets();
                            })
                    .bounds(x, y, 145, 20)
                    .build());
        }

        if (PAGES > 1) {
            addRenderableWidget(Button.builder(Component.literal("<"), button -> {
                if (page > 0) {
                    page--;
                    rebuildWidgets();
                }
            }).bounds(width / 2 - 150, height / 2 + 10, 40, 20).build());
            addRenderableWidget(Button.builder(Component.literal(">"), button -> {
                if (page < PAGES - 1) {
                    page++;
                    rebuildWidgets();
                }
            }).bounds(width / 2 + 110, height / 2 + 10, 40, 20).build());
        }
        addRenderableWidget(Button.builder(
                        Component.translatable("screen.ardalegacy.race.confirm"),
                        button -> confirm())
                .bounds(width / 2 - 150, height / 2 + 85, 145, 20)
                .build());
        addRenderableWidget(Button.builder(
                        Component.translatable("screen.ardalegacy.race.later"),
                        button -> onClose())
                .bounds(width / 2 + 5, height / 2 + 85, 145, 20)
                .build());
    }

    private void confirm() {
        if (selected != null) {
            ArdaNetwork.sendToServer(new C2SChooseRace(selected.id()));
            onClose();
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.fill(width / 2 - 170, height / 2 - 110, width / 2 + 170, height / 2 + 120, 0xCC101010);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 100, 0xFFFFFF);
        if (PAGES > 1) {
            graphics.drawCenteredString(font,
                    Component.translatable("screen.ardalegacy.race.page", page + 1, PAGES),
                    width / 2, height / 2 + 16, 0xAAAAAA);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
        if (selected != null) {
            graphics.drawCenteredString(font, Component.translatable(selected.translationKey()),
                    width / 2, height / 2 + 34, 0xFFFF80);
            graphics.drawWordWrap(font, Component.translatable(selected.descriptionKey()),
                    width / 2 - 150, height / 2 + 46, 300, 0xFFFFFF);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }
}
