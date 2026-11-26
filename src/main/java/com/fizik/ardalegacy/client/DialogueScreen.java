package com.fizik.ardalegacy.client;

import com.fizik.ardalegacy.network.C2SNpcAction;
import com.fizik.ardalegacy.network.ArdaNetwork;
import com.fizik.ardalegacy.network.S2COpenDialogue;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class DialogueScreen extends Screen {
    private final S2COpenDialogue dialogue;

    public DialogueScreen(S2COpenDialogue dialogue) {
        super(Component.translatable(dialogue.npcName()));
        this.dialogue = dialogue;
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 160;
        int top = 40;
        List<S2COpenDialogue.Option> options = dialogue.options();
        for (int i = 0; i < options.size(); i++) {
            S2COpenDialogue.Option option = options.get(i);
            addRenderableWidget(Button.builder(Component.translatable(option.labelKey()), button -> {
                if (!"close".equals(option.action())) {
                    ArdaNetwork.sendToServer(new C2SNpcAction(option.action(), option.value()));
                }
                onClose();
            }).bounds(left + 50, top + 150 + i * 22, 220, 20).build());
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int left = this.width / 2 - 160;
        int top = 40;
        graphics.fill(left, top, left + 320, top + 220, 0xE0101010);
        graphics.drawCenteredString(this.font, Component.translatable(dialogue.npcName()),
                this.width / 2, top + 10, 0xFFE7C65A);
        graphics.drawCenteredString(this.font, Component.translatable(dialogue.roleKey()),
                this.width / 2, top + 24, 0xFFB0B0B0);
        int y = top + 44;
        for (var line : this.font.split(Component.translatable(dialogue.textKey()), 280)) {
            graphics.drawString(this.font, line, left + 20, y, 0xFFFFFFFF, false);
            y += 10;
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
