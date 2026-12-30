package kgd.ironchest.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import kgd.ironchest.compat.ChestHooks;
import net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers;
import net.minecraft.world.entity.animal.golem.CopperGolemAi;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;

@Mixin(CopperGolemAi.class)
abstract class CopperGolemAiMixin {

    @ModifyArg(
        method = "initIdleActivity",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/entity/ai/behavior/TransportItemsBetweenContainers;<init>(FLjava/util/function/Predicate;Ljava/util/function/Predicate;IILjava/util/Map;Ljava/util/function/Consumer;Ljava/util/function/Predicate;)V"
        ),
        index = 2
    )
    private static Predicate<BlockState> allowIronChestsAsDestination(Predicate<BlockState> original) {
        return state -> original.test(state) || ChestHooks.isIronChestBlock(state);
    }

    @ModifyReturnValue(method = "shouldQueueForTarget", at = @At("RETURN"))
    private static Predicate<TransportItemsBetweenContainers.TransportItemTarget> queueForOpenIronChest(
        Predicate<TransportItemsBetweenContainers.TransportItemTarget> original
    ) {
        return target -> original.test(target) || ChestHooks.isIronChestOpen(target.blockEntity());
    }

}
