package com.fizik.ardalegacy.item;

import com.fizik.ardalegacy.ArdaLegacy;
import com.fizik.ardalegacy.gear.GearPiece;
import com.fizik.ardalegacy.race.RaceCapability;
import com.fizik.ardalegacy.race.RaceData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class ArdaArmorItem extends ArmorItem {
    private final GearPiece piece;

    public ArdaArmorItem(GearPiece piece, ArmorMaterial material, Properties properties) {
        super(material, piece.kind().armorType(), properties);
        this.piece = piece;
    }

    public GearPiece piece() {
        return piece;
    }

    public boolean allowedBy(Player player) {
        if (!piece.set().isRoleSet()) {
            return true;
        }
        RaceData data = RaceCapability.get(player);
        return data != null && data.getSpecialRole() == piece.set().role();
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        String layer = slot == EquipmentSlot.LEGS ? "_layer_2" : "_layer_1";
        return ArdaLegacy.MOD_ID + ":textures/models/armor/" + piece.set().id() + layer + ".png";
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(piece.set().translationKey()).withStyle(ChatFormatting.DARK_GRAY));
        if (piece.set().isRoleSet()) {
            tooltip.add(Component.translatable("tooltip.ardalegacy.gear.role",
                            Component.translatable(piece.set().role().translationKey()))
                    .withStyle(ChatFormatting.DARK_RED));
        }
    }
}
