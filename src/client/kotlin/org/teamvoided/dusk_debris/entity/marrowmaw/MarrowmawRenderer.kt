package org.teamvoided.dusk_debris.entity.marrowmaw

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.resources.ResourceLocation
import org.teamvoided.dusk_debris.DuskDebris.id
import org.teamvoided.dusk_debris.entity.DuskEntityModelLayers
import org.teamvoided.dusk_debris.entity.MarrowmawEntity

class MarrowmawRenderer(context: EntityRendererProvider.Context) :
    MobRenderer<MarrowmawEntity, MarrowmawModel>(
        context,
        MarrowmawModel(context.bakeLayer(DuskEntityModelLayers.MARROWMAW)),
        1f
    ) {
    val adultModel: MarrowmawModel = MarrowmawModel(context.bakeLayer(DuskEntityModelLayers.MARROWMAW))
    val babyModel: MarrowmawModel = MarrowmawModel(context.bakeLayer(DuskEntityModelLayers.MAWLING))

    override fun render(
        livingEntity: MarrowmawEntity,
        f: Float,
        g: Float,
        poseStack: PoseStack,
        multiBufferSource: MultiBufferSource,
        i: Int
    ) {
        this.model = if (livingEntity.isBaby) babyModel else adultModel
        super.render(livingEntity, f, g, poseStack, multiBufferSource, i)
    }

    override fun getTextureLocation(entity: MarrowmawEntity): ResourceLocation =
        if (entity.isBaby) BABY_TEXTURE else TEXTURE

    companion object {
        private val TEXTURE: ResourceLocation = id("textures/entity/marrowmaw/marrowmaw.png")
        private val BABY_TEXTURE: ResourceLocation = id("textures/entity/marrowmaw/mawling.png")
    }
}