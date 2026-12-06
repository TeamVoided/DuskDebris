package org.teamvoided.dusk_debris.util.model_helper

import net.minecraft.data.models.BlockModelGenerators
import net.minecraft.data.models.blockstates.MultiVariantGenerator
import net.minecraft.data.models.blockstates.PropertyDispatch
import net.minecraft.data.models.blockstates.Variant
import net.minecraft.data.models.blockstates.VariantProperties
import net.minecraft.data.models.model.*
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import org.teamvoided.dusk_debris.block.DustFallsBlock
import org.teamvoided.dusk_debris.block.DustLayerBlock
import org.teamvoided.dusk_debris.block.MemoryIceBlock
import org.teamvoided.dusk_debris.block.not_blocks.DuskProperties
import org.teamvoided.dusk_debris.util.block
import org.teamvoided.dusk_debris.util.model
import org.teamvoided.dusk_debris.util.suffix


fun BlockModelGenerators.registerActive(block: Block, activeSuffix: String = "_active") {
    val identifier = TexturedModel.CUBE.create(block, this.modelOutput)
    val identifier2 =
        TexturedModel.createDefault({ TextureMapping.cube(it.model().suffix(activeSuffix)) }, ModelTemplates.CUBE_ALL)
            .createWithSuffix(block, activeSuffix, this.modelOutput)
    this.blockStateOutput.accept(
        MultiVariantGenerator.multiVariant(block).with(
            BlockModelGenerators.createBooleanModelDispatch(DuskProperties.ACTIVE, identifier2, identifier)
        )
    )
}

fun BlockModelGenerators.registerColdshard(block: Block) {
    val model = TexturedModel.CUBE.create(block, this.modelOutput)
    val airModel = Blocks.AIR.model()
    this.blockStateOutput.accept(
        MultiVariantGenerator.multiVariant(block).with(
        PropertyDispatch.property(MemoryIceBlock.MEMORY_STATE).generate {
            Variant.variant().with(
                VariantProperties.MODEL,
                if (it == MemoryIceBlock.STATE_NORMAL)
                    model
                else
                    airModel
            )
        }
    ))
}

fun BlockModelGenerators.registerDust(block: Block, falls: Block, layer: Block) {
    val textureMapping = TextureMapping.cube(block)
    val fullModel = ModelTemplates.CUBE_ALL.create(block, textureMapping, this.modelOutput)
    this.blockStateOutput.accept(
        MultiVariantGenerator.multiVariant(layer).with(
            PropertyDispatch.property(DustLayerBlock.LAYERS).generate { layerCount ->
                Variant.variant().with(
                    VariantProperties.MODEL,
                    if (layerCount < DustLayerBlock.MAX_LAYERS) {
                        val suffix = "_height" + layerCount * (16 / DustLayerBlock.MAX_LAYERS)
                        TexturedModel.createDefault(
                            { TextureMapping.defaultTexture(block) },
                            ModelTemplates.create("snow$suffix", TextureSlot.TEXTURE)
                        ).createWithSuffix(layer, suffix, this.modelOutput)
                        // layer.model(suffix)
                    } else fullModel
                )
            }
        )
    )
    this.delegateItemModel(layer, ModelLocationUtils.getModelLocation(layer, "_height2"))
    this.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, fullModel))
    this.dustFalls(falls)
}

