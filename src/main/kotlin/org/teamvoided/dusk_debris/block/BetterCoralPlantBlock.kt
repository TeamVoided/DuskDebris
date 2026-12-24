package org.teamvoided.dusk_debris.block

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.SimpleWaterloggedBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.level.material.Fluids
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape
import org.teamvoided.dusk_debris.util.symmetricalBoxY

open class BetterCoralPlantBlock(deadBlock: Block, properties: Properties) : BetterCoralBlock(deadBlock, properties),
    SimpleWaterloggedBlock {

    init {
        this.registerDefaultState(
            this.stateDefinition.any()
                .setValue(MOISTURE, NEXT_TO_WATER_DIST)
                .setValue(WATERLOGGED, true)
        )
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(WATERLOGGED)
    }

    override fun updateShape(
        blockState: BlockState,
        direction: Direction,
        blockState2: BlockState,
        levelAccessor: LevelAccessor,
        blockPos: BlockPos,
        blockPos2: BlockPos
    ): BlockState {
        if (blockState.getValue(WATERLOGGED)) {
            levelAccessor.scheduleTick(blockPos, Fluids.WATER, Fluids.WATER.getTickDelay(levelAccessor))
        }
        if (direction == sturdyDirection(blockState) && !blockState.canSurvive(levelAccessor, blockPos)) {
            return Blocks.AIR.defaultBlockState()
        } else if (blockState.getValue(WATERLOGGED) && getDistanceAt(blockState2) != NEXT_TO_WATER_DIST) {
            blockChangeScheduleTick(levelAccessor, blockPos)
            return blockState
        } else {
            return super.updateShape(blockState, direction, blockState2, levelAccessor, blockPos, blockPos2)
        }
    }

    override fun tick(
        blockState: BlockState,
        serverLevel: ServerLevel,
        blockPos: BlockPos,
        randomSource: RandomSource
    ) {
        if (blockState.getValue(WATERLOGGED)) {
            serverLevel.setBlock(blockPos, blockState.setValue(MOISTURE, NEXT_TO_WATER_DIST), 3)
        } else {
            super.tick(blockState, serverLevel, blockPos, randomSource)
        }
    }

    override fun getShape(
        blockState: BlockState,
        blockGetter: BlockGetter,
        blockPos: BlockPos,
        collisionContext: CollisionContext
    ): VoxelShape {
        return SHAPE
    }

    override fun getStateForPlacement(blockPlaceContext: BlockPlaceContext): BlockState {
        val waterlog = blockPlaceContext.level.getFluidState(blockPlaceContext.clickedPos).type == Fluids.WATER
        return super.getStateForPlacement(blockPlaceContext).setValue(WATERLOGGED, waterlog)
    }

    override fun getFluidState(state: BlockState): FluidState {
        return if (state.getValue(WATERLOGGED)) Fluids.WATER.getSource(false)
        else super.getFluidState(state)
    }

    open fun sturdyDirection(blockState: BlockState): Direction = Direction.DOWN


    override fun canSurvive(blockState: BlockState, levelReader: LevelReader, blockPos: BlockPos): Boolean {
        return coralPlantCanSurvive(levelReader, blockPos, sturdyDirection(blockState))
    }

    companion object {
        val WATERLOGGED: BooleanProperty = BlockStateProperties.WATERLOGGED
        private val SHAPE: VoxelShape = symmetricalBoxY(2.0, 0.0, 15.0)
        fun coralPlantCanSurvive(levelReader: LevelReader, pos: BlockPos, direction: Direction): Boolean {
            val pos2 = pos.relative(direction.opposite)
            val state2 = levelReader.getBlockState(pos2)
            return state2.isFaceSturdy(levelReader, pos2, direction)
        }
    }
}