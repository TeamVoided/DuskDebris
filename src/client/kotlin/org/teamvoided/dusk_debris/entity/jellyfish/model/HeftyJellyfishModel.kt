package org.teamvoided.dusk_debris.entity.jellyfish.model

import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.client.model.geom.builders.PartDefinition
import org.teamvoided.dusk_debris.entity.jellyfish.HeftyJellyfishEntity
import org.teamvoided.dusk_debris.entity.jellyfish.animation.TinyJellyfishAnimation

class HeftyJellyfishModel(root: ModelPart) : AbstractJellyfishModel<HeftyJellyfishEntity>(root) {

    override fun setupAnim(
        jellyfish: HeftyJellyfishEntity,
        limbAngle: Float,
        limbDistance: Float,
        ageInTicks: Float,
        headYaw: Float,
        headPitch: Float
    ) {
        root().allParts.forEach(ModelPart::resetPose)
        animate(jellyfish.idleAnimationState, TinyJellyfishAnimation.IDLE, ageInTicks, 1f)
    }

    companion object {
        fun heftyInnerModelData(): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val root = meshDefinition.root

            val jellyfish = root.addOrReplaceChild(
                "jellyfish",
                CubeListBuilder.create(),
                PartPose.offset(0f, 24f, 0f)
            )

            jellyfish.addOrReplaceChild(
                "core",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-8f, -16f, -8f, 16f, 16f, 16f),
                PartPose.ZERO
            )
            return LayerDefinition.create(meshDefinition, 16 * 4, 16 * 2)
        }

        fun heftyOuterModelData(): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val root = meshDefinition.root


            val jellyfish: PartDefinition = root.addOrReplaceChild(
                "jellyfish",
                CubeListBuilder.create(),
                PartPose.offset(0f, 24f, 0f)
            )

            val membrane = jellyfish.addOrReplaceChild(
                "membrane",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-16f, -32f, -16f, 32f, 32f, 32f),
                PartPose.ZERO
            )

            membrane.addOrReplaceChild(
                "membrane_extra",
                CubeListBuilder.create()
                    .texOffs(16, 64)
                    .addBox(-27f, 0f, 3f, 24f, 4f, 24f),
                PartPose.offset(15f, 0f, -15f)
            )

            jellyfish.addOrReplaceChild(
                "tendrils_east",
                CubeListBuilder.create()
                    .texOffs(40, 68)
                    .addBox(0f, 0f, -12f, 0f, 8f, 24f),
                PartPose.offset(-8f, 0f, 0f)
            )

            jellyfish.addOrReplaceChild(
                "tendrils_north",
                CubeListBuilder.create()
                    .texOffs(40, 92)
                    .addBox(-12f, 0f, 0f, 24f, 8f, 0f),
                PartPose.offset(0f, 0f, -8f)
            )

            jellyfish.addOrReplaceChild(
                "tendrils_west",
                CubeListBuilder.create()
                    .texOffs(40, 68)
                    .addBox(0f, 0f, -12f, 0f, 8f, 24f),
                PartPose.offset(8f, 0f, 0f)
            )

            jellyfish.addOrReplaceChild(
                "tendrils_south",
                CubeListBuilder.create()
                    .texOffs(40, 92)
                    .addBox(-12f, 0f, 0f, 24f, 8f, 0f),
                PartPose.offset(0f, 0f, 8f)
            )

            return LayerDefinition.create(meshDefinition, 128, 128)
        }
    }
}