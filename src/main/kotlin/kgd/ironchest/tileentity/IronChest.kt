package kgd.ironchest.tileentity

import kgd.ironchest.registry.Models
import org.bukkit.block.Block
import xyz.xenondevs.cbf.Compound
import xyz.xenondevs.nova.world.block.NovaBlockState

class IronChest(block: Block, blockState: NovaBlockState, data: Compound) : CustomChest(
    block, blockState, data,
    lidModel = Models.IRON_CHEST_LID,
    inventoryCount = 1,
    slotsPerInventory = 56,
    openSound = "minecraft:block.copper_chest.open",
    closeSound = "minecraft:block.copper_chest.close"
)
