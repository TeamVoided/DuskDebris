package org.teamvoided.dusk_debris.entity.jellyfish.model

import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.client.model.geom.builders.PartDefinition
import org.teamvoided.dusk_debris.entity.jellyfish.AbstractJellyfishEntity

class ModestJellyfishModel(root: ModelPart) : AbstractJellyfishModel<AbstractJellyfishEntity>(root) {
    override fun setupAnim(
        entity: AbstractJellyfishEntity,
        limbAngle: Float,
        limbDistance: Float,
        ageInTicks: Float,
        headYaw: Float,
        headPitch: Float
    ) {
        TODO("Not yet implemented")
    }

    companion object {
        fun volatileCore(): LayerDefinition = modestInnerCore(0)
        fun modestInnerCore(offset: Int = 4): LayerDefinition {
            val meshDefinition: MeshDefinition = MeshDefinition()
            val partDefinition: PartDefinition = meshDefinition.root

            val jellyfish: PartDefinition = partDefinition.addOrReplaceChild(
                "jellyfish",
                CubeListBuilder.create(),
                PartPose.offset(0f, 20f + offset, 0f)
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
    }
}