package org.teamvoided.dusk_debris.entity.jellyfish.model

import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import org.teamvoided.dusk_debris.entity.jellyfish.AbstractJellyfishEntity
import org.teamvoided.dusk_debris.entity.jellyfish.animation.ModestTallJellyfishAnimation

class ModestTallJellyfishModel(root: ModelPart) : ModestJellyfishModel<AbstractJellyfishEntity>(root) {
    override fun setupAnim(
        jellyfish: AbstractJellyfishEntity,
        limbAngle: Float,
        limbDistance: Float,
        ageInTicks: Float,
        headYaw: Float,
        headPitch: Float
    ) {
        root().allParts.forEach(ModelPart::resetPose)
        animate(jellyfish.idleAnimationState, ModestTallJellyfishAnimation.IDLE, ageInTicks, 1f)
    }
    companion object {
        fun modestOuterTall(): LayerDefinition {
            val meshDefinition = MeshDefinition()
            val partDefinition = meshDefinition.root

            val jellyfish =
                partDefinition.addOrReplaceChild("jellyfish", CubeListBuilder.create(), PartPose.offset(0f, 24f, 0f))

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

            val tendrilsNorth = jellyfish.addOrReplaceChild(
                "tendrils_north",
                CubeListBuilder.create()
                    .texOffs(2, 50)
                    .addBox(-6f, 0f, 0f, 12f, 16f, 0f),
                PartPose.offset(0f, 0f, -4f)
            )

            tendrilsNorth.addOrReplaceChild(
                "tendrils_north_lower",
                CubeListBuilder.create()
                    .texOffs(2, 66)
                    .addBox(-6f, 0f, 0f, 12f, 16f, 0f),
                PartPose.offset(0f, 16f, 0f)
            )

            val tendrilsSouth = jellyfish.addOrReplaceChild(
                "tendrils_south",
                CubeListBuilder.create()
                    .texOffs(34, 50)
                    .addBox(-6f, 0f, 0f, 12f, 16f, 0f),
                PartPose.offset(0f, 0f, 4f)
            )

            tendrilsSouth.addOrReplaceChild(
                "tendrils_south_lower",
                CubeListBuilder.create()
                    .texOffs(34, 66)
                    .addBox(-6f, 0f, 0f, 12f, 16f, 0f),
                PartPose.offset(0f, 16f, 0f)
            )

            val tendrilsWest = jellyfish.addOrReplaceChild(
                "tendrils_west",
                CubeListBuilder.create()
                    .texOffs(2, 38)
                    .addBox(0f, 0f, -6f, 0f, 16f, 12f),
                PartPose.offset(4f, 0f, 0f)
            )

            tendrilsWest.addOrReplaceChild(
                "tendrils_west_lower",
                CubeListBuilder.create()
                    .texOffs(2, 54)
                    .addBox(0f, 0f, -6f, 0f, 16f, 12f),
                PartPose.offset(0f, 16f, 0f)
            )

            val tendrilsEast = jellyfish.addOrReplaceChild(
                "tendrils_east",
                CubeListBuilder.create()
                    .texOffs(34, 38)
                    .addBox(0f, 0f, -6f, 0f, 16f, 12f),
                PartPose.offset(-4f, 0f, 0f)
            )

            tendrilsEast.addOrReplaceChild(
                "tendrils_east_lower",
                CubeListBuilder.create()
                    .texOffs(34, 54)
                    .addBox(0f, 0f, -6f, 0f, 16f, 12f),
                PartPose.offset(0f, 16f, 0f)
            )

            return LayerDefinition.create(meshDefinition, 16 * 4, 128)
        }
    }
}