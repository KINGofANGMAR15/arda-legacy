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
        float width = RaceSize.widthScale(data, bear, ArdaConfig.trollSizeScale());
        float height = RaceSize.heightScale(data, bear, ArdaConfig.trollSizeScale());
        if (width == 1.0f && height == 1.0f) {
            return;
        }
        event.setNewSize(event.getNewSize().scale(width, height));
        event.setNewEyeHeight(event.getNewEyeHeight() * height);
    }
}
