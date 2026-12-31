package org.teamvoided.dusk_debris.entity.jellyfish.model

import net.minecraft.client.model.HierarchicalModel
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.util.Mth
import org.teamvoided.dusk_debris.entity.jellyfish.AbstractJellyfishEntity

abstract class AbstractJellyfishModel<T : AbstractJellyfishEntity>(val root: ModelPart) : HierarchicalModel<T>() {
    override fun root(): ModelPart = root
    val jellyfish: ModelPart = root.getChild("jellyfish")
    val core: ModelPart? = jellyfish.orphanage("core")
    val membrane: ModelPart? = jellyfish.orphanage("membrane")
    val membraneExtra: ModelPart? = jellyfish.orphanage("membrane_extra")
    val tendrilsNorth: ModelPart? = jellyfish.orphanage("tendrils_north")
    val tendrilsWest: ModelPart? = jellyfish.orphanage("tendrils_west")
    val tendrilsSouth: ModelPart? = jellyfish.orphanage("tendrils_south")
    val tendrilsEast: ModelPart? = jellyfish.orphanage("tendrils_east")

    override fun setupAnim(
        entity: T,
        limbAngle: Float, //f
        limbDistance: Float, //g
        ageInTicks: Float, //h
        headYaw: Float, //i
        headPitch: Float //j
    ) {
        TODO("Not yet implemented")
    }

    fun animateArms(
        limbAngle: Float, //f
        limbDistance: Float, //g
        animationProgress: Float, //h
        sway: Float,
        speed: Float = 0.4f
    ) { //piglin ears
        val sinner: Float = animationProgress * 0.1f + limbAngle * 0.5f
        val mult: Float = 0.08f + limbDistance * speed
        tendrilsNorth?.xRot += -Mth.cos(sinner * 0.5f) * mult
        tendrilsSouth?.xRot += Mth.cos(sinner * 0.55f) * mult
        tendrilsEast?.zRot += Mth.cos(sinner * 0.6f) * mult
        tendrilsWest?.zRot += -Mth.cos(sinner * 0.65f) * mult
    }

    companion object {
        //only do this for optional parts please!!!
        private fun ModelPart?.orphanage(part: String): ModelPart? {
            return if (this?.hasChild(part) ?: false) this.getChild(part) else null
        }

        fun modestOuterModelData(): LayerDefinition {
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