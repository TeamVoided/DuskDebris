package org.teamvoided.dusk_debris.entity

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.AnimationState
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.behavior.PositionTracker
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities
import net.minecraft.world.entity.ai.memory.WalkTarget
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import org.teamvoided.dusk_debris.net.s2c.BrainInfoPayload
import org.teamvoided.dusk_debris.util.text
import kotlin.jvm.optionals.getOrNull

interface DebugBrainInfo {
    var displayBrainData: MutableList<Component>
    var hideDebug: Boolean


    fun sendData(entity: Mob) { //put in  [ tick() ]
        if (entity.level().isClientSide || hideDebug) return

        val data = mutableListOf<Component>()
        buildInfo(data)

        for (player in entity.level().players()) {
            if (player is ServerPlayer) {
                ServerPlayNetworking.send(player, BrainInfoPayload(entity.id, data))
            }
        }
    }

    fun buildInfo(list: MutableList<Component>)

    fun toggleDebugText(player: Player, vec3: Vec3, hand: InteractionHand): Boolean {
        if (hand == InteractionHand.MAIN_HAND && player.getItemInHand(hand).isEmpty) {
            hideDebug = !hideDebug
            return true
        }
        return false
    }

    fun brainMemoryText(entity: Mob, list: MutableList<Component>) {
        list.add(text("Current Memories: ").withColor(COLOR_DEFAULT))
        for (memory in MarrowmawAi.MEMORY_TYPES) {
            if (entity.getBrain().hasMemoryValue(memory)) {
                when (val mem = entity.getBrain().getMemory(memory).getOrNull()) {
                    is NearestVisibleLivingEntities -> {
                        list.add(text("  - $memory:").withColor(COLOR_LIST))
                        mem.findAll { true }.forEach {
                            list.add(text("    - ${it.type}, ${it.blockPosition()}").withColor(COLOR_SUB_LIST))
                        }
                    }

                    is PositionTracker -> list.add(
                        text("  - $memory, ${mem.currentBlockPosition()}").withColor(
                            COLOR_LIST
                        )
                    )

                    is WalkTarget -> list.add(
                        text("  - $memory, ${mem.target.currentBlockPosition()}").withColor(COLOR_LIST)
                    )

                    else -> list.add(text("  - $memory, $mem").withColor(COLOR_LIST))
                }
            } else {
                list.add(text("  - $memory, empty").withColor(COLOR_LIST))
            }
        }
    }

    fun animationMemoryText(
        entity: Mob,
        animationsList: List<Pair<String, AnimationState>>,
        list: MutableList<Component>
    ) {
        list.add(text("Current Animations: ").withColor(COLOR_DEFAULT))
        animationsList.forEach { (string, state) ->
            list.add(text("  - $string, ${state.isStarted}").withColor(if (state.isStarted) COLOR_LIST else COLOR_SUB_LIST))
        }
    }

    companion object {
        const val COLOR_ENTITY_TYPE = 0xFFFF00
        const val COLOR_DEFAULT = 0xEE6666
        const val COLOR_LIST = 0xDDDDDD
        const val COLOR_SUB_LIST = 0xAAAAAA
    }
}