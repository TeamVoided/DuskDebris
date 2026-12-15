package org.teamvoided.dusk_debris.entity.marrowmaw

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.block.BlockRenderDispatcher
import net.minecraft.client.renderer.entity.LivingEntityRenderer
import net.minecraft.client.renderer.entity.RenderLayerParent
import net.minecraft.client.renderer.entity.layers.RenderLayer
import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.client.resources.model.BakedModel
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import org.teamvoided.dusk_debris.entity.MarrowmawEntity

@Environment(EnvType.CLIENT)
class MarrowmawRollingLayer(
    renderLayerParent: RenderLayerParent<MarrowmawEntity, MarrowmawModel>,
    private val blockRenderer: BlockRenderDispatcher
) : RenderLayer<MarrowmawEntity, MarrowmawModel>(renderLayerParent) {
    override fun render(
        poseStack: PoseStack,
        multiBufferSource: MultiBufferSource,
        i: Int,
        entity: MarrowmawEntity,
        f: Float,
        g: Float,
        h: Float,
        j: Float,
        k: Float,
        l: Float
    ) {
        if (entity.animationState == MarrowmawEntity.STATE_ROLL) {
            val minecraft = Minecraft.getInstance()
            val glowLayer = minecraft.shouldEntityAppearGlowing(entity) && entity.isInvisible
            if (!entity.isInvisible || glowLayer) {
                val blockState = if (entity.isBaby) BABY_ROLL_BLOCK else ADULT_ROLL_BLOCK
                val overlay = LivingEntityRenderer.getOverlayCoords(entity, 0f)
                val bakedModel = this.blockRenderer.getBlockModel(blockState)
                if (entity.isBaby) {
                    mawlingBlocks(poseStack, multiBufferSource, i, glowLayer, overlay, bakedModel)
                } else {

                }
            }
        }
    }

    private fun mawlingBlocks(
        poseStack: PoseStack,
        multiBufferSource: MultiBufferSource,
        i: Int,
        glowLayer: Boolean,
        overlay: Int,
        bakedModel: BakedModel
    ) {
        poseStack.pushPose()
        //poseStack.translate(0.2f, -0.35f, 0.5f)
        //poseStack.scale(-1f, -1f, 1f)
        //poseStack.rotateAround(Axis.YP.rotation(0f), 0f, 0.25f, 0f)
        this.renderBlock(poseStack, multiBufferSource, i, glowLayer, BABY_ROLL_BLOCK, overlay, bakedModel)
        poseStack.popPose()
    }

    private fun renderBlock(
        poseStack: PoseStack,
        multiBufferSource: MultiBufferSource,
        i: Int,
        glowLayer: Boolean,
        blockState: BlockState,
        j: Int,
        bakedModel: BakedModel
    ) {
        if (glowLayer) {
            this.blockRenderer.modelRenderer.renderModel(
                poseStack.last(),
                multiBufferSource.getBuffer(RenderType.outline(TextureAtlas.LOCATION_BLOCKS)),
                blockState, bakedModel, 0f, 0f, 0f, i, j
            )
        } else {
            this.blockRenderer.renderSingleBlock(blockState, poseStack, multiBufferSource, i, j)
        }
    }

    companion object {
        val BABY_ROLL_BLOCK: BlockState = Blocks.HEAVY_CORE.defaultBlockState()
        val ADULT_ROLL_BLOCK: BlockState = Blocks.STONE.defaultBlockState()
    }
}
