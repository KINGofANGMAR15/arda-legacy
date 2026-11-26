package com.fizik.ardalegacy.client;

import com.fizik.ardalegacy.kingdom.Kingdom;
import com.fizik.ardalegacy.kingdom.KingdomRank;
import com.fizik.ardalegacy.network.ArdaNetwork;
import com.fizik.ardalegacy.network.C2SKingdomAction;
import com.fizik.ardalegacy.network.S2CKingdomSync;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class KingdomSelectionScreen extends Screen {
    private static final int PER_PAGE = 6;
    private static final List<Kingdom> KINGDOMS = Kingdom.joinable();
    private static final int PAGES = Math.max(1, (KINGDOMS.size() + PER_PAGE - 1) / PER_PAGE);

    private int page;

    public KingdomSelectionScreen() {
        super(Component.translatable("screen.ardalegacy.kingdom.title"));
    }

    @Override
    protected void init() {
        super.init();
        int start = page * PER_PAGE;
        int top = height / 2 - 85;
        for (int i = 0; i < PER_PAGE; i++) {
            int index = start + i;
            if (index >= KINGDOMS.size()) {
                break;
            }
            Kingdom kingdom = KINGDOMS.get(index);
            int y = top + i * 22;
            S2CKingdomSync.Summary summary = ClientRaceCache.kingdomSummary(kingdom);
            int members = summary == null ? 0 : summary.members();
            Component label = Component.translatable(kingdom.translationKey())
                    .copy().append(Component.literal("  (" + members + ")"));
            addRenderableWidget(Button.builder(label, button -> {
            }).bounds(width / 2 - 160, y, 210, 20).build());
            boolean current = ClientRaceCache.kingdom() == kingdom;
            addRenderableWidget(Button.builder(
                            Component.translatable(current
                                    ? "screen.ardalegacy.kingdom.current"
                                    : "screen.ardalegacy.kingdom.join"),
                            button -> join(kingdom))
                    .bounds(width / 2 + 55, y, 105, 20)
                    .build());
        }

        if (PAGES > 1) {
            addRenderableWidget(Button.builder(Component.literal("<"), button -> {
                if (page > 0) {
                    page--;
                    rebuildWidgets();
                }
            }).bounds(width / 2 - 160, height / 2 + 45, 40, 20).build());
            addRenderableWidget(Button.builder(Component.literal(">"), button -> {
                if (page < PAGES - 1) {
                    page++;
                    rebuildWidgets();
                }
            }).bounds(width / 2 + 120, height / 2 + 45, 40, 20).build());
        }

        Kingdom current = ClientRaceCache.kingdom();
        KingdomRank rank = ClientRaceCache.kingdomRank();
        if (current != null) {
            if (rank != null && rank.canInvite()) {
                addRenderableWidget(Button.builder(
                                Component.translatable("screen.ardalegacy.kingdom.sethome"),
                                button -> action("sethome", null))
                        .bounds(width / 2 - 160, height / 2 + 70, 100, 20).build());
            }
            if (rank != null && rank.getsBonuses()) {
                addRenderableWidget(Button.builder(
                                Component.translatable("screen.ardalegacy.kingdom.home"),
                                button -> action("home", null))
                        .bounds(width / 2 - 55, height / 2 + 70, 100, 20).build());
            }
            if (rank != KingdomRank.KING) {
                addRenderableWidget(Button.builder(
                                Component.translatable("screen.ardalegacy.kingdom.leave"),
                                button -> action("leave", null))
                        .bounds(width / 2 + 50, height / 2 + 70, 110, 20).build());
            }
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                .bounds(width / 2 - 50, height / 2 + 96, 100, 20).build());
    }

    private void join(Kingdom kingdom) {
        if (ClientRaceCache.kingdom() != null) {
            return;
        }
        action("join", kingdom.id());
    }

    private void action(String action, String target) {
        ArdaNetwork.sendToServer(new C2SKingdomAction(action, target));
        onClose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.fill(width / 2 - 180, height / 2 - 118, width / 2 + 180, height / 2 + 124, 0xCC101010);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 108, 0xFFFFFF);
        if (PAGES > 1) {
            graphics.drawCenteredString(font,
                    Component.translatable("screen.ardalegacy.kingdom.page", page + 1, PAGES),
                    width / 2, height / 2 + 51, 0xAAAAAA);
        }
        Kingdom current = ClientRaceCache.kingdom();
        Component status = current == null
                ? Component.translatable("screen.ardalegacy.kingdom.none")
                : Component.translatable("screen.ardalegacy.kingdom.belongs",
                Component.translatable(current.translationKey()),
                Component.translatable(ClientRaceCache.kingdomRank().translationKey()),
                ClientRaceCache.kingdomMemberCount());
        graphics.drawCenteredString(font, status, width / 2, height / 2 - 96, 0xFFFFCC33);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }
}
