package org.teamvoided.dusk_debris.data.gen.providers.models.helpers

import net.minecraft.data.models.model.ModelTemplate
import net.minecraft.data.models.model.TextureSlot
import org.teamvoided.dusk_debris.DuskDebris.id
import java.util.Optional

data object DuskModels {
    val NETHERSHROOM_STALK = foliage("nethershroom_stalk", TextureSlot.PARTICLE, TextureSlot.PLANT, TextureSlot.CROSS)


    fun foliage(name: String, vararg slots: TextureSlot): ModelTemplate {
        return parent("foliage/$name", *slots)
    }

    fun foliage(name: String, suffix: String, vararg slots: TextureSlot): ModelTemplate {
        return parent("foliage/$name", suffix, *slots)
    }

    fun parent(name: String, vararg slots: TextureSlot): ModelTemplate {
        return block("parent/$name", *slots)
    }

    fun parent(name: String, suffix: String, vararg slots: TextureSlot): ModelTemplate {
        return block("parent/$name", suffix, *slots)
    }

    fun block(name: String, vararg slots: TextureSlot): ModelTemplate {
        return ModelTemplate(Optional.of(id("block/$name")), Optional.empty(), *slots)
    }

    fun block(name: String, suffix: String, vararg slots: TextureSlot): ModelTemplate {
        return ModelTemplate(Optional.of(id("block/$name")), Optional.of(suffix), *slots)
    }
}