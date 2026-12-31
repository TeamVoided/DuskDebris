package org.teamvoided.dusk_debris.entity.jellyfish.render

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.LivingEntityRenderer
import net.minecraft.client.renderer.entity.RenderLayerParent
import net.minecraft.client.renderer.entity.layers.RenderLayer
import net.minecraft.resources.ResourceLocation
import org.teamvoided.dusk_debris.entity.jellyfish.AbstractJellyfishEntity
import org.teamvoided.dusk_debris.entity.jellyfish.model.AbstractJellyfishModel

class JellyfishOuterLayer<T : AbstractJellyfishEntity, M : AbstractJellyfishModel<T>>(
    renderLayerParent: RenderLayerParent<T, M>,
    val texture: ResourceLocation,
    val model: M
) : RenderLayer<T, M>(renderLayerParent) {
    override fun render(
        poseStack: PoseStack,
        multiBufferSource: MultiBufferSource,
        light: Int, //i
        jellyfish: T,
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
            val vertexConsumer: VertexConsumer
            if (onlyGlow) {
                vertexConsumer = multiBufferSource.getBuffer(RenderType.outline(texture))
            } else {
                vertexConsumer = multiBufferSource.getBuffer(RenderType.entityTranslucent(texture))
            }

            this.parentModel.copyPropertiesTo(this.model)
            this.model.prepareMobModel(jellyfish, limbAngle, limbDistance, tickDelta)
            this.model.setupAnim(jellyfish, limbAngle, limbDistance, ageInTicks, headYaw, headPitch)
            this.model.renderToBuffer(
                poseStack,
                vertexConsumer,
                light,
                LivingEntityRenderer.getOverlayCoords(jellyfish, 0f)
            )
        }
    }
}
