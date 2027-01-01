package org.teamvoided.dusk_debris.entity

import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry
import net.minecraft.client.model.HorseModel
import net.minecraft.client.model.HumanoidArmorModel
import net.minecraft.client.model.HumanoidModel
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.model.geom.builders.LayerDefinition
import org.teamvoided.dusk_debris.DuskDebris.id
import org.teamvoided.dusk_debris.entity.ant.model.AntEntityModel
import org.teamvoided.dusk_debris.entity.bird.render.BirdEntityModel
import org.teamvoided.dusk_debris.entity.block.CelestalBellBlockEntityRenderer
import org.teamvoided.dusk_debris.entity.block.treasure_chest.TreasureChestBlockEntityModel
import org.teamvoided.dusk_debris.entity.chill_charge.render.ChillChargeEntityModel
import org.teamvoided.dusk_debris.entity.dice.render.DiceEntityModel
import org.teamvoided.dusk_debris.entity.dust_bunny.render.DustBunnyEntityModel
import org.teamvoided.dusk_debris.entity.jellyfish.model.HeftyJellyfishModel
import org.teamvoided.dusk_debris.entity.jellyfish.model.BasicJellyfishModel
import org.teamvoided.dusk_debris.entity.jellyfish.model.ModestJellyfishModel
import org.teamvoided.dusk_debris.entity.jellyfish.model.ModestTallJellyfishModel
import org.teamvoided.dusk_debris.entity.magic.vengeful_spirit.VengefulSpiritModel
import org.teamvoided.dusk_debris.entity.marrowmaw.MarrowmawModel
import org.teamvoided.dusk_debris.entity.piffling.model.PifflingPumpkinModel
import org.teamvoided.dusk_debris.entity.raccoon.RaccoonEntityModel
import org.teamvoided.dusk_debris.entity.skeleton.gloom.model.GloomEntityModel
import org.teamvoided.dusk_debris.entity.skeleton.wolf.render.SkeletonWolfEntityModel.Companion.texturedModelData
import org.teamvoided.dusk_debris.entity.tuff_golem.model.TuffGolemCloakModel
import org.teamvoided.dusk_debris.entity.tuff_golem.model.TuffGolemEntityModel

object DuskEntityModelLayers {
    val ANT: ModelLayerLocation = registerMain("ant", AntEntityModel::texturedModelData)
    val MARROWMAW: ModelLayerLocation = registerMain("marrowmaw", MarrowmawModel::marrowmawModelData)
    val MAWLING: ModelLayerLocation = registerMain("mawling", MarrowmawModel::mawlingModelData)
    val RACCOON: ModelLayerLocation = registerMain("raccoon", RaccoonEntityModel::texturedModelData)

    val GLOOM: ModelLayerLocation = registerMain("gloomed", GloomEntityModel::texturedModelData)
    val GLOOM_EYES: ModelLayerLocation = registerMain("gloomed_eyes", GloomEntityModel::texturedModelData)
    val GLOOM_OUTER: ModelLayerLocation = register("gloomed", "outer", ::createSkeletonOuterLayer)
    val GLOOM_INNER_ARMOR: ModelLayerLocation = createInnerArmor("gloomed", ::createInnerArmor)
    val GLOOM_OUTER_ARMOR: ModelLayerLocation = createOuterArmor("gloomed", ::createOuterArmor)
    val SKELETON_WOLF: ModelLayerLocation = registerMain("skeleton_wolf", ::texturedModelData)
    val WITHER_SKELETON_HORSE: ModelLayerLocation = registerMain("wither_skeleton_horse", ::createHorseLayer)
    //TODO("see if using the vanilla ModelLayerLocation will work for skeleton wolves and horses")

    val TUFF_GOLEM: ModelLayerLocation = registerMain("tuff_golem", TuffGolemEntityModel::texturedModelData)
    val TUFF_GOLEM_ROBE: ModelLayerLocation = register("tuff_golem", "robe", TuffGolemCloakModel::texturedModelData)

