package kgd.ironchest.tileentity

import kgd.ironchest.registry.Models
import org.bukkit.block.Block
import xyz.xenondevs.cbf.Compound
import xyz.xenondevs.nova.world.block.NovaBlockState

class NetheriteChest(block: Block, blockState: NovaBlockState, data: Compound) : CustomChest(
    block, blockState, data,
    lidModel = Models.NETHERITE_CHEST_LID,
    inventoryCount = 5,
    slotsPerInventory = 48,
    openSound = "minecraft:block.copper_chest_weathered.open",
    closeSound = "minecraft:block.copper_chest_weathered.close"
)
