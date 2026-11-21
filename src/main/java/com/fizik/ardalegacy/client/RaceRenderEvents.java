package com.fizik.ardalegacy.client;

import com.fizik.ardalegacy.ArdaLegacy;
import com.fizik.ardalegacy.config.ArdaConfig;
import com.fizik.ardalegacy.race.Race;
import com.fizik.ardalegacy.race.RaceCapability;
import com.fizik.ardalegacy.race.RaceData;
import com.fizik.ardalegacy.race.RaceSize;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID, value = Dist.CLIENT)
public final class RaceRenderEvents {
    private RaceRenderEvents() {
    }

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        RaceData data = RaceCapability.get(player);
        if (data == null || data.getRace() == null) {
            return;
        }
        boolean bear = data.getRace() == Race.BEORNING
                && data.getBearFormUntil() > player.level().getGameTime();
        float scale = RaceSize.scaleFor(data.getRace(), bear, ArdaConfig.trollSizeScale());
        if (scale != 1.0f) {
            event.getPoseStack().scale(scale, scale, scale);
        }
    }
}
