package kgd.ironchest.compat

import kgd.ironchest.tileentity.CustomChest
import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.Container
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.ChestBlock
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import xyz.xenondevs.nova.world.block.novaTileEntity

/**
 * Static bridge called from Origami mixins in `net.minecraft.*`.
 */
object ChestHooks {

    private val CHEST_PATHS = setOf(
        "iron_chest",
        "gold_chest",
        "emerald_chest",
        "diamond_chest",
        "netherite_chest"
    )

    @JvmStatic
    fun isIronChestBlock(state: BlockState?): Boolean {
        if (state == null) return false
        val id = BuiltInRegistries.BLOCK.getKey(state.block)
        return id.namespace == "ironchest" && id.path in CHEST_PATHS
    }

    @JvmStatic
    fun getCustomChest(blockEntity: BlockEntity?): CustomChest? {
        if (blockEntity == null) return null
        val level = blockEntity.level ?: return null
        val pos = blockEntity.blockPos
        return level.world.getBlockAt(pos.x, pos.y, pos.z).novaTileEntity as? CustomChest
    }

    @JvmStatic
    fun isIronChestBlockEntity(blockEntity: BlockEntity?): Boolean =
        getCustomChest(blockEntity) != null

    @JvmStatic
    fun isIronChestOpen(blockEntity: BlockEntity?): Boolean =
        getCustomChest(blockEntity)?.isOpen == true

    /**
     * Used by Copper Golems (respects top-block / sitting cat blocking, matching vanilla ChestBlock.getContainer(..., false)).
     */
    @JvmStatic
    fun getCopperGolemContainer(blockEntity: BlockEntity?, level: Level, pos: BlockPos): Container? {
        val chest = getCustomChest(blockEntity) ?: return null
        if (ChestBlock.isChestBlockedAt(level, pos))
            return null
        return chest.nmsContainer
    }

    /**
     * Used by vanilla Hoppers, Hopper Minecarts, and Droppers via HopperBlockEntity.getBlockContainer
     * (ignores top-block blocking, matching vanilla ChestBlock.getContainer(..., true)).
     */
    @JvmStatic
    fun getContainerForHopper(level: Level, pos: BlockPos, state: BlockState): Container? {
        if (!isIronChestBlock(state))
            return null
        val chest = level.world.getBlockAt(pos.x, pos.y, pos.z).novaTileEntity as? CustomChest ?: return null
        return chest.nmsContainer
    }

    @JvmStatic
    fun getComparatorSignal(state: BlockState, level: Level, pos: BlockPos): Int {
        if (!isIronChestBlock(state))
            return -1
        val chest = level.world.getBlockAt(pos.x, pos.y, pos.z).novaTileEntity as? CustomChest ?: return 0
        return AbstractContainerMenu.getRedstoneSignalFromContainer(chest.nmsContainer)
    }

}
