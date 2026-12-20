package org.teamvoided.dusk_debris.entity.jellyfish

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.resources.ResourceLocation
import org.teamvoided.dusk_debris.DuskDebris
import org.teamvoided.dusk_debris.entity.BrainInfoRenderer
import org.teamvoided.dusk_debris.entity.DuskEntityModelLayers
import org.teamvoided.dusk_debris.entity.MarrowmawEntity
import org.teamvoided.dusk_debris.entity.jellyfish.model.TinyJellyfishModel

class TinyJellyfishEntityRenderer(context: EntityRendererProvider.Context) :
    MobRenderer<TinyJellyfishEntity, TinyJellyfishModel>(
        context,
        TinyJellyfishModel(context.bakeLayer(DuskEntityModelLayers.TINY_JELLYFISH)),
        0.125f
    ), BrainInfoRenderer<TinyJellyfishEntity> {

    init {
        //this.addLayer(TinyJellyfishMembraneFeatureRenderer(this, context.modelSet))
    }

    override fun render(
        jellyfishEntity: TinyJellyfishEntity,
        yaw: Float, tickDelta: Float,
        poseStack: PoseStack, bufferSource: MultiBufferSource,
        light: Int,
    ) {
        super.render(jellyfishEntity, yaw, tickDelta, poseStack, bufferSource, light)
        renderBrainInfo(jellyfishEntity, tickDelta, poseStack, bufferSource, light, entityRenderDispatcher, font)
    }

    override fun getTextureLocation(entity: TinyJellyfishEntity): ResourceLocation = TEXTURE_OUTER

    companion object {
        val TEXTURE_CORE: ResourceLocation = DuskDebris.id("textures/entity/jellyfish/tiny_jellyfish_core.png")
        val TEXTURE_OUTER: ResourceLocation = DuskDebris.id("textures/entity/jellyfish/tiny_jellyfish.png")
    }
}