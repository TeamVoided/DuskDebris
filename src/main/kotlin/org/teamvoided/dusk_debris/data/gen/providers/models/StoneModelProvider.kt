package org.teamvoided.dusk_debris.data.gen.providers.models

import net.minecraft.data.models.BlockModelGenerators
import org.teamvoided.dusk_debris.init.DuskBlocks
import org.teamvoided.dusk_debris.util.model_helper.registerActive
import org.teamvoided.dusk_debris.util.model_helper.registerColdshard
import org.teamvoided.dusk_debris.util.model_helper.registerDust

object StoneModelProvider {
    fun BlockModelGenerators.generateStoneModels() {
        mythrock()
        stoneChests()
        dust()
        registerColdshard(DuskBlocks.COLDSHARD)
    }

    private fun BlockModelGenerators.mythrock() {
        createTrivialCube(DuskBlocks.MYTHROCK)
        registerActive(DuskBlocks.MYTHROCK_ARTERY)
        registerActive(DuskBlocks.MYTHROCK_HEART)

    }

    private fun BlockModelGenerators.stoneChests() {
        //this.stoneChest(DuskBlocks.STONE_CHEST)
    }


    private fun BlockModelGenerators.dust() {
        registerDust(DuskBlocks.DUST_BLOCK, DuskBlocks.DUST_FALLS, DuskBlocks.DUST_LAYER)
    }
}