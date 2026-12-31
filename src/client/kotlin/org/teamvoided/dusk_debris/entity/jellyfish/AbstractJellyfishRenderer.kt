package org.teamvoided.dusk_debris.entity.jellyfish

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.resources.ResourceLocation
import org.teamvoided.dusk_debris.DuskDebris
import org.teamvoided.dusk_debris.entity.BrainInfoRenderer
import org.teamvoided.dusk_debris.entity.jellyfish.model.AbstractJellyfishModel

abstract class AbstractJellyfishRenderer<T : AbstractJellyfishEntity, M : AbstractJellyfishModel<T>>(
    val context: EntityRendererProvider.Context,
    entityModel: M,
    shadowSize: Float
) : MobRenderer<T, M>(context, entityModel, shadowSize), BrainInfoRenderer<T> {

    init {
        //this.addLayer(TinyJellyfishMembraneFeatureRenderer(this, context.modelSet))
    }

    override fun render(
        jellyfish: T,
        yaw: Float, tickDelta: Float,
        poseStack: PoseStack, bufferSource: MultiBufferSource,
        light: Int,
    ) {
        super.render(jellyfish, yaw, tickDelta, poseStack, bufferSource, light)
        renderBrainInfo(jellyfish, tickDelta, poseStack, bufferSource, light, entityRenderDispatcher, font)
    }

    companion object {
        const val TINY_SHADOW_RADIUS = 0.5f / 2
        const val MODEST_SHADOW_RADIUS = 1f / 2
        const val HEFTY_SHADOW_RADIUS = 2f / 2
        const val GIANT_SHADOW_RADIUS = 3f / 2

        fun texture(string: String): ResourceLocation = DuskDebris.id("textures/entity/jellyfish/$string.png")

        val MODEST_TEXTURE: ResourceLocation = texture("modest_jellyfish")
        val MODEST_TALL_TEXTURE: ResourceLocation = texture("modest_tall_jellyfish")
        val MODEST_CORE_TEXTURE: ResourceLocation = texture("modest_jellyfish_core")
    }
}