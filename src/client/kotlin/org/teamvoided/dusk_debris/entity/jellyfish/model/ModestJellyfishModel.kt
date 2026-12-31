package org.teamvoided.dusk_debris.entity.jellyfish.model

import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.client.model.geom.builders.PartDefinition
import org.teamvoided.dusk_debris.entity.jellyfish.AbstractJellyfishEntity
import org.teamvoided.dusk_debris.entity.jellyfish.animation.TinyJellyfishAnimation

open class ModestJellyfishModel(root: ModelPart) : AbstractJellyfishModel<AbstractJellyfishEntity>(root) {
    override fun setupAnim(
        jellyfish: AbstractJellyfishEntity,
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
            if (jellyfish.isPanicking) 2f else 1f
        )
    }

    companion object {
        fun volatileCore(): LayerDefinition = modestInner(4)
        fun modestInner(offset: Int = 0): LayerDefinition {
            val meshDefinition: MeshDefinition = MeshDefinition()
            val partDefinition: PartDefinition = meshDefinition.root

            val jellyfish: PartDefinition = partDefinition.addOrReplaceChild(
                "jellyfish",
                CubeListBuilder.create(),
                PartPose.offset(0f, 24f - offset, 0f)
            )

            jellyfish.addOrReplaceChild(
                "core",
                CubeListBuilder.create().texOffs(0, 0)
                    .addBox(-4f, -8f, -4f, 8f, 8f, 8f),
                PartPose.ZERO
            )

            jellyfish.addOrReplaceChild(
                "tendrils_north",
                CubeListBuilder.create()
                    .texOffs(0, 16)
                    .addBox(-3f, 0f, 0f, 6f, 3f, 0f),
                PartPose.offset(0f, 0f, -2f)
            )

            jellyfish.addOrReplaceChild(
                "tendrils_south",
                CubeListBuilder.create()
                    .texOffs(17, 16)
                    .addBox(-3f, 0f, 0f, 6f, 3f, 0f),
                PartPose.offset(0f, 0f, 2f)
            )

            jellyfish.addOrReplaceChild(
                "tendrils_west",
                CubeListBuilder.create()
                    .texOffs(0, 10)
                    .addBox(0f, 0f, -3f, 0f, 3f, 6f),
                PartPose.offset(2f, 0f, 0f)
            )

            jellyfish.addOrReplaceChild(
                "tendrils_east",
                CubeListBuilder.create()
                    .texOffs(17, 10)
                    .addBox(0f, 0f, -3f, 0f, 3f, 6f),
                PartPose.offset(-2f, 0f, 0f)
            )

            return LayerDefinition.create(meshDefinition, 8 * 4, 8 * 4)
        }

        fun modestOuter(): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val partDefinition = meshDefinition.root

            val root = partDefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0f, 24f, 0f))

            val jellyfish = root.addOrReplaceChild("jellyfish", CubeListBuilder.create(), PartPose.ZERO)

            val membrane = jellyfish.addOrReplaceChild(
                "membrane",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-8f, -16f, -8f, 16f, 16f, 16f),
                PartPose.ZERO
            )

            membrane.addOrReplaceChild(
                "membrane_extra",
                CubeListBuilder.create()
                    .texOffs(1, 32)
                    .addBox(-7f, 0f, -7f, 14f, 4f, 14f),
                PartPose.ZERO
            )

            jellyfish.addOrReplaceChild(
                "tendrils_north",
                CubeListBuilder.create()
                    .texOffs(2, 50)
                    .addBox(-6f, 0f, 0f, 12f, 8f, 0f),
                PartPose.offset(0f, 0f, -4f)
            )

            jellyfish.addOrReplaceChild(
                "tendrils_south",
                CubeListBuilder.create()
                    .texOffs(34, 50)
                    .addBox(-6f, 0f, 0f, 12f, 8f, 0f),
                PartPose.offset(0f, 0f, 4f)
            )

            jellyfish.addOrReplaceChild(
                "tendrils_west",
                CubeListBuilder.create()
                    .texOffs(2, 38)
                    .addBox(0f, 0f, -6f, 0f, 8f, 12f),
                PartPose.offset(4f, 0f, 0f)
            )

            jellyfish.addOrReplaceChild(
                "tendrils_east",
                CubeListBuilder.create()
                    .texOffs(34, 38)
                    .addBox(0f, 0f, -6f, 0f, 8f, 12f),
                PartPose.offset(-4f, 0f, 0f)
            )

            return LayerDefinition.create(meshDefinition, 16 * 4, 16 * 4)
        }
    }
}