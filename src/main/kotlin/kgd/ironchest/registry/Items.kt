package kgd.ironchest.registry

import kgd.ironchest.IronChest
import org.bukkit.block.BlockType
import org.bukkit.inventory.ItemType
import xyz.xenondevs.nova.initialize.Init
import xyz.xenondevs.nova.initialize.InitStage
import xyz.xenondevs.nova.registry.RegistryEntry
import xyz.xenondevs.nova.world.item.behavior.FireResistant
import xyz.xenondevs.nova.world.item.behavior.ItemBehaviorHolder

@Init(stage = InitStage.PRE_PACK)
object Items {

    // Chest Block Items (full closed chest model for inventory, hand & WAILA)
    val IRON_CHEST = chestItem(Blocks.IRON_CHEST, "iron_chest")
    val GOLD_CHEST = chestItem(Blocks.GOLD_CHEST, "gold_chest")
    val EMERALD_CHEST = chestItem(Blocks.EMERALD_CHEST, "emerald_chest")
    val DIAMOND_CHEST = chestItem(Blocks.DIAMOND_CHEST, "diamond_chest")
    val NETHERITE_CHEST = chestItem(Blocks.NETHERITE_CHEST, "netherite_chest", FireResistant)

    // Smithing Upgrade Templates
    val COPPER_IRON_UPGRADE_TEMPLATE = templateItem("copper_iron_upgrade_template")
    val IRON_GOLD_UPGRADE_TEMPLATE = templateItem("iron_gold_upgrade_template")
    val GOLD_EMERALD_UPGRADE_TEMPLATE = templateItem("gold_emerald_upgrade_template")
    val EMERALD_DIAMOND_UPGRADE_TEMPLATE = templateItem("emerald_diamond_upgrade_template")
    val DIAMOND_NETHERITE_UPGRADE_TEMPLATE = templateItem("diamond_netherite_upgrade_template")

    private fun chestItem(
        block: RegistryEntry.Paper<BlockType>,
        name: String,
        vararg extraBehaviors: ItemBehaviorHolder
    ): RegistryEntry.Paper<ItemType> =
        IronChest.item(block) {
            if (extraBehaviors.isNotEmpty())
                behaviors(*extraBehaviors)
            modelDefinition {
                model = buildModel { getModel("block/$name") }
            }
        }

    private fun templateItem(name: String): RegistryEntry.Paper<ItemType> = IronChest.item(name) {
        maxStackSize(64)
    }

}
