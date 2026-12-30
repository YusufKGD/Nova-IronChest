package kgd.ironchest.registry

import kgd.ironchest.IronChest
import org.bukkit.inventory.ItemType
import org.joml.Vector3d
import xyz.xenondevs.nova.initialize.Init
import xyz.xenondevs.nova.initialize.InitStage
import xyz.xenondevs.nova.registry.RegistryEntry

@Init(stage = InitStage.PRE_PACK)
object Models {

    val IRON_CHEST_LID = lidModel("iron_chest")
    val GOLD_CHEST_LID = lidModel("gold_chest")
    val EMERALD_CHEST_LID = lidModel("emerald_chest")
    val DIAMOND_CHEST_LID = lidModel("diamond_chest")
    val NETHERITE_CHEST_LID = lidModel("netherite_chest")

    private fun lidModel(name: String): RegistryEntry.Paper<ItemType> = IronChest.item("model/${name}_lid") {
        hidden(true)
        modelDefinition {
            model = buildModel {
                // Shift hinge (8, 9, 15) to model origin (8, 8, 8) so PacketItemDisplay pivots around the exact vanilla hinge
                getModel("block/${name}_lid")
                    .translate(Vector3d(0.0, -1.0, -7.0))
            }
        }
    }

}
