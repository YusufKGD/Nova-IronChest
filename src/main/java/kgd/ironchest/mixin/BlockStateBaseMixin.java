package kgd.ironchest.mixin;

import kgd.ironchest.compat.ChestHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
abstract class BlockStateBaseMixin {

    @Inject(method = "hasAnalogOutputSignal", at = @At("HEAD"), cancellable = true)
    private void hasIronChestAnalogOutput(CallbackInfoReturnable<Boolean> cir) {
        if (ChestHooks.isIronChestBlock((BlockState) (Object) this)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getAnalogOutputSignal", at = @At("HEAD"), cancellable = true)
    private void getIronChestAnalogOutput(Level level, BlockPos pos, Direction direction, CallbackInfoReturnable<Integer> cir) {
        int signal = ChestHooks.getComparatorSignal((BlockState) (Object) this, level, pos);
        if (signal >= 0) {
            cir.setReturnValue(signal);
        }
    }

}
