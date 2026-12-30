package io.github.playverse.adapter

import net.minecraft.server.level.ServerPlayer
import net.minecraft.network.chat.PlayerChatMessage
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.level.Level
import net.minecraft.world.entity.player.Player
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.entity.BlockEntity
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.ServerChatEvent
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent
import net.neoforged.neoforge.event.level.BlockEvent
import net.neoforged.bus.api.EventPriority

object ServerMessageEvents {
    val ALLOW_CHAT_MESSAGE = Hook<(PlayerChatMessage, ServerPlayer, Any?) -> Boolean> { callback ->
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ServerChatEvent::class.java) {
            val message = PlayerChatMessage.unsigned(it.player.uuid, it.rawText).withUnsignedContent(it.message)
            if (!callback(message, it.player, null)) it.isCanceled = true
        }
    }
}

object ServerLivingEntityEvents {
    val AFTER_DEATH = Hook<(LivingEntity, DamageSource) -> Unit> { callback ->
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, LivingDeathEvent::class.java) {
            if (!it.entity.level().isClientSide) callback(it.entity, it.source)
        }
    }
}

object PlayerBlockBreakEvents {
    val AFTER = Hook<(Level, Player, BlockPos, BlockState, BlockEntity?) -> Unit> { callback ->
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, BlockEvent.BreakEvent::class.java) {
            val level = it.level as? net.minecraft.server.level.ServerLevel ?: return@addListener
            val block = level.getBlockEntity(it.pos)
            level.server.executeIfPossible {
                if (level.getBlockState(it.pos) != it.state) callback(level, it.player, it.pos, it.state, block)
            }
        }
    }
}
