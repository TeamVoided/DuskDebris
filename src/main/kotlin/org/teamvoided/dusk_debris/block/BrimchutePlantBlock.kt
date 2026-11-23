package org.teamvoided.dusk_debris.block

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import org.teamvoided.dusk_debris.block.not_blocks.DuskProperties
import org.teamvoided.dusk_debris.data.tags.DuskBlockTags
import org.teamvoided.dusk_debris.init.DuskParticles
import org.teamvoided.dusk_debris.util.symmetricalBoxY

class BrimchutePlantBlock(properties: Properties) : Block(properties) {

    init {
        registerDefaultState(stateDefinition.any().setValue(TIP, true).setValue(LIT, false))
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(TIP)
        builder.add(LIT)
    }

    override fun getStateForPlacement(ctx: BlockPlaceContext): BlockState? {
        return super.getStateForPlacement(ctx)?.setValue(LIT, brimchutePlantShouldLight(ctx.level, ctx.clickedPos))
    }

    override fun animateTick(blockState: BlockState, level: Level, blockPos: BlockPos, randomSource: RandomSource) {
        if (blockState.getValue(TIP) && blockState.getValue(LIT)) {
            level.addAlwaysVisibleParticle(
                DuskParticles.BRIMCHUTE_SMALL,
                true,
                blockPos.x + 0.25 + (randomSource.nextDouble() + randomSource.nextDouble()) * 0.5,
                blockPos.y + 0.75 + randomSource.nextDouble() + randomSource.nextDouble(),
                blockPos.z + 0.25 + (randomSource.nextDouble() + randomSource.nextDouble()) * 0.5,
                0.0,
                0.07,
                0.0
            )
            if (randomSource.nextInt(7) == 0) {
                for (i in 0..randomSource.nextInt(3)) {
                    level.addParticle(
                        ParticleTypes.LAVA,
                        blockPos.x + 0.5,
                        blockPos.y + 0.5,
                        blockPos.z + 0.5,
                        randomSource.nextDouble() - 0.5,
                        5.0E-5,
                        randomSource.nextDouble() - 0.5
                    )
                }
            }
        }
        super.animateTick(blockState, level, blockPos, randomSource)
    }

    override fun canSurvive(blockState: BlockState, levelReader: LevelReader, blockPos: BlockPos): Boolean {
        return levelReader.getBlockState(blockPos.below()).`is`(DuskBlockTags.BRIMCHUTES_PLACE_ON)
    }

    override fun getShape(
        blockState: BlockState,
        blockGetter: BlockGetter,
        blockPos: BlockPos,
        collisionContext: CollisionContext
    ): VoxelShape {
        val voxelShape = if (blockState.getValue(TIP)) TIP_SHAPE else SHAPE
        val vec3 = blockState.getOffset(blockGetter, blockPos)
        return voxelShape.move(vec3.x, vec3.y, vec3.z)
    }

    override fun updateShape(
        blockState: BlockState,
        direction: Direction,
        blockState2: BlockState,
        levelAccessor: LevelAccessor,
        blockPos: BlockPos,
        blockPos2: BlockPos
    ): BlockState {
        if (!blockState.canSurvive(levelAccessor, blockPos)) {
            levelAccessor.scheduleTick(blockPos, this, 1)
        } else if (direction == Direction.DOWN) {
            levelAccessor.scheduleTick(blockPos, this, BrimchuteBlock.BRIMCHUTE_UPDATE_DELAY)
        }
        return blockState.setValue(TIP, blockState2.`is`(this))
    }

    override fun tick(
        blockState: BlockState,
        serverLevel: ServerLevel,
        blockPos: BlockPos,
        randomSource: RandomSource
    ) {
        if (!blockState.canSurvive(serverLevel, blockPos)) {
            serverLevel.destroyBlock(blockPos, true)
        } else if (brimchutePlantShouldLight(serverLevel, blockPos) != blockState.getValue(LIT)) {
            serverLevel.setBlockAndUpdate(blockPos, blockState.cycle(LIT))
        }
    }

    companion object {
        val LIT: BooleanProperty = BlockStateProperties.LIT
        val TIP: BooleanProperty = DuskProperties.TIP
        val SHAPE: VoxelShape = symmetricalBoxY(4.0, 0.0, 16.0)
        val TIP_SHAPE: VoxelShape = Shapes.or(symmetricalBoxY(4.0, 0.0, 8.0), symmetricalBoxY(3.0, 8.0, 12.0))

        private fun brimchutePlantShouldLight(level: Level, blockPos: BlockPos): Boolean {
            val belowState = level.getBlockState(blockPos.below())
            if (belowState.`is`(DuskBlockTags.BRIMCHUTES) && !belowState.getOptionalValue(LIT).isEmpty) {
                return belowState.getValue(LIT)
            }
            return belowState.`is`(DuskBlockTags.BRIMCHUTE_LIGHTERS)
        }
    }
}