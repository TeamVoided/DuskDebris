package org.teamvoided.dusk_debris.entity.jellyfish

import net.minecraft.core.BlockPos

data class ShockData(val location: BlockPos, val diameter: Float, val damage: Float, var ticksLeft: Int) {

    fun tick() {
        if (ticksLeft % 10 == 0) {
            //TODO("damage entities")
        }
        ticksLeft -= 1
    }

    fun shouldRemove(): Boolean = ticksLeft <= 0

    //CLIENT DATA : location, diameter, ticksLeft?

    override fun toString(): String {
        return "ShockData{ location: ($location), diameter: $diameter, damage: $damage, ticksLeft: $ticksLeft }"
    }
}
