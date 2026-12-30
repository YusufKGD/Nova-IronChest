package kgd.ironchest.mixin;

import kgd.ironchest.compat.ChestHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TransportItemsBetweenContainers.TransportItemTarget.class)
abstract class TransportItemTargetMixin {

    @Inject(
        method = "getBlockEntityContainer(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/Container;",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void resolveIronChestContainer(
        BlockEntity blockEntity,
        BlockState blockState,
        Level level,
        BlockPos blockPos,
        CallbackInfoReturnable<Container> cir
    ) {
        Container container = ChestHooks.getCopperGolemContainer(blockEntity, level, blockPos);
        if (container != null) {
            cir.setReturnValue(container);
        }
    }

}
