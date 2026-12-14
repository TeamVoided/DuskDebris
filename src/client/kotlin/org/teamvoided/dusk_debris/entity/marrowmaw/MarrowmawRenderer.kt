package org.teamvoided.dusk_debris.entity.marrowmaw

import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.resources.ResourceLocation
import org.teamvoided.dusk_debris.DuskDebris.id
import org.teamvoided.dusk_debris.entity.AntEntity
import org.teamvoided.dusk_debris.entity.DuskEntityModelLayers
import org.teamvoided.dusk_debris.entity.MarrowmawEntity
import org.teamvoided.dusk_debris.entity.ant.model.AntEntityModel
import org.teamvoided.dusk_debris.entity.ant.renderer.AntHeldItemFeatureRenderer

class MarrowmawRenderer(context: EntityRendererProvider.Context) :
    MobRenderer<MarrowmawEntity, MarrowmawModel>(
        context,
        MarrowmawModel(context.bakeLayer(DuskEntityModelLayers.MARROWMAW)),
        1.8f
    ) {

    init {    }

    override fun getTextureLocation(entity: MarrowmawEntity): ResourceLocation = TEXTURE

    companion object {
        private val TEXTURE: ResourceLocation = id("textures/entity/marrowmaw/marrowmaw.png")
    }
}