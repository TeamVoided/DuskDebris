package org.teamvoided.dusk_debris.block

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.BooleanProperty
import org.teamvoided.dusk_debris.data.tags.DuskBlockTags
import org.teamvoided.dusk_debris.init.DuskParticles
import org.teamvoided.dusk_debris.util.addFaceParticle
import org.teamvoided.dusk_debris.util.addFaceParticleSpecialVelocity

class BrimchuteBlock(properties: Properties) : SixWayFacingBlock(properties) {

    init {
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP).setValue(LIT, false))
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(LIT)
    }

    override fun getStateForPlacement(ctx: BlockPlaceContext): BlockState {
        val state = super.getStateForPlacement(ctx)
        return state.setValue(LIT, brimchuteBlockShouldLight(ctx.level, state, ctx.clickedPos))
    }

    override fun updateShape(
        blockState: BlockState,
        direction: Direction,
        blockState2: BlockState,
        levelAccessor: LevelAccessor,
        blockPos: BlockPos,
        blockPos2: BlockPos
    ): BlockState {
        levelAccessor.scheduleTick(blockPos, this, BRIMCHUTE_UPDATE_DELAY)
        return super.updateShape(blockState, direction, blockState2, levelAccessor, blockPos, blockPos2)
    }

    override fun tick(
        blockState: BlockState,
        serverLevel: ServerLevel,
        blockPos: BlockPos,
        randomSource: RandomSource
    ) {
        if (brimchuteBlockShouldLight(serverLevel, blockState, blockPos) != blockState.getValue(LIT)) {
            serverLevel.setBlockAndUpdate(blockPos, blockState.cycle(LIT))
        }
    }

    override fun animateTick(blockState: BlockState, level: Level, blockPos: BlockPos, randomSource: RandomSource) {
        if (blockState.getValue(LIT)) {
            addFaceParticleSpecialVelocity(
                level,
                blockPos,
                blockState.getValue(FACING),
                randomSource,
                DuskParticles.BRIMCHUTE,
                0.5,
                0.5
            )
            if (randomSource.nextInt(7) == 0) {
                for (i in 0..randomSource.nextInt(randomSource.nextInt(7))) {
                    addFaceParticleSpecialVelocity(
                        level,
                        blockPos,
                        blockState.getValue(FACING),
                        randomSource,
                        ParticleTypes.LAVA,
                        5.0E-5,
                        0.5
                    )
                }
            }
        }
        super.animateTick(blockState, level, blockPos, randomSource)
    }

    companion object {
        val LIT: BooleanProperty = BlockStateProperties.LIT
        const val BRIMCHUTE_UPDATE_DELAY: Int = 4

        fun brimchuteBlockShouldLight(level: Level, state: BlockState, blockPos: BlockPos): Boolean {
            val facOpp = state.getValue(FACING).opposite
            Direction.entries.forEach {
                val state2 = level.getBlockState(blockPos.relative(it))
                if ((state.block == state2.block && state2.getValue(LIT) && state2.getValue(FACING) == it.opposite)
                    || (it == facOpp && state2.`is`(DuskBlockTags.BRIMCHUTE_LIGHTERS))
                ) {
                    return true
                }
            }
            return false
        }
    }
}