package org.teamvoided.dusk_debris.init.brain

import com.mojang.serialization.Codec
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.util.Unit
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import org.teamvoided.dusk_debris.DuskDebris.id
import org.teamvoided.dusk_debris.entity.jellyfish.AbstractJellyfishEntity
import org.teamvoided.dusk_debris.entity.jellyfish.ShockData
import org.teamvoided.dusk_debris.util.register
import java.util.*

object DuskMemoryModuleType {
    fun init() {}

    val IS_SLEEPING: MemoryModuleType<Boolean> = register("is_sleeping")
    val NEAREST_LEADER: MemoryModuleType<AbstractJellyfishEntity> = register("nearest_leader")
    val NEARBY_JELLYFISH_LEADERS: MemoryModuleType<MutableList<AbstractJellyfishEntity>> =
        register("nearby_jellyfish_leaders")
    //in reality the NEARBY_JELLYFISH_LEADERS memory is just nearby jellyfish minus irrelevant tinys


    val JELLYFISH_RAM: MemoryModuleType<Unit> = register("jellyfish_ram", Unit.CODEC)
    val JELLYFISH_RAM_PREPARING: MemoryModuleType<Unit> = register("jellyfish_ram_prepare", Unit.CODEC)
    val JELLYFISH_RAM_RECOVERING: MemoryModuleType<Unit> = register("jellyfish_ram_recover", Unit.CODEC)
    val JELLYFISH_RAM_COOLDOWN: MemoryModuleType<Unit> = register("jellyfish_ram_cooldown", Unit.CODEC)

    val JELLYFISH_SHOCK: MemoryModuleType<MutableList<ShockData>> = register("jellyfish_shock")

    private fun <U> register(string: String, codec: Codec<U>? = null): MemoryModuleType<U> {
        return BuiltInRegistries.MEMORY_MODULE_TYPE.register(
            id(string),
            MemoryModuleType(Optional.ofNullable(codec))
        )
    }
}