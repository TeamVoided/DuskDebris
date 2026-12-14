package org.teamvoided.dusk_debris.entity.marrowmaw

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.model.EntityModel
import net.minecraft.client.model.HierarchicalModel
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import org.teamvoided.dusk_debris.entity.AntEntity
import org.teamvoided.dusk_debris.entity.MarrowmawEntity
import org.teamvoided.dusk_debris.entity.ant.animation.AntAnimations


class MarrowmawModel(val root: ModelPart) : HierarchicalModel<MarrowmawEntity>() {
    private val body: ModelPart = root.getChild("body")
    private val right_hind_leg: ModelPart = root.getChild("right_hind_leg")
    private val left_hind_leg: ModelPart = root.getChild("left_hind_leg")
    private val right_front_leg: ModelPart = root.getChild("right_front_leg")
    private val left_front_leg: ModelPart = root.getChild("left_front_leg")

    override fun setupAnim(
        entity: MarrowmawEntity,
        limbAngle: Float,
        limbDistance: Float,
        ageInTicks: Float,
        headYaw: Float,
        headPitch: Float
    ) {
        root().allParts.forEach(ModelPart::resetPose)
        animateWalk(MarrowmawAnimations.WALK, limbAngle, limbDistance, 9f, 1f)
    }

    override fun root(): ModelPart = root

    companion object {
        val texturedModelData: LayerDefinition
            get() {
                val meshdefinition = MeshDefinition()
                val partdefinition = meshdefinition.root

                partdefinition.addOrReplaceChild(
                    "body",
                    CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-14f, -32f, -18f, 28f, 28f, 36f)
                        .texOffs(0, 64).addBox(-14f, -32f, -18f, 28f, 28f, 36f, CubeDeformation(0.5f)),
                    PartPose.offset(0f, 24f, 0f)
                )

                partdefinition.addOrReplaceChild(
                    "right_hind_leg",
                    CubeListBuilder.create().texOffs(96, 68)
                        .addBox(-3f, -2f, -3f, 6f, 6f, 6f),
                    PartPose.offset(-9f, 20f, 11f)
                )

                partdefinition.addOrReplaceChild(
                    "left_hind_leg",
                    CubeListBuilder.create().texOffs(96, 80)
                        .addBox(-3f, -2f, -3f, 6f, 6f, 6f),
                    PartPose.offset(9f, 20f, 11f)
                )

                partdefinition.addOrReplaceChild(
                    "right_front_leg",
                    CubeListBuilder.create().texOffs(96, 4)
                        .addBox(-3f, -2f, -3f, 6f, 6f, 6f),
                    PartPose.offset(-9f, 20f, -11f)
                )

                partdefinition.addOrReplaceChild(
                    "left_front_leg",
                    CubeListBuilder.create().texOffs(96, 16)
                        .addBox(-3f, -2f, -3f, 6f, 6f, 6f),
                    PartPose.offset(9f, 20f, -11f)
                )

                return LayerDefinition.create(meshdefinition, 128, 128)
            }
    }
}