package org.teamvoided.dusk_debris.block.throwable_bomb

import net.minecraft.core.BlockPos
import net.minecraft.world.level.ExplosionDamageCalculator
import net.minecraft.world.level.Level
import org.teamvoided.dusk_debris.entity.projectile.throwable_bomb.BonecallerEntity

open class BonecallerBlock(settings: Properties) : AbstractThrwowableBombBlock(settings) {
    override fun explode(world: Level, pos: BlockPos, explosionBehavior: ExplosionDamageCalculator) {
        world.destroyBlock(pos, false)
        val bombEntity = BonecallerEntity(
            pos.x.toDouble() + 0.5,
            pos.y.toDouble() + Math.random() * 0.8,
            pos.z.toDouble() + 0.5,
            world
        )
        world.addFreshEntity(bombEntity)
    }
}