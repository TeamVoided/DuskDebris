package org.teamvoided.dusk_debris.util.model_helper

import net.minecraft.data.models.BlockModelGenerators
import net.minecraft.data.models.blockstates.*
import net.minecraft.data.models.blockstates.VariantProperties.Rotation
import net.minecraft.data.models.model.*
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.properties.BambooLeaves
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import org.teamvoided.dusk_debris.DuskDebris.id
import org.teamvoided.dusk_debris.block.BrimchutePlantBlock
import org.teamvoided.dusk_debris.block.NethershroomPlantBlock
import org.teamvoided.dusk_debris.block.NethershroomStalkBlock
import org.teamvoided.dusk_debris.data.gen.providers.models.helpers.DuskModels
import org.teamvoided.dusk_debris.util.model
import java.util.function.IntFunction
import java.util.stream.Collectors
import java.util.stream.IntStream

fun BlockModelGenerators.registerNethershroomStalk(block: Block) {
    this.skipAutoItemBlock(block)
    this.createSimpleFlatItemModel(block.asItem())

    val stemTex = TextureMapping()
        .put(TextureSlot.CROSS, block.model("_stem"))
    val shroomTex = stemTex
        .put(TextureSlot.PLANT, TextureMapping.getBlockTexture(block))
        .put(TextureSlot.PARTICLE, TextureMapping.getItemTexture(block.asItem()))

    val isDown = (block as NethershroomStalkBlock).down
    val shroom: List<Variant> = createRotatedVariantsWithRotation(
        DuskModels.NETHERSHROOM_STALK.create(block, shroomTex, this.modelOutput),
        isDown
    )
    val stalk: Variant = Variant.variant()
        .with(VariantProperties.MODEL, ModelTemplates.CROSS.createWithSuffix(block, "_stem", stemTex, this.modelOutput))
    if (isDown) {
        stalk.with(VariantProperties.X_ROT, Rotation.R180)
    }

    this.blockStateOutput.accept(
        MultiVariantGenerator.multiVariant(block)
            .with(PropertyDispatch.property(NethershroomStalkBlock.SHROOM).select(true, shroom).select(false, stalk))
    )
}


private fun createRotatedVariantsWithRotation(resourceLocation: ResourceLocation, boolean: Boolean): List<Variant> {
    val list = mutableListOf(
        Variant.variant().with(VariantProperties.MODEL, resourceLocation),
        Variant.variant().with(VariantProperties.MODEL, resourceLocation).with(VariantProperties.Y_ROT, Rotation.R90),
        Variant.variant().with(VariantProperties.MODEL, resourceLocation).with(VariantProperties.Y_ROT, Rotation.R180),
        Variant.variant().with(VariantProperties.MODEL, resourceLocation).with(VariantProperties.Y_ROT, Rotation.R270),
    )
    if (boolean) {
        list.forEachIndexed { idx, variant ->
            list[idx] = variant.with(VariantProperties.X_ROT, Rotation.R180)
        }
    }
    return list
}

fun BlockModelGenerators.registerNethershroom(block: Block) {
    this.skipAutoItemBlock(block)
    this.createSimpleFlatItemModel(block)
    val texture = TextureMapping()
        .put(TextureSlot.CROSS, TextureMapping.getBlockTexture(block))
    val textureSquish = TextureMapping()
        .put(TextureSlot.PARTICLE, TextureMapping.getBlockTexture(block))
        .put(TextureSlot.CROSS, TextureMapping.getBlockTexture(block, "_squished"))
    val model = ModelTemplates.CROSS.create(block, texture, this.modelOutput)
    val modelSquished = ModelTemplates.CROSS.createWithSuffix(block, "_squished", textureSquish, this.modelOutput)
    this.blockStateOutput.accept(
        MultiVariantGenerator.multiVariant(block).with(
            PropertyDispatch.property(NethershroomPlantBlock.SQUISHED).generate {
                Variant.variant().with(VariantProperties.MODEL, if (it == 0) model else modelSquished)
            }
        )
    )
}

