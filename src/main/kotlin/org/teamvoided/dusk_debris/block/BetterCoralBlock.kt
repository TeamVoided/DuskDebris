package org.teamvoided.dusk_debris.block

import net.minecraft.core.BlockPos
import net.minecraft.core.BlockPos.MutableBlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.CoralBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.IntegerProperty
import org.teamvoided.dusk_debris.data.tags.DuskFluidTags
import org.teamvoided.voidlib.helpers.block.asBlock
import kotlin.math.min

open class BetterCoralBlock(val deadBlock: Block, properties: Properties) : CoralBlock(deadBlock, properties) {
    init {
        this.registerDefaultState(
            this.stateDefinition.any()
                .setValue(MOISTURE, NEXT_TO_WATER_DIST)
        )
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(MOISTURE)
    }

    override fun tick(
        blockState: BlockState,
        serverLevel: ServerLevel,
        blockPos: BlockPos,
        randomSource: RandomSource
    ) {
        serverLevel.setBlock(blockPos, updateDistance(blockState, serverLevel, blockPos), 3)
        if (coralCanDie(blockState)) {
            setBlockToDead(serverLevel, blockPos)
        }
    }

    override fun updateShape(
        blockState: BlockState,
        direction: Direction,
        blockState2: BlockState,
        levelAccessor: LevelAccessor,
        blockPos: BlockPos,
        blockPos2: BlockPos
    ): BlockState {
        val distanceAt: Int = getDistanceAt(blockState2)
        if (coralCanDie(distanceAt) || blockState.getValue(MOISTURE) != distanceAt) {
            blockChangeScheduleTick(levelAccessor, blockPos)
        }

        return blockState
    }

    override fun getStateForPlacement(blockPlaceContext: BlockPlaceContext): BlockState {
        val blockState = this.defaultBlockState()
        return updateDistance(blockState, blockPlaceContext.level, blockPlaceContext.clickedPos)
    }

    fun setBlockToDead(serverLevel: ServerLevel, blockPos: BlockPos) {
        serverLevel.setBlock(blockPos, deadBlock.defaultBlockState(), 2)
    }

    open fun updateDistance(
        blockState: BlockState,
        levelAccessor: LevelAccessor,
        blockPos: BlockPos
    ): BlockState {
        var distance = DIE_DIST
        val mutableBlockPos = MutableBlockPos()

        for (direction in Direction.entries) {
            mutableBlockPos.setWithOffset(blockPos, direction)
            distance = min(
                distance,
                getDistanceAt(levelAccessor.getBlockState(mutableBlockPos))
            )
            if (distance == NEXT_TO_WATER_DIST) {
                break
            }
        }

        return blockState.setValue(MOISTURE, distance)
    }

    fun coralCanDie(blockState: BlockState): Boolean = coralCanDie(blockState.getValue(MOISTURE))
    fun coralCanDie(moisture: Int): Boolean = moisture >= DIE_DIST
    fun blockChangeScheduleTick(levelAccessor: LevelAccessor, blockPos: BlockPos) {
        return levelAccessor.scheduleTick(blockPos, this, 60 + levelAccessor.random.nextInt(40))
    }

    companion object {
        const val DIE_DIST: Int = 7
        const val NEXT_TO_WATER_DIST: Int = 0
        val MOISTURE: IntegerProperty = BlockStateProperties.MOISTURE

//        fun Block.copyWithProperties(oldState: BlockState): BlockState {
//            val state = this.defaultBlockState()
//            oldState.values.forEach { (property, comparable) ->
//                val old = oldState.getValue(property)
//                state.setValue(property,old)
//            }
//            return state
//        }

        fun getDistanceAt(neighborState: BlockState): Int = getDistanceAtOrNull(neighborState) ?: (DIE_DIST)
        fun getDistanceAtOrNull(neighborState: BlockState): Int? {
            return if (neighborState.fluidState.`is`(DuskFluidTags.CORAL_HYDRATOR)) {
                NEXT_TO_WATER_DIST
            } else if (neighborState.hasProperty(MOISTURE)) {
                min(DIE_DIST, neighborState.getValue(MOISTURE) + 1)
            } else {
                null
            }
        }
    }
}
