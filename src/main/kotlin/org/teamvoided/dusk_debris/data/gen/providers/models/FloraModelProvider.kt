package org.teamvoided.dusk_debris.data.gen.providers.models

import net.minecraft.data.models.BlockModelGenerators
import net.minecraft.data.models.BlockModelGenerators.TintState
import org.teamvoided.dusk_debris.init.DuskBlocks
import org.teamvoided.dusk_debris.util.model_helper.brimchutePlant
import org.teamvoided.dusk_debris.util.model_helper.registerNethershroom
import org.teamvoided.dusk_debris.util.model_helper.registerNethershroomBlock
import org.teamvoided.dusk_debris.util.model_helper.registerNethershroomStalk

object FloraModelProvider {
    fun BlockModelGenerators.generateFloraModels() {
        netherFlora()
    }

    private fun BlockModelGenerators.netherFlora() {
        this.createPlant(DuskBlocks.TAINTED_FUNGUS, DuskBlocks.POTTED_TAINTED_FUNGUS, TintState.NOT_TINTED)
        this.registerNethershroomStalk(DuskBlocks.RED_NETHERSHROOM)
        this.registerNethershroomStalk(DuskBlocks.BLUE_NETHERSHROOM)
        this.registerNethershroom(DuskBlocks.LIGHT_BLUE_NETHERSHROOM)
        this.registerNethershroom(DuskBlocks.PURPLE_NETHERSHROOM)
        this.registerNethershroomBlock(DuskBlocks.LIGHT_BLUE_NETHERSHROOM_BLOCK)
        this.registerNethershroomBlock(DuskBlocks.PURPLE_NETHERSHROOM_BLOCK)
        this.registerNethershroomBlock(DuskBlocks.NETHERSHROOM_STEM)
        this.brimchutePlant(DuskBlocks.BRIMCHUTE)
        this.createTrivialCube(DuskBlocks.PRISPORDIAL_GROWTH_BLOCK)
    }
}