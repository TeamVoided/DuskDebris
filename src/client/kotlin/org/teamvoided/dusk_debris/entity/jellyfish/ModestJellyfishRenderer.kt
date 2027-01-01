package org.teamvoided.dusk_debris.entity.jellyfish

import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.resources.ResourceLocation
import org.teamvoided.dusk_debris.entity.DuskEntityModelLayers
import org.teamvoided.dusk_debris.entity.jellyfish.model.ModestJellyfishModel
import org.teamvoided.dusk_debris.entity.jellyfish.render.JellyfishOuterLayer

class ModestJellyfishRenderer(context: EntityRendererProvider.Context) :
    AbstractJellyfishRenderer<AbstractJellyfishEntity, ModestJellyfishModel<AbstractJellyfishEntity>>(
        context,
        ModestJellyfishModel(context.bakeLayer(DuskEntityModelLayers.MODEST_JELLYFISH_CORE)),
        0.5f
    ) {
    init {
        this.addLayer(
            JellyfishOuterLayer(
                this,
                MODEST_TEXTURE,
                ModestJellyfishModel(context.modelSet.bakeLayer(DuskEntityModelLayers.MODEST_JELLYFISH))
            )
        )
    }


    override fun getTextureLocation(entity: AbstractJellyfishEntity): ResourceLocation = MODEST_CORE_TEXTURE

    companion object {
        val MODEST_TEXTURE: ResourceLocation = texture("hefty_jellyfish")
        val MODEST_CORE_TEXTURE: ResourceLocation = texture("hefty_jellyfish_core")
    }
}