fun BlockModelGenerators.registerNethershroomBlock(nethershroomBlock: Block) {
    val texture = ModelTemplates.SINGLE_FACE.create(
        nethershroomBlock, TextureMapping.defaultTexture(nethershroomBlock),
        this.modelOutput
    )
    val insideTexture = id("block/nethershroom_block_inside")
    this.blockStateOutput.accept(
        MultiPartGenerator.multiPart(nethershroomBlock).with(
            Condition.condition().term(BlockStateProperties.NORTH, true),
            Variant.variant().with(VariantProperties.MODEL, texture)
        ).with(
            Condition.condition().term(BlockStateProperties.EAST, true),
            Variant.variant().with(VariantProperties.MODEL, texture).with(VariantProperties.Y_ROT, Rotation.R90)
                .with(VariantProperties.UV_LOCK, true)
        ).with(
            Condition.condition().term(BlockStateProperties.SOUTH, true),
            Variant.variant().with(VariantProperties.MODEL, texture).with(VariantProperties.Y_ROT, Rotation.R180)
                .with(VariantProperties.UV_LOCK, true)
        ).with(
            Condition.condition().term(BlockStateProperties.WEST, true),
            Variant.variant().with(VariantProperties.MODEL, texture).with(VariantProperties.Y_ROT, Rotation.R270)
                .with(VariantProperties.UV_LOCK, true)
        ).with(
            Condition.condition().term(BlockStateProperties.UP, true),
            Variant.variant().with(VariantProperties.MODEL, texture).with(VariantProperties.X_ROT, Rotation.R270)
                .with(VariantProperties.UV_LOCK, true)
        ).with(
            Condition.condition().term(BlockStateProperties.DOWN, true),
            Variant.variant().with(VariantProperties.MODEL, texture).with(VariantProperties.X_ROT, Rotation.R90)
                .with(VariantProperties.UV_LOCK, true)
        ).with(
            Condition.condition().term(BlockStateProperties.NORTH, false),
            Variant.variant().with(VariantProperties.MODEL, insideTexture)
        ).with(
            Condition.condition().term(BlockStateProperties.EAST, false),
            Variant.variant().with(VariantProperties.MODEL, insideTexture).with(VariantProperties.Y_ROT, Rotation.R90)
                .with(VariantProperties.UV_LOCK, false)
        ).with(
            Condition.condition().term(BlockStateProperties.SOUTH, false),
            Variant.variant().with(VariantProperties.MODEL, insideTexture).with(VariantProperties.Y_ROT, Rotation.R180)
                .with(VariantProperties.UV_LOCK, false)
        ).with(
            Condition.condition().term(BlockStateProperties.WEST, false),
            Variant.variant().with(VariantProperties.MODEL, insideTexture).with(VariantProperties.Y_ROT, Rotation.R270)
                .with(VariantProperties.UV_LOCK, false)
        ).with(
            Condition.condition().term(BlockStateProperties.UP, false),
            Variant.variant().with(VariantProperties.MODEL, insideTexture).with(VariantProperties.X_ROT, Rotation.R270)
                .with(VariantProperties.UV_LOCK, false)
        ).with(
            Condition.condition().term(BlockStateProperties.DOWN, false),
            Variant.variant().with(VariantProperties.MODEL, insideTexture).with(VariantProperties.X_ROT, Rotation.R90)
                .with(VariantProperties.UV_LOCK, false)
        )
    )
    this.delegateItemModel(
        nethershroomBlock, TexturedModel.CUBE.createWithSuffix(
            nethershroomBlock, "_inventory",
            this.modelOutput
        )
    )
}

fun BlockModelGenerators.brimchutePlant(block: Block) {
    this.skipAutoItemBlock(block)
    this.createSimpleFlatItemModel(block.asItem())

    val endTex = TextureMapping().put(TextureSlot.END, block.model("_end"))
    val fullTex = endTex.put(TextureSlot.SIDE, block.model())
    val fullLitTex =
        TextureMapping().put(TextureSlot.END, block.model("_end_lit")).put(TextureSlot.SIDE, block.model("_lit"))
    this.blockStateOutput.accept(
        MultiPartGenerator.multiPart(block)
            .with(
                Condition.condition().term(BrimchutePlantBlock.LIT, false),
                createBrimchuteModels(block, fullTex, false, false)
            )
            .with(
                Condition.condition().term(BrimchutePlantBlock.LIT, false).term(BrimchutePlantBlock.TIP, true),
                createBrimchuteModels(block, fullTex, true, false)
            )
            .with(
                Condition.condition().term(BrimchutePlantBlock.LIT, true),
                createBrimchuteModels(block, fullLitTex, false, true)
            )
            .with(
                Condition.condition().term(BrimchutePlantBlock.LIT, true).term(BrimchutePlantBlock.TIP, true),
                createBrimchuteModels(block, fullLitTex, true, true)
            )
            .with(
                Condition.condition().term(BrimchutePlantBlock.TIP, false),
                Variant.variant().with(
                    VariantProperties.MODEL,
                    DuskModels.BRIMCHUTE_PLANT_CAP.create(block, endTex, this.modelOutput)
                )
            )
        //may add leaves?
    )
    //TODO("FIX PLEASE IT NO WORK")
}

private fun BlockModelGenerators.createBrimchuteModels(
    block: Block,
    texture: TextureMapping,
    isUpper: Boolean,
    isLit: Boolean,
): MutableList<Variant> {
    return IntStream.range(0, 4).mapToObj(IntFunction { ix: Int ->
        Variant.variant().with(
            VariantProperties.MODEL,
            DuskModels.BRIMCHUTE_PLANT_2D[if (isUpper) 1 else 0][ix]
                .createWithSuffix(block, if (isLit) "_lit" else "", texture, this.modelOutput)
        )
    }).collect(Collectors.toList())
}