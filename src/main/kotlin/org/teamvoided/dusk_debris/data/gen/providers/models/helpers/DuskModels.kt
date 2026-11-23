package org.teamvoided.dusk_debris.data.gen.providers.models.helpers

import net.minecraft.data.models.model.ModelTemplate
import net.minecraft.data.models.model.TextureSlot
import org.teamvoided.dusk_debris.DuskDebris.id
import java.util.Optional

data object DuskModels {
    val NETHERSHROOM_STALK = foliage("nethershroom_stalk", TextureSlot.PARTICLE, TextureSlot.PLANT, TextureSlot.CROSS)

    //U_ = Upper, L_ = Lower, _B = Blank, _H = Hole
    val BRIMCHUTE_PLANT_LOWER_UB = brimchutePlant("lower_1")
    val BRIMCHUTE_PLANT_LOWER_LB = brimchutePlant("lower_2")
    val BRIMCHUTE_PLANT_LOWER_UH = brimchutePlant("lower_3")
    val BRIMCHUTE_PLANT_LOWER_LH = brimchutePlant("lower_4")
    val BRIMCHUTE_PLANT_UPPER_UB = brimchutePlant("upper_1")
    val BRIMCHUTE_PLANT_UPPER_LB = brimchutePlant("upper_2")
    val BRIMCHUTE_PLANT_UPPER_UH = brimchutePlant("upper_3")
    val BRIMCHUTE_PLANT_UPPER_LH = brimchutePlant("upper_4")
    val BRIMCHUTE_PLANT_CAP = parent("brimchute/cap", "_cap", TextureSlot.END)
    val BRIMCHUTE_PLANT_2D: List<List<ModelTemplate>> = listOf(
        listOf(
            BRIMCHUTE_PLANT_LOWER_UB,
            BRIMCHUTE_PLANT_LOWER_LB,
            BRIMCHUTE_PLANT_LOWER_UH,
            BRIMCHUTE_PLANT_LOWER_LH,
        ),
        listOf(
            BRIMCHUTE_PLANT_UPPER_UB,
            BRIMCHUTE_PLANT_UPPER_LB,
            BRIMCHUTE_PLANT_UPPER_UH,
            BRIMCHUTE_PLANT_UPPER_LH
        )
    )


    private fun brimchutePlant(name: String): ModelTemplate {
        return parent("brimchute/$name", "_$name", TextureSlot.SIDE, TextureSlot.END)
    }

    private fun foliage(name: String, vararg slots: TextureSlot): ModelTemplate {
        return parent("foliage/$name", *slots)
    }

    private fun foliage(name: String, suffix: String, vararg slots: TextureSlot): ModelTemplate {
        return parent("foliage/$name", suffix, *slots)
    }

    private fun parent(name: String, vararg slots: TextureSlot): ModelTemplate {
        return block("parent/$name", *slots)
    }

    private fun parent(name: String, suffix: String, vararg slots: TextureSlot): ModelTemplate {
        return block("parent/$name", suffix, *slots)
    }

    private fun block(name: String, vararg slots: TextureSlot): ModelTemplate {
        return ModelTemplate(Optional.of(id("block/$name")), Optional.empty(), *slots)
    }

    private fun block(name: String, suffix: String, vararg slots: TextureSlot): ModelTemplate {
        return ModelTemplate(Optional.of(id("block/$name")), Optional.of(suffix), *slots)
    }
}