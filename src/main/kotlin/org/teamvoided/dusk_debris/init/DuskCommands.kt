package org.teamvoided.dusk_debris.init

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.context.CommandContext
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands.argument
import net.minecraft.commands.Commands.literal
import net.minecraft.commands.arguments.ResourceArgument
import net.minecraft.core.Holder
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
import org.teamvoided.dusk_debris.commands.MobVariantCommands
import org.teamvoided.dusk_debris.commands.MobVariantCommands.jellyfishSpecific
import org.teamvoided.dusk_debris.entity.jellyfish.JellyfishEntity
import org.teamvoided.dusk_debris.entity.raccoon.RaccoonEntity
import org.teamvoided.dusk_debris.entity.raccoon.RaccoonStates
import org.teamvoided.dusk_debris.entity.raccoon.RaccoonStates.Companion.setState
import org.teamvoided.dusk_debris.spell.Spell
import org.teamvoided.dusk_debris.util.spellController
import org.teamvoided.dusk_debris.util.toBlockPos
import org.teamvoided.dusk_debris.util.variant
import kotlin.reflect.KFunction1

object DuskCommands {
    fun init() = CommandRegistrationCallback.EVENT.register { dispatcher, ctx, _ ->
        dispatcher.addSimpleCommand("killSummoned", MobVariantCommands::killSummoned)
        dispatcher.addSimpleCommand("sniffers", MobVariantCommands::sniffer)
        dispatcher.addSimpleCommand("raccoons", MobVariantCommands::raccoon)

        dispatcher.jellyfishSpecific()

        dispatcher.worldEvent()

        dispatcher.spell(ctx)

        //val spline = literal("spline").executes { splineCommand(it) }.build()
        //dispatcher.root.addChild(spline)
    }

    private fun CommandDispatcher<CommandSourceStack>.addSimpleCommand(
        string: String,
        command: KFunction1<CommandContext<CommandSourceStack>, Int>
    ) {
        this.root.addChild(literal(string).executes(command).build())
    }

    private fun CommandDispatcher<CommandSourceStack>.worldEvent() {
        val worldEvent = literal("worldEvent").build()
        this.root.addChild(worldEvent)
        val eventID = argument("eventID", IntegerArgumentType.integer()).executes { cx ->
            val world = cx.source.level
            val pos = cx.source.position
            val eventID = IntegerArgumentType.getInteger(cx, "eventID")
            world.levelEvent(eventID, pos.toBlockPos(), 0)

            0
        }.build()
        worldEvent.addChild(eventID)
    }

    private fun CommandDispatcher<CommandSourceStack>.spell(ctx: CommandBuildContext) {
        val spell = literal("spell").build()
        this.root.addChild(spell)
        val spellType = argument("spell_id", ResourceArgument.resource(ctx, DuskRegistryKeys.SPELL))
            .executes { spell(it, ResourceArgument.getResource(it, "spell_id", DuskRegistryKeys.SPELL)) }
            .build()
        spell.addChild(spellType)
    }

    fun spell(cx: CommandContext<CommandSourceStack>, registryEntry: Holder.Reference<Spell<*, *>>): Int {
        val player = cx.source.player ?: return 0
        player.spellController.setSpell(player, registryEntry)
        player.displayClientMessage(Component.literal("applied spell " + registryEntry.unwrapKey().toString()), false)
        return 1
    }
}