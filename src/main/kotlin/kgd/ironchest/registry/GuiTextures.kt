package kgd.ironchest.registry

import kgd.ironchest.IronChest
import xyz.xenondevs.nova.initialize.Init
import xyz.xenondevs.nova.initialize.InitStage
import xyz.xenondevs.nova.registry.RegistryEntry
import xyz.xenondevs.nova.ui.overlay.guitexture.GuiTexture

@Init(stage = InitStage.PRE_PACK)
object GuiTextures {

    val CHEST_GUI: RegistryEntry.Nova<GuiTexture> = IronChest.guiTexture("chest_gui") {
        texture { path("gui/chest_gui") }
    }

}
