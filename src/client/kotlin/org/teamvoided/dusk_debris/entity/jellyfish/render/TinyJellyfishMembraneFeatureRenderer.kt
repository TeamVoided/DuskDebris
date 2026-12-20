//package org.teamvoided.dusk_debris.entity.jellyfish.tiny.render
//
//import com.mojang.blaze3d.vertex.PoseStack
//import net.minecraft.client.Minecraft
//import net.minecraft.client.model.geom.EntityModelSet
//import net.minecraft.client.renderer.MultiBufferSource
//import net.minecraft.client.renderer.RenderType
//import net.minecraft.client.renderer.entity.LivingEntityRenderer
//import net.minecraft.client.renderer.entity.RenderLayerParent
//import net.minecraft.client.renderer.entity.layers.RenderLayer
//import org.teamvoided.dusk_debris.entity.DuskEntityModelLayers
//import org.teamvoided.dusk_debris.entity.jellyfish.TinyJellyfishEntity
//import org.teamvoided.dusk_debris.entity.jellyfish.TinyJellyfishEntityRenderer
//
//class TinyJellyfishMembraneFeatureRenderer(
//    context: RenderLayerParent<TinyJellyfishEntity, TinyJellyfishCoreModel>,
//    loader: EntityModelSet
//) : RenderLayer<TinyJellyfishEntity, TinyJellyfishCoreModel>(context) {
//    private val model = TinyEnemyJellyfishModel(loader.bakeLayer(DuskEntityModelLayers.TINY_JELLYFISH_MESOGLEA))
//
//    override fun render(
//        matrices: PoseStack,
//        vertexConsumers: MultiBufferSource,
//        light: Int, //i
//        entity: TinyJellyfishEntity,
//        limbAngle: Float, //f
//        limbDistance: Float, //g
//        tickDelta: Float, //h
//        age: Float, //j
//        headYaw: Float, //k
//        headPitch: Float //l
//    ) {
//        val minecraftClient = Minecraft.getInstance()
//        val bl = minecraftClient.shouldEntityAppearGlowing(entity) && entity.isInvisible
//        if (!entity.isInvisible || bl) {
//            val vertexConsumer = if (bl) {
//                vertexConsumers.getBuffer(RenderType.outline(TinyJellyfishEntityRenderer.TEXTURE_OUTER))
//            } else {
//                vertexConsumers.getBuffer(RenderType.entityTranslucent(TinyJellyfishEntityRenderer.TEXTURE_OUTER))
//            }
//
//            this.parentModel.copyPropertiesTo(this.model)
//            model.prepareMobModel(entity, limbAngle, limbDistance, tickDelta)
//            model.setupAnim(entity, limbAngle, limbDistance, age, headYaw, headPitch)
//            model.renderToBuffer(matrices, vertexConsumer, light, LivingEntityRenderer.getOverlayCoords(entity, 0.0f))
//        }
//    }
//}