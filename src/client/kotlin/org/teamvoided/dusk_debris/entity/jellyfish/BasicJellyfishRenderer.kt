package org.teamvoided.dusk_debris.entity.jellyfish

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.resources.ResourceLocation
import org.teamvoided.dusk_debris.entity.DuskEntityModelLayers
import org.teamvoided.dusk_debris.entity.jellyfish.model.BasicJellyfishModel
import org.teamvoided.dusk_debris.entity.jellyfish.render.TinyOrMeagerJellyfishOuterLayer

class BasicJellyfishRenderer(context: EntityRendererProvider.Context) :
    AbstractJellyfishRenderer<AmbientJellyfishEntity, BasicJellyfishModel>(
        context,
        BasicJellyfishModel(context.bakeLayer(DuskEntityModelLayers.TINY_JELLYFISH)),
        TINY_SHADOW_RADIUS
    ) {

    init {
        this.addLayer(
            TinyOrMeagerJellyfishOuterLayer(
                this,
                TINY_CORE_TEXTURE,
                BasicJellyfishModel(context.modelSet.bakeLayer(DuskEntityModelLayers.TINY_JELLYFISH)),
                MODEST_CORE_TEXTURE,
                BasicJellyfishModel(context.modelSet.bakeLayer(DuskEntityModelLayers.MODEST_JELLYFISH))
            )
        )
    }

    override fun render(
        jellyfish: AmbientJellyfishEntity,
        yaw: Float,
        tickDelta: Float,
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        light: Int
    ) {
        shadowRadius = if (jellyfish.isModest()) else TINY_SHADOW_RADIUS
        super.render(jellyfish, yaw, tickDelta, poseStack, bufferSource, light)
    }


    override fun getTextureLocation(entity: AmbientJellyfishEntity): ResourceLocation = TINY_TEXTURE

    companion object {
        private val TINY_SHADOW_RADIUS = 0.5f/2
        private val TINY_TEXTURE: ResourceLocation = texture("tiny_jellyfish")
        private val TINY_CORE_TEXTURE: ResourceLocation = texture("tiny_jellyfish_core")
    }
}