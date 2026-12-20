package org.teamvoided.dusk_debris.init.brain

import com.mojang.serialization.Codec
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.AgeableMob
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import org.teamvoided.dusk_debris.DuskDebris
import org.teamvoided.dusk_debris.DuskDebris.id
import org.teamvoided.dusk_debris.entity.jellyfish.AbstractJellyfishEntity
import org.teamvoided.dusk_debris.util.register
import java.util.*

object DuskMemoryModuleType {
    fun init() {}

    val IS_SLEEPING: MemoryModuleType<Boolean> = register("is_sleeping")
    val NEAREST_VISIBLE_LEADER: MemoryModuleType<AbstractJellyfishEntity> = register("nearest_visible_leader")

    private fun <U> register(string: String, codec: Codec<U>? = null): MemoryModuleType<U> {
        return BuiltInRegistries.MEMORY_MODULE_TYPE.register(
            id(string),
            MemoryModuleType(Optional.ofNullable(codec))
        )
    }
}