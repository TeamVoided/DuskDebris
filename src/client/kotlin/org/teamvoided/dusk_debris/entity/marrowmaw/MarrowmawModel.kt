package org.teamvoided.dusk_debris.entity.marrowmaw

import net.minecraft.client.model.HierarchicalModel
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import org.teamvoided.dusk_debris.entity.MarrowmawEntity


class MarrowmawModel(val root: ModelPart) : HierarchicalModel<MarrowmawEntity>() {

    override fun setupAnim(
        entity: MarrowmawEntity,
        limbAngle: Float,
        limbDistance: Float,
        ageInTicks: Float,
        headYaw: Float,
        headPitch: Float
    ) {
        root().allParts.forEach(ModelPart::resetPose)
        root.visible = entity.pose != MarrowmawEntity.POSE_ROLL
        if (root.visible) {
            animateWalk(
                MarrowmawAnimations.WALK,
                limbAngle,
                limbDistance,
                if (entity.isBaby) 8.6f else 9f,
                if (entity.isBaby) 0.5f else 100f
            )
            animate(entity.roarAnimationState, MarrowmawAnimations.ROAR, ageInTicks)
            animate(entity.sleepAnimationState, MarrowmawAnimations.SLEEPING, ageInTicks)
        }
    }

    //override fun animateWalk(animationDefinition: AnimationDefinition, animPos: Float, animSpeed: Float, speedFactor: Float, scaleFactor: Float) {
    //    val time = (animPos * 5f * speedFactor).toLong()
    //    val scale = min(animSpeed * scaleFactor, 1f)
    //    KeyframeAnimations.animate(this, animationDefinition, time, scale, HierarchicalModel.ANIMATION_VECTOR_CACHE)
    //}

    override fun root(): ModelPart = root

    companion object {
        fun marrowmawModelData(): LayerDefinition {
            val meshdefinition = MeshDefinition()
            val partdefinition = meshdefinition.root

            partdefinition.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-14f, -20f, -18f, 28f, 28f, 36f)
                    .texOffs(0, 64)
                    .addBox(-14f, -20f, -18f, 28f, 28f, 36f, CubeDeformation(0.5f)),
                PartPose.offset(0f, 12f, 0f)
            )

            partdefinition.addOrReplaceChild(
                "right_front_leg",
                CubeListBuilder.create()
                    .texOffs(96, 4)
                    .addBox(-3f, -2f, -3f, 6f, 6f, 6f),
                PartPose.offset(-9f, 20f, -11f)
            )

            partdefinition.addOrReplaceChild(
                "left_front_leg",
                CubeListBuilder.create()
                    .texOffs(96, 16)
                    .addBox(-3f, -2f, -3f, 6f, 6f, 6f),
                PartPose.offset(9f, 20f, -11f)
            )

            partdefinition.addOrReplaceChild(
                "right_mid_leg",
                CubeListBuilder.create()
                    .texOffs(96, 4)
                    .addBox(-3f, -2f, -3f, 6f, 6f, 6f),
                PartPose.offset(-9f, 20f, 0f)
            )

            partdefinition.addOrReplaceChild(
                "left_mid_leg",
                CubeListBuilder.create()
                    .texOffs(96, 16)
                    .addBox(-3f, -2f, -3f, 6f, 6f, 6f),
                PartPose.offset(9f, 20f, 0f)
            )

            partdefinition.addOrReplaceChild(
                "right_hind_leg",
                CubeListBuilder.create()
                    .texOffs(96, 68)
                    .addBox(-3f, -2f, -3f, 6f, 6f, 6f),
                PartPose.offset(-9f, 20f, 11f)
            )

            partdefinition.addOrReplaceChild(
                "left_hind_leg",
                CubeListBuilder.create()
                    .texOffs(96, 80)
                    .addBox(-3f, -2f, -3f, 6f, 6f, 6f),
                PartPose.offset(9f, 20f, 11f)
            )


            return LayerDefinition.create(meshdefinition, 128, 128)
        }

        fun mawlingModelData(): LayerDefinition {
            val meshdefinition = MeshDefinition()
            val partdefinition = meshdefinition.root

            partdefinition.addOrReplaceChild(
                "body",
                CubeListBuilder.create()
                    .texOffs(0, 0)
                    .addBox(-4f, -6f, -5f, 8f, 8f, 10f)
                    .texOffs(0, 18)
                    .addBox(-4f, -6f, -5f, 8f, 8f, 10f, CubeDeformation(0.3f)),
                PartPose.offset(0f, 21f, 0f)
            )

            partdefinition.addOrReplaceChild(
                "right_front_leg",
                CubeListBuilder.create()
                    .texOffs(36, 8)
                    .addBox(-1f, 1f, -1f, 2f, 2f, 2f),
                PartPose.offset(-2f, 21f, -3f)
            )

            partdefinition.addOrReplaceChild(
                "left_front_leg",
                CubeListBuilder.create()
                    .texOffs(36, 12)
                    .addBox(-1f, 1f, -1f, 2f, 2f, 2f),
                PartPose.offset(2f, 21f, -3f)
            )

            partdefinition.addOrReplaceChild(
                "right_mid_leg",
                CubeListBuilder.create()
                    .texOffs(36, 8)
                    .addBox(-1f, 1f, -1f, 2f, 2f, 2f),
                PartPose.offset(-2f, 21f, 0f)
            )

            partdefinition.addOrReplaceChild(
                "left_mid_leg",
                CubeListBuilder.create()
                    .texOffs(36, 12)
                    .addBox(-1f, 1f, -1f, 2f, 2f, 2f),
                PartPose.offset(2f, 21f, 0f)
            )

            partdefinition.addOrReplaceChild(
                "right_hind_leg",
                CubeListBuilder.create()
                    .texOffs(36, 0)
                    .addBox(-1f, 1f, -1f, 2f, 2f, 2f),
                PartPose.offset(-2f, 21f, 3f)
            )

            partdefinition.addOrReplaceChild(
                "left_hind_leg",
                CubeListBuilder.create()
                    .texOffs(36, 4)
                    .addBox(-1f, 1f, -1f, 2f, 2f, 2f),
                PartPose.offset(2f, 21f, 3f)
            )

            return LayerDefinition.create(meshdefinition, 64, 64)
        }
    }
}