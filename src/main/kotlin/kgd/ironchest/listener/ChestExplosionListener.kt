package kgd.ironchest.listener

import kgd.ironchest.tileentity.CustomChest
import org.bukkit.ExplosionResult
import org.bukkit.block.Block
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockExplodeEvent
import org.bukkit.event.entity.EntityExplodeEvent
import xyz.xenondevs.nova.context.Context
import xyz.xenondevs.nova.context.intention.BlockBreak
import xyz.xenondevs.nova.initialize.Init
import xyz.xenondevs.nova.initialize.InitStage
import xyz.xenondevs.nova.util.BlockUtils
import xyz.xenondevs.nova.util.registerEvents
import xyz.xenondevs.nova.world.block.novaTileEntity
import kotlin.random.Random

/**
 * Workaround for a Nova 0.26.0-alpha.2 core bug where [xyz.xenondevs.nova.world.block.NovaTileEntityProxy.preRemoveSideEffects]
 * builds a [BlockBreak] context after the block state has already been replaced with AIR during vanilla explosions,
 * causing `IllegalStateException: Unexpected BlockState for AIR` in `BlockBreak`'s `TILE_ENTITY_VANILLA` autofiller
 * and aborting the explosion loop + leaving orphaned display entities behind.
 */
object ChestExplosionListener : Listener {

    @Init(stage = InitStage.POST_WORLD)
    private fun init() {
        registerEvents()
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private fun handleEntityExplode(event: EntityExplodeEvent) {
        handleExplosion(event.blockList(), event.yield, event.explosionResult)
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private fun handleBlockExplode(event: BlockExplodeEvent) {
        handleExplosion(event.blockList(), event.yield, event.explosionResult)
    }

    private fun handleExplosion(blocks: MutableList<Block>, yield: Float, result: ExplosionResult) {
        if (result != ExplosionResult.DESTROY && result != ExplosionResult.DESTROY_WITH_DECAY)
            return

        val iterator = blocks.iterator()
        while (iterator.hasNext()) {
            val block = iterator.next()
            if (block.novaTileEntity !is CustomChest)
                continue

            iterator.remove()
            val shouldDropBlock = yield > 0f && (yield >= 1f || Random.nextFloat() <= yield)
            val ctx = Context.intention(BlockBreak)
                .param(BlockBreak.BLOCK, block)
                .param(BlockBreak.BLOCK_DROPS, shouldDropBlock)
                .param(BlockBreak.BLOCK_STORAGE_DROPS, true)
                .param(BlockBreak.BLOCK_BREAK_EFFECTS, false)
                .build()
            BlockUtils.breakBlockNaturally(ctx)
        }
    }

}
