package org.teamvoided.dusk_debris.entity.marrowmaw

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.resources.ResourceLocation
import org.teamvoided.dusk_debris.DuskDebris.id
import org.teamvoided.dusk_debris.entity.BrainInfoRenderer
import org.teamvoided.dusk_debris.entity.DuskEntityModelLayers
import org.teamvoided.dusk_debris.entity.MarrowmawEntity

class MarrowmawRenderer(context: EntityRendererProvider.Context) :
    MobRenderer<MarrowmawEntity, MarrowmawModel>(
        context,
        MarrowmawModel(context.bakeLayer(DuskEntityModelLayers.MARROWMAW)),
        1f
    ), BrainInfoRenderer<MarrowmawEntity> {
    val adultModel: MarrowmawModel = MarrowmawModel(context.bakeLayer(DuskEntityModelLayers.MARROWMAW))
    val babyModel: MarrowmawModel = MarrowmawModel(context.bakeLayer(DuskEntityModelLayers.MAWLING))

    override fun render(
        marrowmaw: MarrowmawEntity,
        yaw: Float, tickDelta: Float,
        poseStack: PoseStack, bufferSource: MultiBufferSource,
        light: Int,
    ) {
        this.model = if (marrowmaw.isBaby) babyModel else adultModel
        super.render(marrowmaw, yaw, tickDelta, poseStack, bufferSource, light)
        renderBrainInfo(marrowmaw, tickDelta, poseStack, bufferSource, light, entityRenderDispatcher, font)
    }

    override fun getTextureLocation(entity: MarrowmawEntity): ResourceLocation =
        if (entity.isBaby) BABY_TEXTURE else TEXTURE

    companion object {
        private val TEXTURE: ResourceLocation = id("textures/entity/marrowmaw/marrowmaw.png")
        private val BABY_TEXTURE: ResourceLocation = id("textures/entity/marrowmaw/mawling.png")
    }
}