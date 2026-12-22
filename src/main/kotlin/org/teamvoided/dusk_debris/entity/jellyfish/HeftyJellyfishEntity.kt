package org.teamvoided.dusk_debris.entity.jellyfish

import net.minecraft.network.chat.Component
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.level.Level
import org.teamvoided.dusk_debris.init.DuskEntities

open class HeftyJellyfishEntity(entityType: EntityType<out PathfinderMob>, level: Level) :
    JellyfishEntity(entityType, level) {
    override val maxDeathTime: Long = DEATH_TIME

    open fun deathResultEntities(): List<EntityType<out JellyfishEntity>> {
        val list = mutableListOf<EntityType<out JellyfishEntity>>()
        for (i in 0..random.nextInt(3, 7)) {
            list.add(DuskEntities.TINY_JELLYFISH)
        }
        return list
    }

    override fun remove(removalReason: RemovalReason) {
        if (!level().isClientSide && isDeadOrDying) {
            deathResultEntities().forEach {
                val jellyfish = it.create(this.level())
                if (jellyfish != null) {
                    createNewJellyfishFromCopy(jellyfish, getRandomX(0.75), randomY * 0.75 + 0.5, getRandomZ(0.75))
                }
            }
        }
        super.remove(removalReason)
    }

    override fun brainInfo(list: MutableList<Component>) {
        brainMemoryText(this, JellyfishAi.HEFTY_MEMORY_TYPES, list)
    }

    companion object {
        private const val DEATH_TIME: Long = 2 * 20
    }
}