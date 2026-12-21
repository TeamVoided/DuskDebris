package org.teamvoided.dusk_debris.entity.jellyfish

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.resources.ResourceLocation
import org.teamvoided.dusk_debris.DuskDebris
import org.teamvoided.dusk_debris.entity.BrainInfoRenderer
import org.teamvoided.dusk_debris.entity.DuskEntityModelLayers
import org.teamvoided.dusk_debris.entity.jellyfish.model.JellyfishModel

class JellyfishEntityRenderer<T : JellyfishEntity>(val context: EntityRendererProvider.Context) :
    MobRenderer<T, JellyfishModel<T>>(
        context,
        JellyfishModel(context.bakeLayer(DuskEntityModelLayers.TINY_JELLYFISH)),
        0.125f
    ), BrainInfoRenderer<T> {

    init {
        //this.addLayer(TinyJellyfishMembraneFeatureRenderer(this, context.modelSet))
    }

    val tinyModel = JellyfishModel<T>(context.bakeLayer(DuskEntityModelLayers.TINY_JELLYFISH))
    val heftyModel = JellyfishModel<T>(context.bakeLayer(DuskEntityModelLayers.HEFTY_JELLYFISH))

    override fun render(
        jellyfish: T,
        yaw: Float, tickDelta: Float,
        poseStack: PoseStack, bufferSource: MultiBufferSource,
        light: Int,
    ) {
        this.model = when (jellyfish) {
            is TinyJellyfishEntity -> tinyModel
            is HeftyJellyfishEntity -> heftyModel
            else -> error("Unexpected entity type in jellyfish render, ${jellyfish.type}")
        }

        super.render(jellyfish, yaw, tickDelta, poseStack, bufferSource, light)
        renderBrainInfo(jellyfish, tickDelta, poseStack, bufferSource, light, entityRenderDispatcher, font)
    }

    override fun getTextureLocation(jellyfish: T): ResourceLocation = when (jellyfish) {
        is TinyJellyfishEntity -> TINY_TEXTURE
        is HeftyJellyfishEntity -> HEFTY_TEXTURE
        else -> error("Unexpected entity type in jellyfish render, ${jellyfish.type}")
    }

    companion object {
        private fun texture(string: String): ResourceLocation = DuskDebris.id("textures/entity/jellyfish/$string.png")
        val TINY_CORE_TEXTURE: ResourceLocation = texture("tiny_jellyfish_core")
        val TINY_TEXTURE: ResourceLocation = texture("tiny_jellyfish")
        val HEFTY_CORE_TEXTURE: ResourceLocation = texture("hefty_jellyfish_core")
        val HEFTY_TEXTURE: ResourceLocation = texture("hefty_jellyfish")
    }
}