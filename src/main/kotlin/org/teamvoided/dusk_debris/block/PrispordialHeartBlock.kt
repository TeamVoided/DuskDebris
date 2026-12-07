package org.teamvoided.dusk_debris.block

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.BlockTags
import net.minecraft.util.RandomSource
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.DirectionProperty
import java.util.function.Predicate

class PrispordialHeartBlock(properties: Properties) : Block(properties) {
    override fun randomTick(
        blockState: BlockState,
        serverLevel: ServerLevel,
        blockPos: BlockPos,
        randomSource: RandomSource
    ) {
        if (randomSource.nextInt(20) == 0) {
            Direction.entries.shuffled().forEach {
                val state2 = serverLevel.getBlockState(blockPos.relative(it))
                if (state2.`is`(BlockTags.REPLACEABLE) || state2.block is PrispordialGrowthBlock) {
                    return
                }
            }
        }
    }

    fun placeBlockAlong(
        serverLevel: ServerLevel,
        pos: BlockPos,
        sourcePos: BlockPos,
        lastDir: Direction,
        randomSource: RandomSource
    ) {
        val dir: Direction = if (randomSource.nextInt(7) == 0) {
            when (lastDir.axis) {
                Direction.Axis.X -> AXIS_X
                Direction.Axis.Y -> AXIS_Y
                Direction.Axis.Z -> AXIS_Z
            }.random()
        } else lastDir
        val pos2 = pos.relative(dir)
        if (!serverLevel.isInWorldBounds(pos2)) return
        Direction.entries.shuffled().forEach {
            val state2 = serverLevel.getBlockState(pos.relative(it))
            if (state2.`is`(BlockTags.REPLACEABLE) || state2.block is PrispordialGrowthBlock) {
                return
            }
        }
    }

    companion object {
        private val AXIS_X: List<Direction> = axis(Direction.Axis.X)
        private val AXIS_Y: List<Direction> = axis(Direction.Axis.Y)
        private val AXIS_Z: List<Direction> = axis(Direction.Axis.Z)

        private fun axis(axis: Direction.Axis): List<Direction> {
            val list = Direction.entries.toMutableList()
            list.forEach { if (it.axis == axis) list.remove(it) }
            return list
        }
    }
}