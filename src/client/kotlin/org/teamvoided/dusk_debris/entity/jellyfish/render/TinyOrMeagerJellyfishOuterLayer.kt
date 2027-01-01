package org.teamvoided.dusk_debris.entity.jellyfish.render

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.LivingEntityRenderer
import net.minecraft.client.renderer.entity.RenderLayerParent
import net.minecraft.client.renderer.entity.layers.RenderLayer
import net.minecraft.resources.ResourceLocation
import org.teamvoided.dusk_debris.entity.jellyfish.AmbientJellyfishEntity
import org.teamvoided.dusk_debris.entity.jellyfish.model.AbstractJellyfishModel
import org.teamvoided.dusk_debris.entity.jellyfish.model.BasicJellyfishModel
import org.teamvoided.dusk_debris.entity.jellyfish.model.ModestJellyfishModel

class TinyOrMeagerJellyfishOuterLayer(
    renderLayerParent: RenderLayerParent<AmbientJellyfishEntity, AbstractJellyfishModel<AmbientJellyfishEntity>>,
    val tinyTexture: ResourceLocation,
    val tinyModel: BasicJellyfishModel<AmbientJellyfishEntity>,
    val modestTexture: ResourceLocation,
    val modestModel: ModestJellyfishModel<AmbientJellyfishEntity>,
) : RenderLayer<AmbientJellyfishEntity, AbstractJellyfishModel<AmbientJellyfishEntity>>(renderLayerParent) {
    override fun render(
        poseStack: PoseStack,
        multiBufferSource: MultiBufferSource,
        light: Int, //i
        jellyfish: AmbientJellyfishEntity,
        limbAngle: Float, //f
        limbDistance: Float, //g
        tickDelta: Float, //h
        ageInTicks: Float, //j
        headYaw: Float, //k
        headPitch: Float //l
    ) {
        val minecraft = Minecraft.getInstance()
        val onlyGlow = minecraft.shouldEntityAppearGlowing(jellyfish) && jellyfish.isInvisible
        if (!jellyfish.isInvisible || onlyGlow) {
            val texture: ResourceLocation
            val model: AbstractJellyfishModel<AmbientJellyfishEntity>
            if (jellyfish.isModest()) {
                texture = modestTexture
                model = modestModel
            } else {
                texture = tinyTexture
                model = tinyModel
            }

            val vertexConsumer: VertexConsumer
            if (onlyGlow) {
                vertexConsumer = multiBufferSource.getBuffer(RenderType.outline(texture))
            } else {
                vertexConsumer = multiBufferSource.getBuffer(RenderType.entityTranslucent(texture))
            }

            parentModel.copyPropertiesTo(model)
            model.prepareMobModel(jellyfish, limbAngle, limbDistance, tickDelta)
            model.setupAnim(jellyfish, limbAngle, limbDistance, ageInTicks, headYaw, headPitch)
            model.renderToBuffer(
                poseStack,
                vertexConsumer,
                light,
                LivingEntityRenderer.getOverlayCoords(jellyfish, 0f)
            )
        }
    }
}
