package org.teamvoided.dusk_debris.block

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.BlockParticleOption
import net.minecraft.core.particles.DustParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.EnchantmentTags
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.item.enchantment.EnchantmentHelper
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.GameRules
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.DecoratedPotBlock
import net.minecraft.world.level.block.HalfTransparentBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.IntegerProperty
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import org.joml.Vector3f
import org.teamvoided.dusk_debris.block.not_blocks.DuskProperties

class MemoryIceBlock(properties: Properties) : HalfTransparentBlock(properties) {

    init {
        registerDefaultState(
            stateDefinition.any().setValue(MEMORY_STATE, STATE_NORMAL)
        )
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        builder.add(MEMORY_STATE)
    }

    override fun canBeReplaced(blockState: BlockState, blockPlaceContext: BlockPlaceContext): Boolean =
        blockState.getValue(MEMORY_STATE) != STATE_NORMAL

    override fun updateShape(
        blockState: BlockState,
        direction: Direction,
        blockState2: BlockState,
        levelAccessor: LevelAccessor,
        blockPos: BlockPos,
        blockPos2: BlockPos
    ): BlockState {
        if (blockState.getValue(MEMORY_STATE) != STATE_NORMAL) {
            levelAccessor.tryScheduleTick(blockPos, this, EMPTY_LENGTH)
        }
        return super.updateShape(blockState, direction, blockState2, levelAccessor, blockPos, blockPos2)
    }

    override fun tick(
        blockState: BlockState,
        serverLevel: ServerLevel,
        blockPos: BlockPos,
        randomSource: RandomSource
    ) {
        val memoryState = blockState.getValue(MEMORY_STATE)
        if (memoryState == STATE_REMEMBERING) {
            serverLevel.setBlockAndUpdate(blockPos, blockState)
        } else if (memoryState == STATE_NOTHING) {
            serverLevel.tryScheduleTick(blockPos, this, REMEMBERING_LENGTH)
        }
    }


    override fun spawnAfterBreak(
        blockState: BlockState,
        serverLevel: ServerLevel,
        blockPos: BlockPos,
        itemStack: ItemStack,
        bl: Boolean
    ) {
        super.spawnAfterBreak(blockState, serverLevel, blockPos, itemStack, bl)
        if (serverLevel.gameRules.getBoolean(GameRules.RULE_DOBLOCKDROPS)
            && !EnchantmentHelper.hasTag(itemStack, EnchantmentTags.PREVENTS_ICE_MELTING)
            && serverLevel.setBlockAndUpdate(blockPos, this.defaultBlockState())
        ) {
            serverLevel.scheduleTick(blockPos, this, EMPTY_LENGTH)
        }
    }


    override fun onProjectileHit(
        level: Level,
        blockState: BlockState,
        blockHitResult: BlockHitResult,
        projectile: Projectile
    ) {
        val blockPos = blockHitResult.blockPos
        if (!level.isClientSide && projectile.mayInteract(level, blockPos) && projectile.mayBreak(level)) {
            level.setBlock(blockPos, blockState.setValue(MEMORY_STATE, STATE_NOTHING), 4)
            level.tryScheduleTick(blockPos, this, EMPTY_LENGTH)
        }
    }

    override fun getShape(
        blockState: BlockState,
        blockGetter: BlockGetter,
        blockPos: BlockPos,
        collisionContext: CollisionContext
    ): VoxelShape {
        return if (blockState.getValue(MEMORY_STATE) == STATE_NORMAL) {
            super.getShape(blockState, blockGetter, blockPos, collisionContext)
        } else {
            Shapes.empty()
        }
    }

    override fun animateTick(blockState: BlockState, level: Level, blockPos: BlockPos, r: RandomSource) {
        if (blockState.getValue(MEMORY_STATE) == STATE_REMEMBERING) {
            for (i in 0..r.nextInt(4)) {
                level.addParticle(
                    DustParticleOptions(Vector3f(1f), 1f),
                    blockPos.x + r.nextDouble(),
                    blockPos.y + r.nextDouble(),
                    blockPos.z + r.nextDouble(),
                    0.0, 0.0, 0.0
                )
                level.addParticle(
                    BlockParticleOption(ParticleTypes.BLOCK, this.defaultBlockState()),
                    blockPos.x + r.nextDouble(),
                    blockPos.y + r.nextDouble(),
                    blockPos.z + r.nextDouble(),
                    (r.nextDouble() - r.nextDouble()) * 0.2,
                    (r.nextDouble() - r.nextDouble()) * 0.2,
                    (r.nextDouble() - r.nextDouble()) * 0.2
                )
            }
        }
    }

    companion object {
        val MEMORY_STATE: IntegerProperty = DuskProperties.ACTIVITY
        const val STATE_NORMAL = 0
        const val STATE_REMEMBERING = 1
        const val STATE_NOTHING = 2

        private const val REMEMBERING_LENGTH = 20
        private const val EMPTY_LENGTH = 20

        private fun LevelAccessor.tryScheduleTick(pos: BlockPos, block: Block, delay: Int) {
            if (!this.blockTicks.willTickThisTick(pos, block)) {
                this.scheduleTick(pos, block, delay)
            }
        }
    }
}
