package kgd.ironchest.registry

import kgd.ironchest.IronChest
import kgd.ironchest.tileentity.CustomChest
import kgd.ironchest.tileentity.DiamondChest
import kgd.ironchest.tileentity.EmeraldChest
import kgd.ironchest.tileentity.GoldChest
import kgd.ironchest.tileentity.IronChest as IronChestTile
import kgd.ironchest.tileentity.NetheriteChest
import net.kyori.adventure.key.Key
import org.bukkit.Color
import org.bukkit.block.Block
import org.bukkit.block.BlockType
import org.bukkit.inventory.ItemType
import xyz.xenondevs.nova.initialize.Init
import xyz.xenondevs.nova.initialize.InitStage
import xyz.xenondevs.nova.registry.RegistryEntry
import xyz.xenondevs.nova.registry.entries.BlockTypeEntries
import xyz.xenondevs.nova.registry.entries.ItemTypeEntries
import xyz.xenondevs.nova.registry.tags.BlockTypeTags
import xyz.xenondevs.nova.world.block.FluidFlowMode
import xyz.xenondevs.nova.world.block.NoteBlockInstrument
import xyz.xenondevs.nova.world.block.NovaBlockState
import xyz.xenondevs.nova.world.block.TileEntityConstructor
import xyz.xenondevs.nova.world.block.behavior.BlockBehavior
import xyz.xenondevs.nova.world.block.behavior.TileEntityDrops
import xyz.xenondevs.nova.world.block.behavior.TileEntityInteractive
import xyz.xenondevs.nova.world.block.novaTileEntity
import xyz.xenondevs.nova.world.block.sound.SoundGroup
import xyz.xenondevs.nova.world.block.state.property.DefaultBlockStateProperties
import xyz.xenondevs.nova.world.item.tool.VanillaToolCategories
import xyz.xenondevs.nova.world.item.tool.VanillaToolTiers

private object ChestNeighborBehavior : BlockBehavior {
    override fun handleNeighborChanged(block: Block, state: NovaBlockState) {
        (block.novaTileEntity as? CustomChest)?.updateNeighborNetworkConnections()
    }
}

@Init(stage = InitStage.PRE_PACK)
object Blocks {

    val IRON_CHEST = entityCustomChest(
        "iron_chest", ::IronChestTile,
        hardness = 5.0,
        explosionResistance = 6.0f,
        mapColor = Color.fromRGB(167, 167, 167),
        instrument = NoteBlockInstrument.IRON_XYLOPHONE,
        toolTier = VanillaToolTiers.STONE,
        hitParticles = ItemTypeEntries.IRON_BLOCK,
        breakParticles = BlockTypeEntries.IRON_BLOCK,
        sounds = SoundGroup.IRON
    )

    val GOLD_CHEST = entityCustomChest(
        "gold_chest", ::GoldChest,
        hardness = 3.0,
        explosionResistance = 6.0f,
        mapColor = Color.fromRGB(250, 238, 77),
        instrument = NoteBlockInstrument.BELL,
        toolTier = VanillaToolTiers.IRON,
        hitParticles = ItemTypeEntries.GOLD_BLOCK,
        breakParticles = BlockTypeEntries.GOLD_BLOCK,
        sounds = SoundGroup.METAL
    )

    val EMERALD_CHEST = entityCustomChest(
        "emerald_chest", ::EmeraldChest,
        hardness = 5.0,
        explosionResistance = 6.0f,
        mapColor = Color.fromRGB(0, 217, 58),
        instrument = NoteBlockInstrument.BIT,
        toolTier = VanillaToolTiers.IRON,
        hitParticles = ItemTypeEntries.EMERALD_BLOCK,
        breakParticles = BlockTypeEntries.EMERALD_BLOCK,
        sounds = SoundGroup.METAL
    )

    val DIAMOND_CHEST = entityCustomChest(
        "diamond_chest", ::DiamondChest,
        hardness = 5.0,
        explosionResistance = 6.0f,
        mapColor = Color.fromRGB(92, 219, 213),
        instrument = NoteBlockInstrument.HARP,
        toolTier = VanillaToolTiers.IRON,
        hitParticles = ItemTypeEntries.DIAMOND_BLOCK,
        breakParticles = BlockTypeEntries.DIAMOND_BLOCK,
        sounds = SoundGroup.METAL
    )

    val NETHERITE_CHEST = entityCustomChest(
        "netherite_chest", ::NetheriteChest,
        hardness = 50.0,
        explosionResistance = 1200.0f,
        mapColor = Color.fromRGB(25, 25, 25),
        instrument = NoteBlockInstrument.HARP,
        toolTier = VanillaToolTiers.DIAMOND,
        hitParticles = ItemTypeEntries.NETHERITE_BLOCK,
        breakParticles = BlockTypeEntries.NETHERITE_BLOCK,
        sounds = SoundGroup.NETHERITE_BLOCK
    )

    private fun entityCustomChest(
        name: String,
        ctor: TileEntityConstructor,
        hardness: Double,
        explosionResistance: Float,
        mapColor: Color,
        instrument: NoteBlockInstrument,
        toolTier: Key,
        hitParticles: RegistryEntry.Paper<ItemType>,
        breakParticles: RegistryEntry.Paper<BlockType>,
        sounds: SoundGroup
    ): RegistryEntry.Paper<BlockType> = IronChest.tileEntity(name, ctor) {
        stateProperties(
            DefaultBlockStateProperties.FACING_HORIZONTAL,
            DefaultBlockStateProperties.WATERLOGGED
        )
        tags(
            BlockTypeTags.CATS_CAN_SIT_ON,
            BlockTypeTags.GUARDED_BY_PIGLINS
        )
        fluidFlowMode(FluidFlowMode.WATERLOG_OUT)
        explosionResistance(explosionResistance)
        mapColor(mapColor)
        noteBlockInstrument(instrument)
        breakable(
            hardness = hardness,
            toolCategories = setOf(VanillaToolCategories.PICKAXE),
            toolTier = toolTier,
            requiresToolForDrops = true,
            hitParticles = hitParticles,
            breakParticles = breakParticles
        )
        sounds(sounds)
        behaviors(
            TileEntityDrops,
            TileEntityInteractive,
            ChestNeighborBehavior
        )
        entityBacked {
            getModel("block/${name}_bottom").rotated()
        }
    }

}
