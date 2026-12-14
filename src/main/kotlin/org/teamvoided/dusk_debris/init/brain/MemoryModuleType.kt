//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//
package org.teamvoided.dusk_debris.init.brain

import com.google.common.annotations.VisibleForTesting
import com.mojang.serialization.Codec
import net.minecraft.core.BlockPos
import net.minecraft.core.GlobalPos
import net.minecraft.core.Registry
import net.minecraft.core.UUIDUtil
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Unit
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.AgeableMob
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.behavior.PositionTracker
import net.minecraft.world.entity.ai.memory.ExpirableValue
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities
import net.minecraft.world.entity.ai.memory.WalkTarget
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.monster.hoglin.Hoglin
import net.minecraft.world.entity.monster.piglin.AbstractPiglin
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.pathfinder.Path
import net.minecraft.world.phys.Vec3
import java.util.*
import java.util.function.Function

class MemoryModuleType<U> @VisibleForTesting constructor(optional: Optional<Codec<U>>) {
    val codec: Optional<Codec<ExpirableValue<U>>>

    override fun toString(): String {
        return BuiltInRegistries.MEMORY_MODULE_TYPE.getKey(this).toString()
    }

    init {
        this.codec =
            optional.map(Function { codec: Codec<U> -> ExpirableValue.codec(codec) })
    }

