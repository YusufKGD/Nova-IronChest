package kgd.ironchest.tileentity

import io.papermc.paper.datacomponent.DataComponentTypes
import kgd.ironchest.registry.GuiTextures
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer
import net.minecraft.core.BlockPos
import net.minecraft.world.Container
import net.minecraft.world.entity.ContainerUser
import net.minecraft.world.entity.Entity as NmsEntity
import net.minecraft.world.entity.monster.piglin.PiglinAi
import net.minecraft.world.level.block.ChestBlock
import net.minecraft.world.level.gameevent.GameEvent
import org.bukkit.Bukkit
import org.bukkit.GameMode
import org.bukkit.Sound
import org.bukkit.SoundCategory
import org.bukkit.Statistic
import org.bukkit.block.Block
import org.bukkit.block.BlockFace
import org.bukkit.craftbukkit.CraftWorld
import org.bukkit.craftbukkit.entity.CraftEntity
import org.bukkit.craftbukkit.entity.CraftPlayer
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.ItemType
import org.joml.Quaternionf
import xyz.xenondevs.cbf.Compound
import xyz.xenondevs.commons.provider.provider
import xyz.xenondevs.invui.dsl.scrollInventoriesGui
import xyz.xenondevs.invui.inventory.CompositeInventory
import xyz.xenondevs.invui.inventory.VirtualInventory
import xyz.xenondevs.invui.inventory.event.UpdateReason
import xyz.xenondevs.nova.context.Context
import xyz.xenondevs.nova.context.intention.BlockBreak
import xyz.xenondevs.nova.context.intention.BlockInteract
import xyz.xenondevs.nova.context.intention.BlockPlace
import xyz.xenondevs.nova.packetentity.PacketItemDisplay
import xyz.xenondevs.nova.packetentity.packetItemDisplay
import xyz.xenondevs.nova.registry.RegistryEntry
import xyz.xenondevs.nova.ui.menu.by
import xyz.xenondevs.nova.ui.menu.item.SCROLL_ENABLING_VISUALIZER
import xyz.xenondevs.nova.ui.menu.item.installInventoryScrollSupport
import xyz.xenondevs.nova.ui.menu.item.scrollBar
import xyz.xenondevs.nova.ui.overlay.guitexture.getTitle
import xyz.xenondevs.nova.util.CubeFaceMap
import xyz.xenondevs.nova.util.CubeFaceSet
import xyz.xenondevs.nova.util.advance
import xyz.xenondevs.nova.util.runTask
import xyz.xenondevs.nova.util.yaw
import xyz.xenondevs.nova.world.InteractionResult
import xyz.xenondevs.nova.world.block.NovaBlockState
import xyz.xenondevs.nova.world.block.blockType
import xyz.xenondevs.nova.world.block.isNova
import xyz.xenondevs.nova.world.block.state.property.DefaultBlockStateProperties
import xyz.xenondevs.nova.world.block.tileentity.NetworkedTileEntity
import xyz.xenondevs.nova.world.block.tileentity.TileEntityMenu
import xyz.xenondevs.nova.world.block.tileentity.network.NetworkManager
import xyz.xenondevs.nova.world.block.tileentity.network.type.DefaultNetworkTypes
import xyz.xenondevs.nova.world.block.tileentity.network.type.NetworkConnectionType
import xyz.xenondevs.nova.world.block.tileentity.network.type.item.inventory.NetworkedInvUIInventory
import xyz.xenondevs.nova.world.block.tileentity.network.type.item.inventory.NetworkedVirtualInventory
import xyz.xenondevs.nova.world.chunkPos
import xyz.xenondevs.nova.world.item.itemProvider
import xyz.xenondevs.nova.world.item.itemType
import java.util.*
import kotlin.math.PI
import kotlin.random.Random

