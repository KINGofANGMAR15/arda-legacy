package com.fizik.ardalegacy.client;

import com.fizik.ardalegacy.race.RingItem;
import com.fizik.ardalegacy.race.Appearance;
import com.fizik.ardalegacy.race.RaceCapability;
import com.fizik.ardalegacy.race.RaceData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/**
 * Draws a thin coloured band around the right wrist for the equipped ring.
 */
public final class RingCurioRenderer implements ICurioRenderer {
    private static final ResourceLocation WHITE =
            new ResourceLocation("ardalegacy", "textures/entity/ring_band.png");
    private static final ModelPart BAND = createBand();

    private static ModelPart createBand() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("band",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-3.25F, 7.6F, -2.25F, 4.5F, 0.7F, 4.5F),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 16, 16).bakeRoot();
    }

    @Override
    public <T extends LivingEntity, M extends net.minecraft.client.model.EntityModel<T>> void render(
            ItemStack stack, SlotContext slotContext, PoseStack poseStack,
            RenderLayerParent<T, M> renderLayerParent, MultiBufferSource buffer,
            int packedLight, float limbSwing, float limbSwingAmount, float partialTicks,
            float ageInTicks, float netHeadYaw, float headPitch) {
        if (!(stack.getItem() instanceof RingItem ringItem)
                || !"ring".equals(slotContext.identifier())
                || !(slotContext.entity() instanceof Player)
                || !(renderLayerParent.getModel() instanceof PlayerModel<?> model)) {
            return;
        }
        if (slotContext.entity() instanceof Player wearer) {
            RaceData data = RaceCapability.get(wearer);
            if (data != null && data.getAppearance() == Appearance.NAZGUL_INVISIBLE) {
                return;
            }
        }

        int color = ringItem.ring().gemColor();
        float red = ((color >> 16) & 0xFF) / 255.0F;
        float green = ((color >> 8) & 0xFF) / 255.0F;
        float blue = (color & 0xFF) / 255.0F;

        poseStack.pushPose();
        model.rightArm.translateAndRotate(poseStack);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entitySolid(WHITE));
        BAND.render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, red, green, blue, 1.0F);
        poseStack.popPose();
    }
}
