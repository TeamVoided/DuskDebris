package org.teamvoided.dusk_debris.init.brain

import com.mojang.serialization.Codec
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.monster.piglin.AbstractPiglin
import org.teamvoided.dusk_debris.DuskDebris.id
import org.teamvoided.dusk_debris.entity.jellyfish.JellyfishEntity
import org.teamvoided.dusk_debris.util.register
import java.util.*

object DuskMemoryModuleType {
    fun init() {}

    val IS_SLEEPING: MemoryModuleType<Boolean> = register("is_sleeping")
    val NEAREST_VISIBLE_LEADER: MemoryModuleType<JellyfishEntity> = register("nearest_visible_leader")
    val NEARBY_JELLYFISH_LEADERS: MemoryModuleType<MutableList<JellyfishEntity>> = register("nearby_jellyfish_leaders")
    val NEAREST_VISIBLE_JELLYFISH_LEADERS: MemoryModuleType<MutableList<JellyfishEntity>> = register("nearest_visible_jellyfish_leaders")
    //in reality the NEARBY_JELLYFISH_LEADERS memory is just nearby jellyfish minus irrelevant tinys


    private fun <U> register(string: String, codec: Codec<U>? = null): MemoryModuleType<U> {
        return BuiltInRegistries.MEMORY_MODULE_TYPE.register(
            id(string),
            MemoryModuleType(Optional.ofNullable(codec))
        )
    }
}