private fun BlockModelGenerators.dustFalls(falls: Block) {
    val stillTexture = TextureMapping().put(TextureSlot.ALL, falls.model("_still"))
    val flowTexture = TextureMapping().put(TextureSlot.ALL, falls.model("_flowing"))
    val flowHorizTexture = TextureMapping()
        .put(TextureSlot.END, falls.model("_flowing_horizontal"))
        .put(TextureSlot.SIDE, falls.model("_flowing"))
    val flowDiagTexture = TextureMapping()
        .put(TextureSlot.END, falls.model("_flowing_diagonal"))
        .put(TextureSlot.SIDE, falls.model("_flowing"))
    val still = ModelTemplates.CUBE_ALL.create(falls, stillTexture, this.modelOutput)
    val flow = ModelTemplates.CUBE_ALL.createWithSuffix(falls, "_flowing", flowTexture, this.modelOutput)
    val flowHoriz =
        ModelTemplates.CUBE_COLUMN.createWithSuffix(falls, "_flowing_horizontal", flowHorizTexture, this.modelOutput)
    val flowDiag =
        ModelTemplates.CUBE_COLUMN.createWithSuffix(falls, "_flowing_diagonal", flowDiagTexture, this.modelOutput)

    this.blockStateOutput.accept(
        MultiVariantGenerator.multiVariant(falls).with(
            PropertyDispatch.properties(
                DustFallsBlock.NORTH,
                DustFallsBlock.SOUTH,
                DustFallsBlock.EAST,
                DustFallsBlock.WEST,
                DustFallsBlock.DOWN
            ).generate { north, south, east, west, down ->
                if ((north && south && east && west) || ((north && south) && (!east && !west)) || ((!north && !south) && (east && west))) {
                    return@generate Variant.variant().with(VariantProperties.MODEL, flow)
                }

                val z = ((east && west) || (!east && !west))
                if (north && !south && z) {
                    return@generate Variant.variant().with(VariantProperties.MODEL, flowHoriz)
                } else if (south && !north && z) {
                    return@generate Variant.variant().with(VariantProperties.MODEL, flowHoriz)
                        .with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180)
                }
                val x = ((north && south) || (!north && !south))
                if (east && !west && x) {
                    return@generate Variant.variant().with(VariantProperties.MODEL, flowHoriz)
                        .with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90)
                } else if (west && !east && x) {
                    return@generate Variant.variant().with(VariantProperties.MODEL, flowHoriz)
                        .with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270)
                }


                if (north && east && !west && !south) {
                    return@generate Variant.variant().with(VariantProperties.MODEL, flowDiag)
                } else if (!north && east && south && !west) {
                    return@generate Variant.variant().with(VariantProperties.MODEL, flowDiag)
                        .with(VariantProperties.Y_ROT, VariantProperties.Rotation.R90)
                } else if (!north && !east && south && west) {
                    return@generate Variant.variant().with(VariantProperties.MODEL, flowDiag)
                        .with(VariantProperties.Y_ROT, VariantProperties.Rotation.R180)
                } else if (north && !east && !south && west) {
                    return@generate Variant.variant().with(VariantProperties.MODEL, flowDiag)
                        .with(VariantProperties.Y_ROT, VariantProperties.Rotation.R270)
                }

                if (down) {
                    return@generate Variant.variant().with(VariantProperties.MODEL, flow)
                }

                return@generate Variant.variant().with(VariantProperties.MODEL, still)
            }
        )
    )
}

//fun BlockStateModelGenerator.stoneChest(block: Block) {
//    this.blockStateCollector.accept(
//        VariantsBlockStateSupplier.create(block)
//            .coordinate(BlockStateModelGenerator.createNorthDefaultHorizontalRotationStates())
//            .coordinate(this.chestPhases(block))
//    )
//}

//fun BlockStateModelGenerator.chestPhases(block: Block): BlockStateVariantMap.TripleProperty<ChestType, ChestPhase, Boolean> {
//    val variants = BlockStateVariantMap.create(Properties.CHEST_TYPE, DuskProperties.CHEST_PHASE, DuskProperties.LID)
//
//    ChestType.entries.forEach { type ->
//        val typeS = if (type.ordinal == 0) "" else "_" + type.asString()
//        val lidModel = ModelIds.getBlockSubModelId(block, typeS + "_lid")
//        this.stoneChestModel(block, typeS, "_lid")
//        ChestPhase.entries.forEach { phase ->
//            val phaseS = if (phase.ordinal == 2) "_open" else ""
//
////            println("t: ${type.ordinal}, p: ${phase.ordinal}")
//            val model: Identifier = if (phase == ChestPhase.CLOSING)
//                ModelIds.getBlockSubModelId(block, typeS + "_open")
//            else
//                this.stoneChestModel(block, typeS, phaseS)
//
//
//            variants
//                .register(type, phase, false, BlockStateVariant.create().put(VariantSettings.MODEL, model))
//                .register(type, phase, true, BlockStateVariant.create().put(VariantSettings.MODEL, lidModel))
//        }
//    }
//    return variants
//}

private fun BlockModelGenerators.stoneChestModel(
    block: Block,
    variant: String = "",
    part: String = ""
): ResourceLocation {
    val texture: TextureMapping = TextureMapping()
        .put(TextureSlot.FRONT, block.model("_front$variant"))
        .put(TextureSlot.SIDE, block.model("_side"))
        .put(TextureSlot.BACK, block.model("_back$variant"))
        .put(TextureSlot.TOP, block.model("_top" + if (part == "_open") "_open" else variant))
        .put(TextureSlot.BOTTOM, block.model("_bottom" + if (part == "_lid") "_open$variant" else variant))

//    val bloc = Blocks.STONE_BRICKS
//    val texture: Texture = Texture()
//        .put(TextureKey.FRONT, bloc.model())
//        .put(TextureKey.SIDE, bloc.model())
//        .put(TextureKey.BACK, bloc.model())
//        .put(TextureKey.TOP, bloc.model())
//        .put(TextureKey.BOTTOM, bloc.model())
    return block(
        "parent/stone_chest$variant$part",
        TextureSlot.FRONT,
        TextureSlot.SIDE,
        TextureSlot.BACK,
        TextureSlot.TOP,
        TextureSlot.BOTTOM
    ).createWithSuffix(block, variant + part, texture, this.modelOutput)
}