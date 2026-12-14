package org.teamvoided.dusk_debris.init.brain

import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.ai.sensing.SensorType
import org.teamvoided.dusk_debris.DuskDebris.id
import org.teamvoided.dusk_debris.entity.ai.brain.sensor.GiantEnemyJellyfishAttackEntiySensor
import java.util.function.Supplier

object DuskMemoryModuleType {



    private fun <U : MemoryModuleType<*>> register(id: String, factory: Supplier<U>): MemoryModuleType<U> {
        return Registry.register(BuiltInRegistries.MEMORY_MODULE_TYPE, id(id), MemoryModuleType(factory))
    }
}