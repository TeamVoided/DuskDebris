package org.teamvoided.dusk_debris.entity.raccoon

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.EntityAttachment.NAME_TAG
import net.minecraft.world.entity.ai.Brain
import org.teamvoided.dusk_debris.entity.BrainInfoRenderer
import org.teamvoided.dusk_debris.entity.DuskEntityModelLayers

class RaccoonEntityRenderer(ctx: EntityRendererProvider.Context) : MobRenderer<RaccoonEntity, RaccoonEntityModel>(
    ctx, RaccoonEntityModel(ctx.bakeLayer(DuskEntityModelLayers.RACCOON)), 0.55F
), BrainInfoRenderer<RaccoonEntity> {

    init {
        addLayer(RaccoonEyesFeatureRenderer(this))
        addLayer(RaccoonEntityHeldItemFeatureRenderer(this, ctx.itemInHandRenderer))
    }

    override fun render(
        raccoon: RaccoonEntity,
        yaw: Float, tickDelta: Float,
        poseStack: PoseStack, bufferSource: MultiBufferSource,
        light: Int,
    ) {
        super.render(raccoon, yaw, tickDelta, poseStack, bufferSource, light)
        renderBrainInfo(raccoon, tickDelta, poseStack, bufferSource, light, entityRenderDispatcher, font)
    }

    override fun getTextureLocation(raccoon: RaccoonEntity): ResourceLocation {
        return if (raccoon.isSleeping)
            raccoon.variant.value().sleepingTexture
        else
            raccoon.variant.value().texture
    }

}