package org.teamvoided.dusk_debris.commands

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands.argument
import net.minecraft.commands.Commands.literal
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.Display.BillboardConstraints
import net.minecraft.world.entity.Display.TextDisplay
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.animal.sniffer.Sniffer
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import org.teamvoided.dusk_debris.entity.jellyfish.AbstractJellyfishEntity
import org.teamvoided.dusk_debris.entity.raccoon.RaccoonEntity
import org.teamvoided.dusk_debris.entity.raccoon.RaccoonStates
import org.teamvoided.dusk_debris.entity.raccoon.RaccoonStates.Companion.setState
import org.teamvoided.dusk_debris.init.DuskEntities
import org.teamvoided.dusk_debris.init.DuskRegistryKeys
import org.teamvoided.dusk_debris.util.variant

object MobVariantCommands {
    const val SUMMONED_STRING: String = "summoned_with_command"

    fun killSummoned(cx: CommandContext<CommandSourceStack>): Int {
        cx.source.level.server.commands.performPrefixedCommand(cx.source, "/kill @e[tag=$SUMMONED_STRING]")
        return 1
    }

    fun sniffer(cx: CommandContext<CommandSourceStack>): Int {
        val world = cx.source.level
        val sourcePos = cx.source.position ?: return 0
        world.registryAccess().registryOrThrow(DuskRegistryKeys.SNIFFER_VARIANT).holders().toList()
            .forEachIndexed { variantIdx, variant ->
                val pos = sourcePos.add(EntityType.SNIFFER.width * 2.0 * variantIdx, 0.0, 0.0)

                val sniffer = lobotomize(Sniffer(EntityType.SNIFFER, world))
                sniffer.setPos(pos)
                sniffer.variant = variant
                world.addFreshEntity(sniffer)
                sniffer.isBaby
                sniffer.setPos(pos.add(0.0, sniffer.bbHeight.toDouble(), 0.0))
                world.addFreshEntity(sniffer)

                val name = TextDisplay(EntityType.TEXT_DISPLAY, world)
                name.setPos(pos.add(0.0, 3.0, 0.0))
                name.text = Component.literal(variant.unwrapKey().get().location().toString())
                name.billboardConstraints = BillboardConstraints.CENTER
                name.addTag(SUMMONED_STRING)
                world.addFreshEntity(name)

            }
        return 1
    }

    fun raccoon(cx: CommandContext<CommandSourceStack>): Int {
        val world = cx.source.level
        val sourcePos = cx.source.position ?: return 0
        world.registryAccess().registryOrThrow(DuskRegistryKeys.RACCOON_VARIANT).holders().toList()
            .forEachIndexed { variantIdx, variant ->
                val variantOffset = DuskEntities.RACCOON.width * 5.0 * variantIdx
                RaccoonStates.entries.forEachIndexed { stateIdx, state ->
                    val pos = sourcePos.add(
                        variantOffset,
                        0.0,
                        DuskEntities.RACCOON.width * 5.0 * -stateIdx
                    )

                    val raccoon = lobotomize(RaccoonEntity(DuskEntities.RACCOON, world))
                    raccoon.setPos(pos)
                    raccoon.variant = variant
                    raccoon.setState(state)
                    raccoon.setItemSlot(EquipmentSlot.MAINHAND, ItemStack(Items.EMERALD))
                    world.addFreshEntity(raccoon)
                    //raccoon.isBaby = true
                    //raccoon.setPos(pos.add(0.0, DuskEntities.RACCOON.height.toDouble(), 0.0))
                    //world.addFreshEntity(raccoon)

                    val name = TextDisplay(EntityType.TEXT_DISPLAY, world)
                    name.setPos(pos.add(0.0, DuskEntities.RACCOON.height * 2.0, 0.0))
                    name.text = Component.literal(state.name.lowercase())
                    name.billboardConstraints = BillboardConstraints.CENTER
                    name.addTag(SUMMONED_STRING)
                    world.addFreshEntity(name)

                }
                val name = TextDisplay(EntityType.TEXT_DISPLAY, world)
                name.setPos(sourcePos.add(variantOffset, DuskEntities.RACCOON.height * 3.0, 0.0))
                name.text = Component.literal(variant.unwrapKey().get().location().path.toString())
                name.billboardConstraints = BillboardConstraints.CENTER
                name.addTag(SUMMONED_STRING)
                world.addFreshEntity(name)
            }
        return 1
    }

//    fun CommandDispatcher<CommandSourceStack>.jellyfishSpecific() {
//        val jellyfishSpecific = literal("jellyfish").build()
//        this.root.addChild(jellyfishSpecific)
//        val jellyfishTyped = argument("jellyfishTyped", StringArgumentType.string()).executes { cx ->
//            val jellyfishTyped = StringArgumentType.getString(cx, "jellyfishTyped")
//            jellyfishTyped(cx, jellyfishTyped)
//
//            0
//        }.build()
//        jellyfishSpecific.addChild(jellyfishTyped)
//    }
//
//    fun jellyfishTyped(cx: CommandContext<CommandSourceStack>, string: String): Int {
//        val type = jellyfishFromString(string.lowercase()) ?: return 0
//
//        val world = cx.source.level
//        val sourcePos = cx.source.position ?: return 0
//
//        val jellyfish = /*lobotomize(*/AbstractJellyfishEntity(DuskEntities.JELLYFISH, world)//)
//        jellyfish.addTag(SUMMONED_STRING)
//        jellyfish.setPos(sourcePos)
//        jellyfish.jellyfishTypeOrBossPhase = type.ordinal.toByte()
//        world.addFreshEntity(jellyfish)
//
//        //val name = TextDisplay(EntityType.TEXT_DISPLAY, world)
//        //name.setPos(sourcePos.add(0.0, jellyfish.bbHeight + 3.0, 0.0))
//        //name.text = Component.literal(string)
//        //name.billboardConstraints = BillboardConstraints.CENTER
//        //name.addTag(SUMMONED_STRING)
//        //world.addFreshEntity(name)
//
//        return 1
//    }
//
//    private fun jellyfishFromString(string: String): AbstractJellyfishEntity.JellyfishType? {
//        AbstractJellyfishEntity.JellyfishType.entries.forEach { if (it.toString() == string) return it }
//        return null
//    }

    private fun <T : Entity> lobotomize(entity: T): T {
        entity.isInvulnerable = true
        entity.isSilent = true
        entity.yRot = 0f
        entity.addTag(SUMMONED_STRING)
        if (entity is Mob) {
            entity.isNoAi = true
        }
        return entity
    }
}