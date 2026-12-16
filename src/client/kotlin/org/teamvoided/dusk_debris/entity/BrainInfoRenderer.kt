package org.teamvoided.dusk_debris.entity

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRenderDispatcher
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.world.entity.EntityAttachment.NAME_TAG
import net.minecraft.world.entity.Mob

interface BrainInfoRenderer {
    fun <T : Mob> renderBrainInfo(
        mob: T,
        tickDelta: Float,
        poseStack: PoseStack,
        bufferSource: MultiBufferSource,
        light: Int,
        entityRenderDispatcher: EntityRenderDispatcher,
        font: Font
    ) {
        if (mob is DebugBrainInfo && !mob.hideDebug && mob.displayBrainData.isNotEmpty()) {
            val vec3 = mob.attachments.getNullable(NAME_TAG, 0, mob.getViewYRot(tickDelta)) ?: return
            poseStack.pushPose()
            poseStack.translate(vec3.x, vec3.y + 0.5, vec3.z)
            poseStack.mulPose(entityRenderDispatcher.cameraOrientation())
            poseStack.scale(0.025f, -0.025f, 0.025f)
            val matrix4f = poseStack.last().pose()
            val backgroundOp = Minecraft.getInstance().options.getBackgroundOpacity(0.25f)
            val bgColor = (backgroundOp * 255.0f).toInt() shl 24

            for ((idx, text) in mob.displayBrainData.withIndex()) {
                val yOffset = (idx + 1) * -10f
                val xOffset = -font.width(text) / 2f
                font.drawInBatch( // background
                    text,
                    xOffset, yOffset,
                    553648127, false,
                    matrix4f, bufferSource, Font.DisplayMode.SEE_THROUGH,
                    bgColor, light
                )
                font.drawInBatch( // text
                    text,
                    xOffset, yOffset,
                    -1, false,
                    matrix4f, bufferSource, Font.DisplayMode.NORMAL,
                    0, light
                )
            }
            poseStack.popPose()
        }
    }
}