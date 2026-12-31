package org.teamvoided.dusk_debris.entity.jellyfish.model

import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.client.model.geom.builders.PartDefinition
import org.teamvoided.dusk_debris.entity.jellyfish.BasicJellyfishEntity
import org.teamvoided.dusk_debris.entity.jellyfish.animation.TinyJellyfishAnimation

class BasicJellyfishModel(root: ModelPart) : AbstractJellyfishModel<BasicJellyfishEntity>(root) {
    override fun setupAnim(
        jellyfish: BasicJellyfishEntity,
        limbAngle: Float,
        limbDistance: Float,
        ageInTicks: Float,
        headYaw: Float,
        headPitch: Float
    ) {
        root().allParts.forEach(ModelPart::resetPose)
        core?.visible = jellyfish.hasCore
        animate(
            jellyfish.idleAnimationState,
            TinyJellyfishAnimation.IDLE,
            ageInTicks,
            if (jellyfish.panicking) 2f else 1f
        )
    }

    companion object {
        fun tinyInnerModelData(): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val partDefinition = meshDefinition.root

            val jellyfish: PartDefinition = partDefinition.addOrReplaceChild(
                "jellyfish",
                CubeListBuilder.create(),
                PartPose.offset(0f, 24f, 0f)
            )

            jellyfish.addOrReplaceChild(
                "core",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-2f, -2f, -2f, 4f, 4f, 4f),
                PartPose.offset(0f, -3f, 0f)
            )

            return LayerDefinition.create(meshDefinition, 4 * 4, 4 * 4)
        }

        fun tinyOuterModelData(): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val partDefinition = meshDefinition.root

            val jellyfish =
                partDefinition.addOrReplaceChild("jellyfish", CubeListBuilder.create(), PartPose.offset(0f, 24f, 0f))
            jellyfish.addOrReplaceChild(
                "membrane",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-4f, -8f, -4f, 8f, 8f, 8f),
                PartPose.ZERO
            )

            jellyfish.addOrReplaceChild(
                "membrane_extra",
                CubeListBuilder.create()
                    .texOffs(1, 16)
                    .addBox(-3f, 0f, -3f, 6f, 2f, 6f),
                PartPose.ZERO
            )

            jellyfish.addOrReplaceChild(
                "tendrils_north",
                CubeListBuilder.create()
                    .texOffs(13, 24)
                    .addBox(-3f, 0f, 0f, 6f, 6f, 0f),
                PartPose.offset(0f, 0f, -2f)
            )

            jellyfish.addOrReplaceChild(
                "tendrils_west",
                CubeListBuilder.create()
                    .texOffs(13, 18)
                    .addBox(0f, 0f, -3f, 0f, 6f, 6f),
                PartPose.offset(2f, 0f, 0f)
            )

            jellyfish.addOrReplaceChild(
                "tendrils_south",
                CubeListBuilder.create()
                    .texOffs(1, 24)
                    .addBox(-3f, 0f, 0f, 6f, 6f, 0f),
                PartPose.offset(0f, 0f, 2f)
            )

            jellyfish.addOrReplaceChild(
                "tendrils_east",
                CubeListBuilder.create()
                    .texOffs(1, 18)
                    .addBox(0f, 0f, -3f, 0f, 6f, 6f),
                PartPose.offset(-2f, 0f, 0f)
            )

            return LayerDefinition.create(meshDefinition, 8 * 4, 8 * 4)
        }

        fun modestBasicOuterJellyfishData(): LayerDefinition = modestOuterModelData()
    }
}