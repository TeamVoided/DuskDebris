package org.teamvoided.dusk_debris.entity.jellyfish

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.Util
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.MobRenderer
import net.minecraft.core.Direction
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.Block.box
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import org.teamvoided.dusk_debris.DuskDebris
import org.teamvoided.dusk_debris.entity.BrainInfoRenderer
import org.teamvoided.dusk_debris.entity.DuskEntityModelLayers
import org.teamvoided.dusk_debris.entity.jellyfish.JellyfishEntity.Companion.jellyfishType
import org.teamvoided.dusk_debris.entity.jellyfish.JellyfishEntity.JellyfishType
import org.teamvoided.dusk_debris.entity.jellyfish.model.JellyfishModel
import java.util.function.BiFunction

class JellyfishEntityRenderer(val context: EntityRendererProvider.Context) :
    MobRenderer<JellyfishEntity, JellyfishModel>(
        context,
        JellyfishModel(context.bakeLayer(DuskEntityModelLayers.TINY_JELLYFISH)),
        0.125f
    ), BrainInfoRenderer<JellyfishEntity> {

    init {
        //this.addLayer(TinyJellyfishMembraneFeatureRenderer(this, context.modelSet))
    }

    val tinyModel = JellyfishModel(context.bakeLayer(DuskEntityModelLayers.TINY_JELLYFISH))
    //val modestModel
    //val modestTallModel
    val heftyModel = JellyfishModel(context.bakeLayer(DuskEntityModelLayers.HEFTY_JELLYFISH))

    override fun render(
        jellyfish: JellyfishEntity,
        yaw: Float, tickDelta: Float,
        poseStack: PoseStack, bufferSource: MultiBufferSource,
        light: Int,
    ) {
        this.model = when (val type = jellyfish.jellyfishTypeOrBossPhase.jellyfishType()) {

            JellyfishType.MODEST,        JellyfishType.TINY, JellyfishType.MEAGER -> tinyModel
            //JellyfishType.VOLATILE_CORE -> MODEST_CORE_TEXTURE //uses modest inner model
            //JellyfishType.MODEST -> modestModel
            //JellyfishType.VOLATILE, JellyfishType.CRACKLE -> modestTallModel
            JellyfishType.HEFTY, JellyfishType.CHARGER -> heftyModel
            else -> type.err("render")
        }

        super.render(jellyfish, yaw, tickDelta, poseStack, bufferSource, light)
        renderBrainInfo(jellyfish, tickDelta, poseStack, bufferSource, light, entityRenderDispatcher, font)
    }

    override fun getTextureLocation(jellyfish: JellyfishEntity): ResourceLocation? {
        return OUTER_TEXTURE_BY_TYPE.apply(jellyfish.jellyfishTypeOrBossPhase)
    }

    companion object {
        private fun texture(string: String): ResourceLocation = DuskDebris.id("textures/entity/jellyfish/$string.png")

       private val TINY_CORE_TEXTURE: ResourceLocation = texture("tiny_jellyfish_core")
       private val TINY_TEXTURE: ResourceLocation = texture("tiny_jellyfish")

       private val MODEST_CORE_TEXTURE: ResourceLocation = texture("modest_jellyfish_core")
       private val MODEST_TEXTURE: ResourceLocation = texture("modest_jellyfish")
       private val MODEST_TALL_TEXTURE: ResourceLocation = texture("modest_tall_jellyfish")

       private val HEFTY_CORE_TEXTURE: ResourceLocation = texture("hefty_jellyfish_core")
       private val HEFTY_TEXTURE: ResourceLocation = texture("hefty_jellyfish")

        val OUTER_TEXTURE_BY_TYPE: java.util.function.Function<Byte, ResourceLocation?> =
            Util.memoize {
                when (val type = it.jellyfishType()) {
                    JellyfishType.TINY, JellyfishType.MEAGER -> TINY_TEXTURE
                    JellyfishType.VOLATILE_CORE -> MODEST_CORE_TEXTURE //uses modest inner model
                    JellyfishType.MODEST -> MODEST_TEXTURE
                    JellyfishType.VOLATILE, JellyfishType.CRACKLE -> MODEST_TALL_TEXTURE
                    JellyfishType.HEFTY, JellyfishType.CHARGER -> HEFTY_TEXTURE
                    else -> type.err("OUTER_TEXTURE_BY_TYPE")
                }
            }
        val INNER_TEXTURE_BY_TYPE: java.util.function.Function<Byte, ResourceLocation?> =
            Util.memoize {
                when (val type = it.jellyfishType()) {
                    JellyfishType.TINY -> TINY_CORE_TEXTURE
                    JellyfishType.VOLATILE -> MODEST_CORE_TEXTURE
                    JellyfishType.CHARGER -> HEFTY_CORE_TEXTURE
                    JellyfishType.MEAGER, JellyfishType.MODEST, JellyfishType.VOLATILE_CORE, JellyfishType.HEFTY, JellyfishType.CRACKLE -> null
                    else -> type.err("INNER_TEXTURE_BY_TYPE")
                }
            }
    }
}