    val TINY_JELLYFISH: ModelLayerLocation = registerMain("tiny_jellyfish") { BasicJellyfishModel.tinyOuter() }
    val TINY_JELLYFISH_CORE: ModelLayerLocation =
        registerMain("tiny_jellyfish_core") { BasicJellyfishModel.tinyInner() }
    val MODEST_JELLYFISH: ModelLayerLocation = registerMain("modest_jellyfish") { ModestJellyfishModel.modestOuter() }
    val MODEST_TALL_JELLYFISH: ModelLayerLocation =
        registerMain("modest_tall_jellyfish", ModestTallJellyfishModel::modestOuterTall)
    val MODEST_JELLYFISH_CORE: ModelLayerLocation =
        registerMain("modest_jellyfish_core") { ModestJellyfishModel.modestInner() }
    val VOLATILE_JELLYFISH: ModelLayerLocation =
        registerMain("volatile_jellyfish") { ModestJellyfishModel.volatileCore() }
    val HEFTY_JELLYFISH: ModelLayerLocation = registerMain("hefty_jellyfish", HeftyJellyfishModel::heftyOuter)
    val HEFTY_JELLYFISH_CORE: ModelLayerLocation = registerMain("hefty_jellyfish_core", HeftyJellyfishModel::heftyInner)
    //val GIANT_JELLYFISH: ModelLayerLocation =
    //val GIANT_JELLYFISH_CORE: ModelLayerLocation =

    val VENGEFUL_SPIRIT: ModelLayerLocation = registerMain("vengeful_spirit", VengefulSpiritModel::texturedModelData)

    val TREASURE_CHEST: ModelLayerLocation =
        registerMain("treasure_chest", TreasureChestBlockEntityModel::singleTexturedModelData)
    val TREASURE_CHEST_LEFT: ModelLayerLocation =
        registerMain("treasure_chest_left", TreasureChestBlockEntityModel::singleTexturedModelData)
    val TREASURE_CHEST_RIGHT: ModelLayerLocation =
        registerMain("treasure_chest_right", TreasureChestBlockEntityModel::singleTexturedModelData)


    val CHILL_CHARGE: ModelLayerLocation = registerMain("chill_charge", ChillChargeEntityModel::texturedModelData)
    val BIRD: ModelLayerLocation = registerMain("bird", BirdEntityModel::texturedModelData)
    val DICE: ModelLayerLocation = registerMain("dice", DiceEntityModel::texturedModelData)
    val DUST_BUNNY: ModelLayerLocation = registerMain("dust_bunny", DustBunnyEntityModel::texturedModelData)
    val PIFFLING_PUMPKIN: ModelLayerLocation = registerMain("piffling_pumpkin", PifflingPumpkinModel::texturedModelData)

    val CELESTAL_BELL = registerMain("celestal_bell", CelestalBellBlockEntityRenderer::getTexturedModelData)

    fun init() {}

    private fun createInnerArmor(): LayerDefinition =
        LayerDefinition.create(HumanoidArmorModel.createBodyLayer(CubeDeformation(0.5F)), 64, 32)

    private fun createOuterArmor(): LayerDefinition =
        LayerDefinition.create(HumanoidArmorModel.createBodyLayer(CubeDeformation(1f)), 64, 32)

    private fun createSkeletonOuterLayer(): LayerDefinition =
        LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation(0.25f), 0f), 64, 32)

    private fun createHorseLayer(): LayerDefinition =
        LayerDefinition.create(HorseModel.createBodyMesh(CubeDeformation.NONE), 64, 64)

    private fun registerMain(
        id: String,
        provider: EntityModelLayerRegistry.TexturedModelDataProvider
    ): ModelLayerLocation {
        return register(id, "main", provider)
    }

    private fun createInnerArmor(
        id: String,
        provider: EntityModelLayerRegistry.TexturedModelDataProvider
    ): ModelLayerLocation {
        return register(id, "inner_armor", provider)
    }

    private fun createOuterArmor(
        id: String,
        provider: EntityModelLayerRegistry.TexturedModelDataProvider
    ): ModelLayerLocation {
        return register(id, "outer_armor", provider)
    }

    private fun register(
        id: String,
        layer: String,
        provider: EntityModelLayerRegistry.TexturedModelDataProvider
    ): ModelLayerLocation {
        val entityModelLayer = create(id, layer)
        EntityModelLayerRegistry.registerModelLayer(entityModelLayer, provider)
        return entityModelLayer
    }

    private fun create(id: String, layer: String): ModelLayerLocation {
        return ModelLayerLocation(id(id), layer)
    }
}