private const val LID_SPEED = 0.1f
private const val HALF_PI = (PI / 2.0).toFloat()
private val NETWORK_INVENTORY_UUID = UUID.nameUUIDFromBytes("ironchest:inventory".toByteArray())
private val CARDINAL_FACES = listOf(
    BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST, BlockFace.UP, BlockFace.DOWN
)

open class CustomChest(
    block: Block,
    blockState: NovaBlockState,
    data: Compound,
    lidModel: RegistryEntry.Paper<ItemType>,
    inventoryCount: Int = 1,
    slotsPerInventory: Int = 48,
    val openSound: String = "minecraft:block.copper_chest.open",
    val closeSound: String = "minecraft:block.copper_chest.close"
) : NetworkedTileEntity(block, blockState, data) {

    private var customNameJson: String? by storedValue<String>("customNameJson", true)

    private var customName: Component?
        get() = customNameJson?.let { GsonComponentSerializer.gson().deserialize(it) }
        set(value) {
            customNameJson = value?.let { GsonComponentSerializer.gson().serialize(it) }
        }

    protected val containers: List<VirtualInventory> = List(inventoryCount) { index ->
        storedInventory(
            "inventory_$index",
            slotsPerInventory,
            postUpdateHandler = { notifyComparators() }
        ).apply { setVisualizer(SCROLL_ENABLING_VISUALIZER) }
    }

    private val compositeInventory = CompositeInventory(containers)
        .apply { setVisualizer(SCROLL_ENABLING_VISUALIZER) }

    private val networkedInventory = NetworkedInvUIInventory(
        NETWORK_INVENTORY_UUID,
        compositeInventory,
        NetworkedVirtualInventory.UPDATE_REASON
    )
    private val itemHolder = storedItemHolder(
        networkedInventory to NetworkConnectionType.BUFFER,
        mergedInventory = networkedInventory
    )

    // Faces automatically set to NONE only because a vanilla Container is adjacent;
    // tracked separately so user-configured Logistics cable / Wrench settings are never overwritten.
    private var vanillaIsolatedFaces: CubeFaceSet by storedValue("vanillaIsolatedFaces", persistent = false) { CubeFaceSet.NONE }
    private var savedFaceConfigs: CubeFaceMap<NetworkConnectionType?> by storedValue("savedFaceConfigs", persistent = false) { CubeFaceMap.NULL }

    val nmsContainer: Container = CustomChestContainer(this)

    val totalSlots: Int
        get() = compositeInventory.size

    val isInventoryEmpty: Boolean
        get() = compositeInventory.isEmpty

    private val openPlayerViewers = HashSet<UUID>()
    private val openEntityViewers = ArrayList<ContainerUser>()
    private var openness = 0f

    val isOpen: Boolean
        get() = openPlayerViewers.isNotEmpty() || openEntityViewers.isNotEmpty()

    private val lidDisplay: PacketItemDisplay

    init {
        val facing = blockState[DefaultBlockStateProperties.FACING_HORIZONTAL] ?: BlockFace.NORTH
        val hinge = block.location
            .add(0.5, 9.0 / 16.0, 0.5)
            .advance(facing.oppositeFace, 7.0 / 16.0)
            .also { it.yaw = facing.yaw }

        lidDisplay = packetItemDisplay {
            location by hinge
            metadata {
                itemStack by lidModel.itemProvider
            }
        }
    }

    override fun requestsLocalNetwork(face: BlockFace): Boolean = false

    override fun handlePlace(ctx: Context<BlockPlace>) {
        @Suppress("UnstableApiUsage")
        val placedName = ctx[BlockPlace.BLOCK_ITEM_STACK]?.getData(DataComponentTypes.CUSTOM_NAME)
        if (placedName != null) {
            customName = placedName
        }

        // Isolate faces touching vanilla containers BEFORE super.handlePlace() queues AddEndPointTask
        applyInitialVanillaIsolation()

        super.handlePlace(ctx)

        if (ctx[BlockPlace.BLOCK_PLACE_EFFECTS]) {
            val level = (block.world as CraftWorld).handle
            val pos = BlockPos(block.x, block.y, block.z)
            val source = (ctx[BlockPlace.SOURCE_ENTITY] as? CraftEntity)?.handle
            level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(source, level.getBlockState(pos)))
        }
    }

    override fun getBlockDrops(ctx: Context<BlockBreak>): List<ItemStack> {
        val drops = super.getBlockDrops(ctx)
        val savedName = customName
        if (savedName != null) {
            @Suppress("UnstableApiUsage")
            drops.firstOrNull()?.setData(DataComponentTypes.CUSTOM_NAME, savedName)
        }
        return drops
    }

    override fun use(ctx: Context<BlockInteract>): InteractionResult {
        // Silence client-predicted water bucket pickup sound when right-clicking a waterlogged chest with an empty bucket
        val player = ctx[BlockInteract.SOURCE_PLAYER]
        if (player != null && blockState[DefaultBlockStateProperties.WATERLOGGED] == true) {
            val inv = player.inventory
            if (inv.itemInMainHand.itemType == ItemType.BUCKET || inv.itemInOffHand.itemType == ItemType.BUCKET) {
                player.stopSound(Sound.ITEM_BUCKET_FILL)
            }
        }

        val level = (block.world as CraftWorld).handle
        val pos = BlockPos(block.x, block.y, block.z)
        if (ChestBlock.isChestBlockedAt(level, pos)) {
            return InteractionResult.Success(swing = true)
        }
        return super.use(ctx)
    }

    override val menu = TileEntityMenu.cachedWindow(GuiTextures.CHEST_GUI) {
        val player = viewer

        val customTitle = customName
        if (customTitle != null) {
            title by GuiTextures.CHEST_GUI.getTitle(listOf(customTitle), provider(player.locale()))
        }

        upperGui by scrollInventoriesGui(
            "x x x x x x x x |",
            "x x x x x x x x |",
            "x x x x x x x x |",
            "x x x x x x x x |",
            "x x x x x x x x |",
            "x x x x x x x x |"
        ) {
            '|' by scrollBar(offset = 2)
            content by listOf(compositeInventory)
            installInventoryScrollSupport()
        }

        onOpen {
            if (player.gameMode != GameMode.SPECTATOR) {
                player.incrementStatistic(Statistic.CHEST_OPENED)
                PiglinAi.angerNearbyPiglins(
                    (block.world as CraftWorld).handle,
                    (player as CraftPlayer).handle,
                    true
                )
                addPlayerViewer(player)
            }
        }
        onClose {
            removePlayerViewer(player)
        }
    }

    override fun handleEnable() {
        super.handleEnable()
        lidDisplay.spawn()
        // Run on the next tick so LoadChunkTask (chunk load) or handlePlace() (new block) has already queued first
        runTask {
            if (isEnabled) {
                updateNeighborNetworkConnections()
            }
        }
    }

    override fun handleDisable() {
        super.handleDisable()
        openPlayerViewers.clear()
        openEntityViewers.clear()
        lidDisplay.despawn()
    }

    override fun handleTick() {
        if (openEntityViewers.isNotEmpty()) {
            val wasOpen = isOpen
            openEntityViewers.removeIf { !it.livingEntity.isAlive || it.livingEntity.isRemoved }
            if (wasOpen && !isOpen) {
                onLastViewerClosed(null)
            }
        }

        tickLidAnimation()
    }

    private fun applyInitialVanillaIsolation() {
        var config = itemHolder.connectionConfig
        var isolated = vanillaIsolatedFaces
        var saved = savedFaceConfigs
        var changed = false

        for (face in CARDINAL_FACES) {
            if (isAdjacentVanillaContainer(face)) {
                if (face !in isolated) {
                    val prev = config[face]
                    saved = saved.with(face, if (prev == NetworkConnectionType.NONE) NetworkConnectionType.BUFFER else prev)
                    isolated += face
                }
                if (config[face] != NetworkConnectionType.NONE) {
                    config = config.with(face, NetworkConnectionType.NONE)
                    changed = true
                }
            } else if (face in isolated) {
                val restored = saved[face] ?: NetworkConnectionType.BUFFER
                isolated -= face
                saved = saved.with(face, null)
                if (config[face] != restored) {
                    config = config.with(face, restored)
                    changed = true
                }
            }
        }

        vanillaIsolatedFaces = isolated
        savedFaceConfigs = saved
        if (changed) {
            itemHolder.connectionConfig = config
        }
    }

    /**
     * Re-evaluates Nova item network face isolation when an adjacent block changes or the chunk loads:
     * - Auto-registers pre-existing chests missing from Nova's NetworkState (e.g. upgraded worlds or pasted schematics).
     * - Isolates faces touching vanilla containers (Hoppers, Droppers, vanilla Chests, etc.) so Nova never forms
     *   a local item loop while vanilla automation continues via [CustomChestContainer].
     * - Preserves user-configured Logistics cable attachment & Wrench settings on all other faces.
     */
    fun updateNeighborNetworkConnections() {
        if (!isEnabled)
            return

        val adjacentVanilla = HashMap<BlockFace, Boolean>(6)
        for (face in CARDINAL_FACES) {
            adjacentVanilla[face] = isAdjacentVanillaContainer(face)
        }

        NetworkManager.queue(block.chunkPos) { state ->
            if (!isEnabled || !isValid)
                return@queue false

            if (this !in state) {
                runTask {
                    if (isEnabled && isValid) {
                        applyInitialVanillaIsolation()
                        NetworkManager.queueAddEndPoint(this, updateNodes = true)
                    }
                }
                return@queue false
            }

            val itemNetworkType = DefaultNetworkTypes.ITEM.get()
            var current = itemHolder.connectionConfig
            var isolated = vanillaIsolatedFaces
            var saved = savedFaceConfigs
            var anyChanged = false

            for (face in CARDINAL_FACES) {
                if (adjacentVanilla[face] == true) {
                    if (face !in isolated) {
                        val prev = current[face]
                        saved = saved.with(face, if (prev == NetworkConnectionType.NONE) NetworkConnectionType.BUFFER else prev)
                        isolated += face
                    }
                    if (current[face] != NetworkConnectionType.NONE) {
                        current = current.with(face, NetworkConnectionType.NONE)
                        itemHolder.connectionConfig = current
                        state.handleEndPointAllowedFacesChange(this, itemNetworkType, face)
                        anyChanged = true
                    }
                } else if (face in isolated) {
                    val restored = saved[face] ?: NetworkConnectionType.BUFFER
                    isolated -= face
                    saved = saved.with(face, null)
                    if (current[face] != restored) {
                        current = current.with(face, restored)
                        itemHolder.connectionConfig = current
                        state.handleEndPointAllowedFacesChange(this, itemNetworkType, face)
                        anyChanged = true
                    }
                }
            }

            vanillaIsolatedFaces = isolated
            savedFaceConfigs = saved
            anyChanged
        }
    }

    private fun isAdjacentVanillaContainer(face: BlockFace): Boolean {
        val level = (block.world as CraftWorld).handle
        val neighborPos = BlockPos(block.x + face.modX, block.y + face.modY, block.z + face.modZ)
        if (!level.isLoaded(neighborPos))
            return false
        val neighbor = block.getRelative(face)
        if (neighbor.blockType.isNova)
            return false
        return level.getBlockEntity(neighborPos) is Container
    }

    private fun addPlayerViewer(player: Player) {
        val wasOpen = isOpen
        if (openPlayerViewers.add(player.uniqueId) && !wasOpen) {
            onFirstViewerOpened((player as CraftPlayer).handle)
        }
    }

    private fun removePlayerViewer(player: Player) {
        if (openPlayerViewers.remove(player.uniqueId) && !isOpen) {
            onLastViewerClosed((player as CraftPlayer).handle)
        }
    }

    fun addEntityViewer(user: ContainerUser) {
        val wasOpen = isOpen
        if (user !in openEntityViewers) {
            openEntityViewers.add(user)
            if (!wasOpen) {
                onFirstViewerOpened(user.livingEntity)
            }
        }
    }

    fun removeEntityViewer(user: ContainerUser) {
        if (openEntityViewers.remove(user) && !isOpen) {
            onLastViewerClosed(user.livingEntity)
        }
    }

    fun getOpenContainerUsers(): List<ContainerUser> {
        val result = ArrayList<ContainerUser>(openEntityViewers.size + openPlayerViewers.size)
        result.addAll(openEntityViewers)
        for (uuid in openPlayerViewers) {
            val player = Bukkit.getPlayer(uuid)
            if (player != null && player.isOnline) {
                result.add((player as CraftPlayer).handle)
            }
        }
        return result
    }

    private fun onFirstViewerOpened(source: NmsEntity?) {
        playChestSound(openSound)
        val level = (block.world as CraftWorld).handle
        level.gameEvent(source, GameEvent.CONTAINER_OPEN, BlockPos(block.x, block.y, block.z))
    }

    private fun onLastViewerClosed(source: NmsEntity?) {
        playChestSound(closeSound)
        val level = (block.world as CraftWorld).handle
        level.gameEvent(source, GameEvent.CONTAINER_CLOSE, BlockPos(block.x, block.y, block.z))
    }

    fun getSlotItem(slot: Int): ItemStack? =
        compositeInventory.getUnsafeItem(slot)

    fun setSlotItem(slot: Int, item: ItemStack?, reason: UpdateReason? = SELF_UPDATE_REASON) {
        compositeInventory.setItem(reason, slot, item)
    }

    fun adjustSlotAmount(slot: Int, delta: Int) {
        compositeInventory.addItemAmount(SELF_UPDATE_REASON, slot, delta)
    }

    fun clearAllItems() {
        for (slot in 0 until compositeInventory.size) {
            if (compositeInventory.getUnsafeItem(slot) != null) {
                compositeInventory.setItem(SELF_UPDATE_REASON, slot, null)
            }
        }
    }

    fun notifyWindowsAndComparators(slot: Int = -1) {
        if (slot >= 0) {
            compositeInventory.notifyWindows(slot)
        } else {
            compositeInventory.notifyWindows()
        }
        notifyComparators()
    }

    fun notifyComparators() {
        if (!isEnabled)
            return
        if (Bukkit.isPrimaryThread()) {
            val level = (block.world as CraftWorld).handle
            val pos = BlockPos(block.x, block.y, block.z)
            level.updateNeighbourForOutputSignal(pos, level.getBlockState(pos).block)
        } else {
            runTask {
                if (isEnabled) {
                    val level = (block.world as CraftWorld).handle
                    val pos = BlockPos(block.x, block.y, block.z)
                    level.updateNeighbourForOutputSignal(pos, level.getBlockState(pos).block)
                }
            }
        }
    }

    private fun tickLidAnimation() {
        val shouldBeOpen = isOpen
        val prevOpenness = openness

        if (shouldBeOpen && openness < 1f) {
            openness = (openness + LID_SPEED).coerceAtMost(1f)
        } else if (!shouldBeOpen && openness > 0f) {
            openness = (openness - LID_SPEED).coerceAtLeast(0f)
        }

        if (openness != prevOpenness) {
            val inv = 1f - openness
            val eased = 1f - inv * inv * inv
            lidDisplay.metadata.apply {
                leftRotation = Quaternionf().rotateX(-eased * HALF_PI)
                transformationInterpolationDuration = 1
                transformationInterpolationStartDeltaTicks = 0
            }
        }
    }

    private fun playChestSound(sound: String) {
        block.world.playSound(
            block.location.toCenterLocation(),
            sound,
            SoundCategory.BLOCKS,
            0.5f,
            Random.nextFloat() * 0.1f + 0.9f
        )
    }

}
