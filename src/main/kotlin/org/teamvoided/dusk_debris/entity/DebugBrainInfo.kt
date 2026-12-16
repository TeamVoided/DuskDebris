package org.teamvoided.dusk_debris.entity

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.player.Player
import net.minecraft.world.phys.Vec3
import org.teamvoided.dusk_debris.net.s2c.BrainInfoPayload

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
}