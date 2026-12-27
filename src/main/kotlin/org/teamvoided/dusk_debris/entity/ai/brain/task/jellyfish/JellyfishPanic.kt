package org.teamvoided.dusk_debris.entity.ai.brain.task.jellyfish

import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.DamageTypeTags
import net.minecraft.world.entity.ai.behavior.AnimalPanic
import org.teamvoided.dusk_debris.entity.jellyfish.JellyfishEntity

class JellyfishPanic(speed: Float) : AnimalPanic<JellyfishEntity>(speed, { DamageTypeTags.PANIC_CAUSES }) {
    override fun start(serverLevel: ServerLevel, pathfinderMob: JellyfishEntity, l: Long) {
        super.start(serverLevel, pathfinderMob, l)
        pathfinderMob.panicking = true
    }

    override fun stop(serverLevel: ServerLevel, pathfinderMob: JellyfishEntity, l: Long) {
        super.stop(serverLevel, pathfinderMob, l)
        pathfinderMob.panicking = false
    }
}