    companion object {
        val DUMMY: MemoryModuleType<Void> = register<Void>("dummy")
        val HOME: MemoryModuleType<GlobalPos>
        val JOB_SITE: MemoryModuleType<GlobalPos>
        val POTENTIAL_JOB_SITE: MemoryModuleType<GlobalPos>
        val MEETING_POINT: MemoryModuleType<GlobalPos>
        val SECONDARY_JOB_SITE: MemoryModuleType<MutableList<GlobalPos>>
        val NEAREST_LIVING_ENTITIES: MemoryModuleType<MutableList<LivingEntity>>
        val NEAREST_VISIBLE_LIVING_ENTITIES: MemoryModuleType<NearestVisibleLivingEntities>
        val VISIBLE_VILLAGER_BABIES: MemoryModuleType<MutableList<LivingEntity>>
        val NEAREST_PLAYERS: MemoryModuleType<MutableList<Player>>
        val NEAREST_VISIBLE_PLAYER: MemoryModuleType<Player>
        val NEAREST_VISIBLE_ATTACKABLE_PLAYER: MemoryModuleType<Player>
        val WALK_TARGET: MemoryModuleType<WalkTarget>
        val LOOK_TARGET: MemoryModuleType<PositionTracker>
        val ATTACK_TARGET: MemoryModuleType<LivingEntity>
        val ATTACK_COOLING_DOWN: MemoryModuleType<Boolean>
        val INTERACTION_TARGET: MemoryModuleType<LivingEntity>
        val BREED_TARGET: MemoryModuleType<AgeableMob>
        val RIDE_TARGET: MemoryModuleType<Entity>
        val PATH: MemoryModuleType<Path>
        val INTERACTABLE_DOORS: MemoryModuleType<MutableList<GlobalPos>>
        val DOORS_TO_CLOSE: MemoryModuleType<MutableSet<GlobalPos>>
        val NEAREST_BED: MemoryModuleType<BlockPos>
        val HURT_BY: MemoryModuleType<DamageSource>
        val HURT_BY_ENTITY: MemoryModuleType<LivingEntity>
        val AVOID_TARGET: MemoryModuleType<LivingEntity>
        val NEAREST_HOSTILE: MemoryModuleType<LivingEntity>
        val NEAREST_ATTACKABLE: MemoryModuleType<LivingEntity>
        val HIDING_PLACE: MemoryModuleType<GlobalPos>
        val HEARD_BELL_TIME: MemoryModuleType<Long>
        val CANT_REACH_WALK_TARGET_SINCE: MemoryModuleType<Long>
        val GOLEM_DETECTED_RECENTLY: MemoryModuleType<Boolean>
        val DANGER_DETECTED_RECENTLY: MemoryModuleType<Boolean>
        val LAST_SLEPT: MemoryModuleType<Long>
        val LAST_WOKEN: MemoryModuleType<Long>
        val LAST_WORKED_AT_POI: MemoryModuleType<Long>
        val NEAREST_VISIBLE_ADULT: MemoryModuleType<AgeableMob>
        val NEAREST_VISIBLE_WANTED_ITEM: MemoryModuleType<ItemEntity>
        val NEAREST_VISIBLE_NEMESIS: MemoryModuleType<Mob>
        val PLAY_DEAD_TICKS: MemoryModuleType<Int>
        val TEMPTING_PLAYER: MemoryModuleType<Player>
        val TEMPTATION_COOLDOWN_TICKS: MemoryModuleType<Int>
        val GAZE_COOLDOWN_TICKS: MemoryModuleType<Int>
        val IS_TEMPTED: MemoryModuleType<Boolean>
        val LONG_JUMP_COOLDOWN_TICKS: MemoryModuleType<Int>
        val LONG_JUMP_MID_JUMP: MemoryModuleType<Boolean>
        val HAS_HUNTING_COOLDOWN: MemoryModuleType<Boolean>
        val RAM_COOLDOWN_TICKS: MemoryModuleType<Int>
        val RAM_TARGET: MemoryModuleType<Vec3>
        val IS_IN_WATER: MemoryModuleType<Unit>
        val IS_PREGNANT: MemoryModuleType<Unit>
        val IS_PANICKING: MemoryModuleType<Boolean>
        val UNREACHABLE_TONGUE_TARGETS: MemoryModuleType<MutableList<UUID>>
        val ANGRY_AT: MemoryModuleType<UUID>
        val UNIVERSAL_ANGER: MemoryModuleType<Boolean>
        val ADMIRING_ITEM: MemoryModuleType<Boolean>
        val TIME_TRYING_TO_REACH_ADMIRE_ITEM: MemoryModuleType<Int>
        val DISABLE_WALK_TO_ADMIRE_ITEM: MemoryModuleType<Boolean>
        val ADMIRING_DISABLED: MemoryModuleType<Boolean>
        val HUNTED_RECENTLY: MemoryModuleType<Boolean>
        val CELEBRATE_LOCATION: MemoryModuleType<BlockPos>
        val DANCING: MemoryModuleType<Boolean>
        val NEAREST_VISIBLE_HUNTABLE_HOGLIN: MemoryModuleType<Hoglin>
        val NEAREST_VISIBLE_BABY_HOGLIN: MemoryModuleType<Hoglin>
        val NEAREST_TARGETABLE_PLAYER_NOT_WEARING_GOLD: MemoryModuleType<Player>
        val NEARBY_ADULT_PIGLINS: MemoryModuleType<MutableList<AbstractPiglin>>
        val NEAREST_VISIBLE_ADULT_PIGLINS: MemoryModuleType<MutableList<AbstractPiglin>>
        val NEAREST_VISIBLE_ADULT_HOGLINS: MemoryModuleType<MutableList<Hoglin>>
        val NEAREST_VISIBLE_ADULT_PIGLIN: MemoryModuleType<AbstractPiglin>
        val NEAREST_VISIBLE_ZOMBIFIED: MemoryModuleType<LivingEntity>
        val VISIBLE_ADULT_PIGLIN_COUNT: MemoryModuleType<Int>
        val VISIBLE_ADULT_HOGLIN_COUNT: MemoryModuleType<Int>
        val NEAREST_PLAYER_HOLDING_WANTED_ITEM: MemoryModuleType<Player>
        val ATE_RECENTLY: MemoryModuleType<Boolean>
        val NEAREST_REPELLENT: MemoryModuleType<BlockPos>
        val PACIFIED: MemoryModuleType<Boolean>
        val ROAR_TARGET: MemoryModuleType<LivingEntity>
        val DISTURBANCE_LOCATION: MemoryModuleType<BlockPos>
        val RECENT_PROJECTILE: MemoryModuleType<Unit>
        val IS_SNIFFING: MemoryModuleType<Unit>
        val IS_EMERGING: MemoryModuleType<Unit>
        val ROAR_SOUND_DELAY: MemoryModuleType<Unit>
        val DIG_COOLDOWN: MemoryModuleType<Unit>
        val ROAR_SOUND_COOLDOWN: MemoryModuleType<Unit>
        val SNIFF_COOLDOWN: MemoryModuleType<Unit>
        val TOUCH_COOLDOWN: MemoryModuleType<Unit>
        val VIBRATION_COOLDOWN: MemoryModuleType<Unit>
        val SONIC_BOOM_COOLDOWN: MemoryModuleType<Unit>
        val SONIC_BOOM_SOUND_COOLDOWN: MemoryModuleType<Unit>
        val SONIC_BOOM_SOUND_DELAY: MemoryModuleType<Unit>
        val LIKED_PLAYER: MemoryModuleType<UUID>
        val LIKED_NOTEBLOCK_POSITION: MemoryModuleType<GlobalPos>
        val LIKED_NOTEBLOCK_COOLDOWN_TICKS: MemoryModuleType<Int>
        val ITEM_PICKUP_COOLDOWN_TICKS: MemoryModuleType<Int>
        val SNIFFER_EXPLORED_POSITIONS: MemoryModuleType<MutableList<GlobalPos>>
        val SNIFFER_SNIFFING_TARGET: MemoryModuleType<BlockPos>
        val SNIFFER_DIGGING: MemoryModuleType<Boolean>
        val SNIFFER_HAPPY: MemoryModuleType<Boolean>
        val BREEZE_JUMP_COOLDOWN: MemoryModuleType<Unit>
        val BREEZE_SHOOT: MemoryModuleType<Unit>
        val BREEZE_SHOOT_CHARGING: MemoryModuleType<Unit>
        val BREEZE_SHOOT_RECOVERING: MemoryModuleType<Unit>
        val BREEZE_SHOOT_COOLDOWN: MemoryModuleType<Unit>
        val BREEZE_JUMP_INHALING: MemoryModuleType<Unit>
        val BREEZE_JUMP_TARGET: MemoryModuleType<BlockPos>
        val BREEZE_LEAVING_WATER: MemoryModuleType<Unit>
        private fun <U> register(string: String, codec: Codec<U>): MemoryModuleType<U> {
            return Registry.register(
                BuiltInRegistries.MEMORY_MODULE_TYPE,
                ResourceLocation.withDefaultNamespace(string),
                MemoryModuleType<Any>(Optional.of<Codec<U>>(codec))
            ) as MemoryModuleType<*>
        }

        private fun <U> register(string: String): MemoryModuleType<U> {
            return Registry.register(
                BuiltInRegistries.MEMORY_MODULE_TYPE,
                ResourceLocation.withDefaultNamespace(string),
                MemoryModuleType<Any>(Optional.empty<Any>())
            ) as MemoryModuleType<*>
        }

        init {
            HOME = register<GlobalPos>("home", GlobalPos.CODEC)
            JOB_SITE = register<GlobalPos>("job_site", GlobalPos.CODEC)
            POTENTIAL_JOB_SITE = register<GlobalPos>("potential_job_site", GlobalPos.CODEC)
            MEETING_POINT = register<GlobalPos>("meeting_point", GlobalPos.CODEC)
            SECONDARY_JOB_SITE = register<MutableList<GlobalPos>>("secondary_job_site")
            NEAREST_LIVING_ENTITIES = register<MutableList<LivingEntity>>("mobs")
            NEAREST_VISIBLE_LIVING_ENTITIES = register<NearestVisibleLivingEntities>("visible_mobs")
            VISIBLE_VILLAGER_BABIES = register<MutableList<LivingEntity>>("visible_villager_babies")
            NEAREST_PLAYERS = register<MutableList<Player>>("nearest_players")
            NEAREST_VISIBLE_PLAYER = register<Player>("nearest_visible_player")
            NEAREST_VISIBLE_ATTACKABLE_PLAYER = register<Player>("nearest_visible_targetable_player")
            WALK_TARGET = register<WalkTarget>("walk_target")
            LOOK_TARGET = register<PositionTracker>("look_target")
            ATTACK_TARGET = register<LivingEntity>("attack_target")
            ATTACK_COOLING_DOWN = register<Boolean>("attack_cooling_down")
            INTERACTION_TARGET = register<LivingEntity>("interaction_target")
            BREED_TARGET = register<AgeableMob>("breed_target")
            RIDE_TARGET = register<Entity>("ride_target")
            PATH = register<Path>("path")
            INTERACTABLE_DOORS = register<MutableList<GlobalPos>>("interactable_doors")
            DOORS_TO_CLOSE = register<MutableSet<GlobalPos>>("doors_to_close")
            NEAREST_BED = register<BlockPos>("nearest_bed")
            HURT_BY = register<DamageSource>("hurt_by")
            HURT_BY_ENTITY = register<LivingEntity>("hurt_by_entity")
            AVOID_TARGET = register<LivingEntity>("avoid_target")
            NEAREST_HOSTILE = register<LivingEntity>("nearest_hostile")
            NEAREST_ATTACKABLE = register<LivingEntity>("nearest_attackable")
            HIDING_PLACE = register<GlobalPos>("hiding_place")
            HEARD_BELL_TIME = register<Long>("heard_bell_time")
            CANT_REACH_WALK_TARGET_SINCE = register<Long>("cant_reach_walk_target_since")
            GOLEM_DETECTED_RECENTLY = register<Boolean>("golem_detected_recently", Codec.BOOL)
            DANGER_DETECTED_RECENTLY = register<Boolean>("danger_detected_recently", Codec.BOOL)
            LAST_SLEPT = register<Long>("last_slept", Codec.LONG)
            LAST_WOKEN = register<Long>("last_woken", Codec.LONG)
            LAST_WORKED_AT_POI = register<Long>("last_worked_at_poi", Codec.LONG)
            NEAREST_VISIBLE_ADULT = register<AgeableMob>("nearest_visible_adult")
            NEAREST_VISIBLE_WANTED_ITEM = register<ItemEntity>("nearest_visible_wanted_item")
            NEAREST_VISIBLE_NEMESIS = register<Mob>("nearest_visible_nemesis")
            PLAY_DEAD_TICKS = register<Int>("play_dead_ticks", Codec.INT)
            TEMPTING_PLAYER = register<Player>("tempting_player")
            TEMPTATION_COOLDOWN_TICKS = register<Int>("temptation_cooldown_ticks", Codec.INT)
            GAZE_COOLDOWN_TICKS = register<Int>("gaze_cooldown_ticks", Codec.INT)
            IS_TEMPTED = register<Boolean>("is_tempted", Codec.BOOL)
            LONG_JUMP_COOLDOWN_TICKS = register<Int>("long_jump_cooling_down", Codec.INT)
            LONG_JUMP_MID_JUMP = register<Boolean>("long_jump_mid_jump")
            HAS_HUNTING_COOLDOWN = register<Boolean>("has_hunting_cooldown", Codec.BOOL)
            RAM_COOLDOWN_TICKS = register<Int>("ram_cooldown_ticks", Codec.INT)
            RAM_TARGET = register<Vec3>("ram_target")
            IS_IN_WATER = register<Unit>("is_in_water", Unit.CODEC)
            IS_PREGNANT = register<Unit>("is_pregnant", Unit.CODEC)
            IS_PANICKING = register<Boolean>("is_panicking", Codec.BOOL)
            UNREACHABLE_TONGUE_TARGETS = register<MutableList<UUID>>("unreachable_tongue_targets")
            ANGRY_AT = register<UUID>("angry_at", UUIDUtil.CODEC)
            UNIVERSAL_ANGER = register<Boolean>("universal_anger", Codec.BOOL)
            ADMIRING_ITEM = register<Boolean>("admiring_item", Codec.BOOL)
            TIME_TRYING_TO_REACH_ADMIRE_ITEM = register<Int>("time_trying_to_reach_admire_item")
            DISABLE_WALK_TO_ADMIRE_ITEM = register<Boolean>("disable_walk_to_admire_item")
            ADMIRING_DISABLED = register<Boolean>("admiring_disabled", Codec.BOOL)
            HUNTED_RECENTLY = register<Boolean>("hunted_recently", Codec.BOOL)
            CELEBRATE_LOCATION = register<BlockPos>("celebrate_location")
            DANCING = register<Boolean>("dancing")
            NEAREST_VISIBLE_HUNTABLE_HOGLIN = register<Hoglin>("nearest_visible_huntable_hoglin")
            NEAREST_VISIBLE_BABY_HOGLIN = register<Hoglin>("nearest_visible_baby_hoglin")
            NEAREST_TARGETABLE_PLAYER_NOT_WEARING_GOLD = register<Player>("nearest_targetable_player_not_wearing_gold")
            NEARBY_ADULT_PIGLINS = register<MutableList<AbstractPiglin>>("nearby_adult_piglins")
            NEAREST_VISIBLE_ADULT_PIGLINS = register<MutableList<AbstractPiglin>>("nearest_visible_adult_piglins")
            NEAREST_VISIBLE_ADULT_HOGLINS = register<MutableList<Hoglin>>("nearest_visible_adult_hoglins")
            NEAREST_VISIBLE_ADULT_PIGLIN = register<AbstractPiglin>("nearest_visible_adult_piglin")
            NEAREST_VISIBLE_ZOMBIFIED = register<LivingEntity>("nearest_visible_zombified")
            VISIBLE_ADULT_PIGLIN_COUNT = register<Int>("visible_adult_piglin_count")
            VISIBLE_ADULT_HOGLIN_COUNT = register<Int>("visible_adult_hoglin_count")
            NEAREST_PLAYER_HOLDING_WANTED_ITEM = register<Player>("nearest_player_holding_wanted_item")
            ATE_RECENTLY = register<Boolean>("ate_recently")
            NEAREST_REPELLENT = register<BlockPos>("nearest_repellent")
            PACIFIED = register<Boolean>("pacified")
            ROAR_TARGET = register<LivingEntity>("roar_target")
            DISTURBANCE_LOCATION = register<BlockPos>("disturbance_location")
            RECENT_PROJECTILE = register<Unit>("recent_projectile", Unit.CODEC)
            IS_SNIFFING = register<Unit>("is_sniffing", Unit.CODEC)
            IS_EMERGING = register<Unit>("is_emerging", Unit.CODEC)
            ROAR_SOUND_DELAY = register<Unit>("roar_sound_delay", Unit.CODEC)
            DIG_COOLDOWN = register<Unit>("dig_cooldown", Unit.CODEC)
            ROAR_SOUND_COOLDOWN = register<Unit>("roar_sound_cooldown", Unit.CODEC)
            SNIFF_COOLDOWN = register<Unit>("sniff_cooldown", Unit.CODEC)
            TOUCH_COOLDOWN = register<Unit>("touch_cooldown", Unit.CODEC)
            VIBRATION_COOLDOWN = register<Unit>("vibration_cooldown", Unit.CODEC)
            SONIC_BOOM_COOLDOWN = register<Unit>("sonic_boom_cooldown", Unit.CODEC)
            SONIC_BOOM_SOUND_COOLDOWN = register<Unit>("sonic_boom_sound_cooldown", Unit.CODEC)
            SONIC_BOOM_SOUND_DELAY = register<Unit>("sonic_boom_sound_delay", Unit.CODEC)
            LIKED_PLAYER = register<UUID>("liked_player", UUIDUtil.CODEC)
            LIKED_NOTEBLOCK_POSITION = register<GlobalPos>("liked_noteblock", GlobalPos.CODEC)
            LIKED_NOTEBLOCK_COOLDOWN_TICKS = register<Int>("liked_noteblock_cooldown_ticks", Codec.INT)
            ITEM_PICKUP_COOLDOWN_TICKS = register<Int>("item_pickup_cooldown_ticks", Codec.INT)
            SNIFFER_EXPLORED_POSITIONS = register<MutableList<GlobalPos>>(
                "sniffer_explored_positions",
                Codec.list<GlobalPos>(GlobalPos.CODEC)
            )
            SNIFFER_SNIFFING_TARGET = register<BlockPos>("sniffer_sniffing_target")
            SNIFFER_DIGGING = register<Boolean>("sniffer_digging")
            SNIFFER_HAPPY = register<Boolean>("sniffer_happy")
            BREEZE_JUMP_COOLDOWN = register<Unit>("breeze_jump_cooldown", Unit.CODEC)
            BREEZE_SHOOT = register<Unit>("breeze_shoot", Unit.CODEC)
            BREEZE_SHOOT_CHARGING = register<Unit>("breeze_shoot_charging", Unit.CODEC)
            BREEZE_SHOOT_RECOVERING = register<Unit>("breeze_shoot_recover", Unit.CODEC)
            BREEZE_SHOOT_COOLDOWN = register<Unit>("breeze_shoot_cooldown", Unit.CODEC)
            BREEZE_JUMP_INHALING = register<Unit>("breeze_jump_inhaling", Unit.CODEC)
            BREEZE_JUMP_TARGET = register<BlockPos>("breeze_jump_target", BlockPos.CODEC)
            BREEZE_LEAVING_WATER = register<Unit>("breeze_leaving_water", Unit.CODEC)
        }
    }
}
