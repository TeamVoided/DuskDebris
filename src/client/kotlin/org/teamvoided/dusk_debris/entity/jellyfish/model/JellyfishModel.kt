package org.teamvoided.dusk_debris.entity.jellyfish.model

import net.minecraft.client.model.HierarchicalModel
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import org.teamvoided.dusk_debris.entity.jellyfish.HeftyJellyfishEntity
import org.teamvoided.dusk_debris.entity.jellyfish.JellyfishEntity
import org.teamvoided.dusk_debris.entity.jellyfish.TinyJellyfishEntity
import org.teamvoided.dusk_debris.entity.jellyfish.animation.TinyJellyfishAnimation

class JellyfishModel<T : JellyfishEntity>(val root: ModelPart) : HierarchicalModel<T>() {
    override fun root(): ModelPart = root
    private val jellyfish: ModelPart = root.getChild("jellyfish")
    //private val core: ModelPart = jellyfish.getChild("core")
    //private val membrane: ModelPart = jellyfish.getChild("membrane")
    //private val membraneExtra: ModelPart = jellyfish.getChild("membrane_extra")
    //private val tendrilsNorth: ModelPart = jellyfish.getChild("tendrils_north")
    //private val tendrilsWest: ModelPart = jellyfish.getChild("tendrils_west")
    //private val tendrilsSouth: ModelPart = jellyfish.getChild("tendrils_south")
    //private val tendrilsEast: ModelPart = jellyfish.getChild("tendrils_east")

    override fun setupAnim(
        jellyfish: T,
        limbAngle: Float,
        limbDistance: Float,
        ageInTicks: Float,
        headYaw: Float,
        headPitch: Float
    ) {
        root().allParts.forEach(ModelPart::resetPose)
        when (jellyfish) {
            is TinyJellyfishEntity -> {
                animate(
                    jellyfish.idleAnimationState,
                    TinyJellyfishAnimation.IDLE,
                    ageInTicks,
                    if (jellyfish.panicking) 2f else 1f
                )
            }

            is HeftyJellyfishEntity -> {
                animate(jellyfish.idleAnimationState, TinyJellyfishAnimation.IDLE, ageInTicks, 1f)
            }

            else -> error("Unexpected entity type in setupAnim, ${jellyfish.type}}")
        }
    }

    companion object {
        fun tinyInnerModelData(): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val partDefinition = meshDefinition.root

            val jellyfish =
                partDefinition.addOrReplaceChild("jellyfish", CubeListBuilder.create(), PartPose.offset(0f, 24f, 0f))
            jellyfish.addOrReplaceChild(
                "core",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-2f, -4f, -2f, 4f, 4f, 4f),
                PartPose.ZERO
            )
            return LayerDefinition.create(meshDefinition, 16, 16)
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

            return LayerDefinition.create(meshDefinition, 32, 32)
        }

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

            val jellyfish = root.addOrReplaceChild(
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
                    .addBox(-8f, 0f, -12f, 0f, 8f, 24f),
                PartPose.offset(0f, 0f, 0f)
            )

            jellyfish.addOrReplaceChild(
                "tendrils_north",
                CubeListBuilder.create()
                    .texOffs(40, 92)
                    .addBox(-12f, 0f, -8f, 24f, 8f, 0f),
                PartPose.offset(0f, 0f, 0f)
            )

            jellyfish.addOrReplaceChild(
                "tendrils_west",
                CubeListBuilder.create()
                    .texOffs(40, 68)
                    .addBox(8f, 0f, -12f, 0f, 8f, 24f),
                PartPose.offset(0f, 0f, 0f)
            )

            jellyfish.addOrReplaceChild(
                "tendrils_south",
                CubeListBuilder.create()
                    .texOffs(40, 92)
                    .addBox(-12f, 0f, 8f, 24f, 8f, 0f),
                PartPose.offset(0f, 0f, 0f)
            )

            return LayerDefinition.create(meshDefinition, 128, 128)
        }
    }
}