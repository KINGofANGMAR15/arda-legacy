package com.fizik.ardalegacy.race;

import com.fizik.ardalegacy.ArdaLegacy;
import com.fizik.ardalegacy.config.ArdaConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ArdaLegacy.MOD_ID)
public final class RaceSizeEvents {
    private RaceSizeEvents() {
    }

    @SubscribeEvent
    public static void onSize(EntityEvent.Size event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        RaceData data = RaceCapability.get(player);
        if (data == null || data.getRace() == null) {
            return;
        }
        boolean bear = data.getRace() == Race.BEORNING
                && data.getBearFormUntil() > player.level().getGameTime();
        float scale = RaceSize.scaleFor(data.getRace(), bear);
        if (data.getRace() == Race.TROLL) {
            scale *= (float) (ArdaConfig.trollSizeScale() / 1.25);
        }
        if (scale == 1.0f) {
            return;
        }
        event.setNewSize(event.getNewSize().scale(scale));
        event.setNewEyeHeight(event.getNewEyeHeight() * scale);
    }
}
