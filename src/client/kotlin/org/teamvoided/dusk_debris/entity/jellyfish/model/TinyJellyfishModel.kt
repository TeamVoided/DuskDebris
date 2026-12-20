package org.teamvoided.dusk_debris.entity.jellyfish.model

import net.minecraft.client.model.HierarchicalModel
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import org.teamvoided.dusk_debris.entity.jellyfish.TinyJellyfishEntity
import org.teamvoided.dusk_debris.entity.jellyfish.animation.TinyJellyfishAnimation

class TinyJellyfishModel(root: ModelPart) : HierarchicalModel<TinyJellyfishEntity>() {
    private val jellyfish: ModelPart = root.getChild("jellyfish")
    private val core: ModelPart = jellyfish.getChild("core")
    private val membrane: ModelPart = jellyfish.getChild("membrane")
    private val membraneExtra: ModelPart = jellyfish.getChild("membrane_extra")
    private val tendrilsNorth: ModelPart = jellyfish.getChild("tendrils_north")
    private val tendrilsWest: ModelPart = jellyfish.getChild("tendrils_west")
    private val tendrilsSouth: ModelPart = jellyfish.getChild("tendrils_south")
    private val tendrilsEast: ModelPart = jellyfish.getChild("tendrils_east")

    override fun setupAnim(
        entity: TinyJellyfishEntity,
        limbAngle: Float,
        limbDistance: Float,
        ageInTicks: Float,
        headYaw: Float,
        headPitch: Float
    ) {
        root().allParts.forEach(ModelPart::resetPose)
        animate(entity.idleAnimationState, TinyJellyfishAnimation.IDLE, ageInTicks, if (entity.panicking) 2f else 1f)
    }

    override fun root(): ModelPart = jellyfish

    companion object {
        fun innerModelData(): LayerDefinition {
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

        fun outerModelData(): LayerDefinition {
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
    }
}