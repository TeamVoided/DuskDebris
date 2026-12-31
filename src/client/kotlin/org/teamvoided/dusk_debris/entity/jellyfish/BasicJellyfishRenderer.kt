package org.teamvoided.dusk_debris.entity.jellyfish

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.resources.ResourceLocation
import org.teamvoided.dusk_debris.entity.DuskEntityModelLayers
import org.teamvoided.dusk_debris.entity.jellyfish.model.BasicJellyfishModel
import org.teamvoided.dusk_debris.entity.jellyfish.render.TinyOrMeagerJellyfishOuterLayer

class BasicJellyfishRenderer(context: EntityRendererProvider.Context) :
    AbstractJellyfishRenderer<BasicJellyfishEntity, BasicJellyfishModel>(
        context,
        BasicJellyfishModel(context.bakeLayer(DuskEntityModelLayers.TINY_JELLYFISH)),
        0.125f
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

    val tinyModel: BasicJellyfishModel = BasicJellyfishModel(context.bakeLayer(DuskEntityModelLayers.TINY_JELLYFISH))
    val modestModel: BasicJellyfishModel = BasicJellyfishModel(context.bakeLayer(DuskEntityModelLayers.MAWLING))

    override fun render(
        jellyfish: BasicJellyfishEntity,
        yaw: Float,
        tickDelta: Float,
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        light: Int
    ) {
        super.render(jellyfish, yaw, tickDelta, poseStack, bufferSource, light)
    }


    override fun getTextureLocation(entity: BasicJellyfishEntity): ResourceLocation = TINY_TEXTURE

    companion object {
        private val TINY_TEXTURE: ResourceLocation = texture("tiny_jellyfish")
        private val TINY_CORE_TEXTURE: ResourceLocation = texture("tiny_jellyfish_core")
    }
}