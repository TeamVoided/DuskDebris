package org.teamvoided.dusk_debris.entity.jellyfish

import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.resources.ResourceLocation
import org.teamvoided.dusk_debris.entity.DuskEntityModelLayers
import org.teamvoided.dusk_debris.entity.jellyfish.model.HeftyJellyfishModel
import org.teamvoided.dusk_debris.entity.jellyfish.render.JellyfishOuterLayer

class HeftyJellyfishRenderer(context: EntityRendererProvider.Context) :
    AbstractJellyfishRenderer<HeftyJellyfishEntity, HeftyJellyfishModel>(
        context,
        HeftyJellyfishModel(context.bakeLayer(DuskEntityModelLayers.HEFTY_JELLYFISH_CORE)),
        0.5f
    ) {
    init {
        this.addLayer(
            JellyfishOuterLayer(
                this,
                HEFTY_TEXTURE,
                HeftyJellyfishModel(context.modelSet.bakeLayer(DuskEntityModelLayers.HEFTY_JELLYFISH))
            )
        )
    }


    override fun getTextureLocation(entity: HeftyJellyfishEntity): ResourceLocation = HEFTY_CORE_TEXTURE

    companion object {
        private val HEFTY_TEXTURE: ResourceLocation = texture("hefty_jellyfish")
        private val HEFTY_CORE_TEXTURE: ResourceLocation = texture("hefty_jellyfish_core")
    }
}