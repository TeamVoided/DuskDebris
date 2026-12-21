package org.teamvoided.dusk_debris.init.brain

import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.ai.sensing.SensorType
import net.minecraft.world.entity.ai.sensing.TemptingSensor
import org.teamvoided.dusk_debris.DuskDebris.id
import org.teamvoided.dusk_debris.entity.MarrowmawAi
import org.teamvoided.dusk_debris.entity.ai.brain.sensor.JellyfishAttackEntiySensor
import org.teamvoided.dusk_debris.entity.ai.brain.sensor.JellyfishSpecificSensor
import org.teamvoided.dusk_debris.entity.ai.brain.sensor.LeaderSensor
import org.teamvoided.dusk_debris.entity.ai.brain.sensor.MarrowmawAttackablesSensor
import java.util.function.Supplier

object DuskSensorType {
    fun init() {}

    //val JELLYFISH_ATTACK_ENTITY_SENSOR = register("jellyfish_attack_entity_sensor", ::JellyfishAttackEntiySensor)
    val JELLYFISH_LEADER_SENSOR: SensorType<JellyfishSpecificSensor> = register("jellyfish_leader_sensor", ::JellyfishSpecificSensor)

    val MARROWMAW_TEMPTATIONS: SensorType<TemptingSensor> =
        register("marrowmaw_temptations") { TemptingSensor(MarrowmawAi.temptations) }
    val MARROWMAW_ATTACKABLES: SensorType<MarrowmawAttackablesSensor> =
        register("marrowmaw_attackables", ::MarrowmawAttackablesSensor)


    private fun <U : Sensor<*>> register(id: String, factory: Supplier<U>): SensorType<U> {
        return Registry.register(BuiltInRegistries.SENSOR_TYPE, id(id), SensorType(factory))
    }
}