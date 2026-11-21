package org.teamvoided.dusk_debris.init.worldgen

import net.fabricmc.fabric.api.biome.v1.BiomeModifications
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors
import net.fabricmc.fabric.api.biome.v1.ModificationPhase
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBiomeTags
import net.minecraft.resources.ResourceKey
import net.minecraft.tags.TagKey
import net.minecraft.world.level.biome.Biome
import net.minecraft.world.level.dimension.LevelStem
import net.minecraft.world.level.levelgen.GenerationStep
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver
import net.minecraft.world.level.levelgen.placement.PlacedFeature
import org.teamvoided.dusk_debris.DuskDebris.id
import org.teamvoided.dusk_debris.data.tags.DuskBiomeTags
import org.teamvoided.dusk_debris.data.worldgen.DuskPlacedFeatures
import java.util.function.Predicate


object DuskBiomeModifications {
    fun init() {
        addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            DuskPlacedFeatures.LIGHT_BLUE_NETHERSHROOM_PATCH,
            ConventionalBiomeTags.IS_NETHER,
            DuskBiomeTags.WARPED
        )
        addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            DuskPlacedFeatures.WARPED_LIGHT_BLUE_NETHERSHROOM_PATCH,
            DuskBiomeTags.WARPED,
        )
        addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            DuskPlacedFeatures.PURPLE_NETHERSHROOM_PATCH,
            ConventionalBiomeTags.IS_NETHER,
            DuskBiomeTags.CRIMSON
        )
        addFeature(
            GenerationStep.Decoration.VEGETAL_DECORATION,
            DuskPlacedFeatures.CRIMSON_PURPLE_NETHERSHROOM_PATCH,
            DuskBiomeTags.CRIMSON
        )

//        addFeature(
//            GenerationStep.Feature.LOCAL_MODIFICATIONS,
//            DuskPlacedFeatures.TORUS,
//            DuskBiomeTags.TEST
//        )

//        addFeature(
//            GenerationStep.Feature.LOCAL_MODIFICATIONS,
//            DuskPlacedFeatures.OVERWORLD_TORUS,
//            BiomeTags.OVERWORLD
//        )

//        addCarver(
//            DuskConfiguredCarvers.LAKE,
//            BiomeTags.OVERWORLD
//        )

        //addCarver(
        //    DuskConfiguredCarvers.AMETHYST_GEODE,
        //    BiomeSelectors.foundInOverworld()
        //        .and(tagNo(ConventionalBiomeTags.IS_DEEP_OCEAN))
        //)

        //addFeature(
        //    GenerationStep.Feature.LOCAL_MODIFICATIONS,
        //    DuskPlacedFeatures.LARGE_ROCK_SPIRE,
        //    BiomeSelectors.foundInOverworld()
        //        .and(tagNo(ConventionalBiomeTags.IS_RIVER))
        //)

    }

    private fun addFeature(
        generationStep: GenerationStep.Decoration,
        placed: ResourceKey<PlacedFeature>,
        biome: TagKey<Biome>
    ) = addFeature(generationStep, placed, tag(biome))

    private fun addFeature(
        generationStep: GenerationStep.Decoration,
        placed: ResourceKey<PlacedFeature>,
        include: TagKey<Biome>,
        exclude: TagKey<Biome>
    ) = addFeature(generationStep, placed, tag(include).and(tagNo(exclude)))

    private fun addFeature(
        generationStep: GenerationStep.Decoration,
        placed: ResourceKey<PlacedFeature>,
        biome: Predicate<BiomeSelectionContext>
    ) = BiomeModifications.create(id(name("feature", placed))).add(ModificationPhase.ADDITIONS, biome) { it ->
        it.generationSettings.addFeature(generationStep, placed)
    }

    private fun addCarver(
        placed: ResourceKey<ConfiguredWorldCarver<*>>,
        biome: TagKey<Biome>,
    ) = addCarver(placed, BiomeSelectors.tag(biome))

    private fun addCarver(
        placed: ResourceKey<ConfiguredWorldCarver<*>>,
        include: TagKey<Biome>,
        exclude: TagKey<Biome>
    ) = addCarver(placed, BiomeSelectors.tag(include).and(tagNo(exclude)))


    private fun addCarver(
        placed: ResourceKey<ConfiguredWorldCarver<*>>,
        biome: Predicate<BiomeSelectionContext>
    ) = BiomeModifications.create(id(name("carver", placed))).add(ModificationPhase.ADDITIONS, biome) { it ->
        it.generationSettings.addCarver(GenerationStep.Carving.AIR, placed)
    }

    private fun tagNo(tag: TagKey<Biome>): Predicate<BiomeSelectionContext> = Predicate { !it.hasTag(tag) }
    private fun tag(tag: TagKey<Biome>): Predicate<BiomeSelectionContext> = Predicate { it.hasTag(tag) }
    private fun name(type: String, key: ResourceKey<*>): String = "add_${type}_" + key.location().path

    private fun notFoundInTheEnd(): Predicate<BiomeSelectionContext> =
        Predicate { !it.canGenerateIn(LevelStem.END) }
}