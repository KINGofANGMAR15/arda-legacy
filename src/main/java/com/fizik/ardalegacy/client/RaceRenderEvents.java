package com.fizik.ardalegacy.client;

import com.fizik.ardalegacy.ArdaLegacy;
import com.fizik.ardalegacy.config.ArdaConfig;
import com.fizik.ardalegacy.race.Appearance;
import com.fizik.ardalegacy.race.Race;
import com.fizik.ardalegacy.race.RaceCapability;
import com.fizik.ardalegacy.race.RaceData;
import com.fizik.ardalegacy.race.RaceSize;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Handles special-role size and visible form without touching the vanilla skin files. */
@Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID, value = Dist.CLIENT)
public final class RaceRenderEvents {
    private static final ResourceLocation BLACK_TEXTURE =
            new ResourceLocation(ArdaLegacy.MOD_ID, "textures/entity/nazgul_black.png");
    private static final ThreadLocal<Boolean> RENDERING = ThreadLocal.withInitial(() -> false);

    private RaceRenderEvents() {
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (ClientRaceCache.appearance() == Appearance.NAZGUL_INVISIBLE) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        if (RENDERING.get()) {
            return;
        }
        Player player = event.getEntity();
        RaceData data = RaceCapability.get(player);
        if (data == null || data.getRace() == null) {
            return;
        }
        boolean bear = data.getRace() == Race.BEORNING
                && data.getBearFormUntil() > player.level().getGameTime();
        float width = RaceSize.widthScale(data, bear, ArdaConfig.trollSizeScale());
        float height = RaceSize.heightScale(data, bear, ArdaConfig.trollSizeScale());
        PoseStack poseStack = event.getPoseStack();

        Appearance appearance = data.getAppearance();
        if (appearance == Appearance.NAZGUL_INVISIBLE) {
            event.setCanceled(true);
            return;
        }
        if (appearance == Appearance.NORMAL) {
            if (width != 1.0f || height != 1.0f) {
                poseStack.scale(width, height, width);
            }
            return;
        }

        PlayerRenderer renderer = event.getRenderer();
        AbstractClientPlayer clientPlayer = (AbstractClientPlayer) player;
        ResourceLocation texture = appearance == Appearance.NAZGUL_CLOAK
                ? BLACK_TEXTURE : clientPlayer.getSkinTextureLocation();
        RenderType layer = appearance == Appearance.NAZGUL_CLOAK
                ? RenderType.entitySolid(texture) : RenderType.entityTranslucent(texture);
        MultiBufferSource buffer = type -> event.getMultiBufferSource().getBuffer(layer);
        float red;
        float green;
        float blue;
        float alpha;
        switch (appearance) {
            case FAIR_FORM -> {
                red = 0.92f;
                green = 0.96f;
                blue = 1.0f;
                alpha = 0.48f;
            }
            case NAZGUL_SPIRIT -> {
                red = 0.55f;
                green = 0.82f;
                blue = 1.0f;
                alpha = 0.62f;
            }
            default -> {
                red = 1.0f;
                green = 1.0f;
                blue = 1.0f;
                alpha = 1.0f;
            }
        }

        RENDERING.set(true);
        try {
            poseStack.pushPose();
            poseStack.scale(width, height, width);
            com.mojang.blaze3d.systems.RenderSystem.setShaderColor(red, green, blue, alpha);
            renderer.render(clientPlayer, player.getYRot(), event.getPartialTick(),
                    poseStack, buffer, event.getPackedLight());
            com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
            poseStack.popPose();
        } finally {
            com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
            RENDERING.set(false);
        }
        event.setCanceled(true);
    }
}
