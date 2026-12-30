package kgd.ironchest.tileentity

import net.minecraft.world.Container
import net.minecraft.world.entity.ContainerUser
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack as NmsItemStack
import org.bukkit.Location
import org.bukkit.craftbukkit.entity.CraftHumanEntity
import org.bukkit.craftbukkit.inventory.CraftItemStack
import org.bukkit.entity.HumanEntity
import org.bukkit.inventory.InventoryHolder
import xyz.xenondevs.invui.inventory.event.UpdateReason

/**
 * NMS [Container] adapter exposing a [CustomChest]'s full scrollable inventory to vanilla systems:
 * Hoppers, Hopper Minecarts, Droppers, Copper Golems, and Redstone Comparators.
 *
 * Returns live backing NMS [NmsItemStack] handles from [getItem] because vanilla [net.minecraft.world.level.block.entity.HopperBlockEntity]
 * mutates returned stacks in-place (`current.grow(count)`, `itemStack.setCount(originalCount)`) followed by [setChanged].
 */
class CustomChestContainer(
    private val chest: CustomChest
) : Container {

    private var maxStack = Container.MAX_STACK

    override fun getContainerSize(): Int = chest.totalSlots

    override fun isEmpty(): Boolean = chest.isInventoryEmpty

    override fun getItem(slot: Int): NmsItemStack {
        val bukkit = chest.getSlotItem(slot) ?: return NmsItemStack.EMPTY
        if (bukkit.isEmpty) return NmsItemStack.EMPTY
        if (bukkit is CraftItemStack) {
            return CraftItemStack.unwrap(bukkit)
        }
        // Normalize non-CraftItemStack into a live CraftItemStack stored in the inventory so in-place NMS mutations persist
        val craftStack = CraftItemStack.asBukkitCopy(CraftItemStack.asNMSCopy(bukkit))
        chest.setSlotItem(slot, craftStack, UpdateReason.SUPPRESSED)
        val stored = chest.getSlotItem(slot)
        return if (stored is CraftItemStack) CraftItemStack.unwrap(stored) else CraftItemStack.asNMSCopy(craftStack)
    }

    override fun removeItem(slot: Int, amount: Int): NmsItemStack {
        if (amount <= 0) return NmsItemStack.EMPTY
        val live = getItem(slot)
        if (live.isEmpty) return NmsItemStack.EMPTY

        val taken = live.split(amount)
        if (live.isEmpty) {
            chest.setSlotItem(slot, null, UpdateReason.SUPPRESSED)
        }
        chest.notifyWindowsAndComparators(slot)
        return taken
    }

    override fun removeItemNoUpdate(slot: Int): NmsItemStack {
        val live = getItem(slot)
        if (live.isEmpty) return NmsItemStack.EMPTY

        val result = live.copy()
        chest.setSlotItem(slot, null, UpdateReason.SUPPRESSED)
        return result
    }

    override fun setItem(slot: Int, stack: NmsItemStack) {
        val bukkit = if (stack.isEmpty) null else CraftItemStack.asBukkitCopy(stack)
        chest.setSlotItem(slot, bukkit)
    }

    override fun getMaxStackSize(): Int = maxStack

    override fun setMaxStackSize(size: Int) {
        maxStack = size
    }

    override fun setChanged() {
        chest.notifyWindowsAndComparators()
    }

    override fun stillValid(player: Player): Boolean = chest.isEnabled

    override fun startOpen(user: ContainerUser) {
        chest.addEntityViewer(user)
    }

    override fun stopOpen(user: ContainerUser) {
        chest.removeEntityViewer(user)
    }

    override fun getEntitiesWithContainerOpen(): List<ContainerUser> =
        chest.getOpenContainerUsers()

    override fun clearContent() {
        chest.clearAllItems()
    }

    override fun getContents(): List<NmsItemStack> =
        List(containerSize) { getItem(it) }

    override fun onOpen(who: CraftHumanEntity) = Unit

    override fun onClose(who: CraftHumanEntity) = Unit

    override fun getViewers(): List<HumanEntity> = emptyList()

    override fun getOwner(): InventoryHolder? = null

    override fun getLocation(): Location = chest.block.location

}
