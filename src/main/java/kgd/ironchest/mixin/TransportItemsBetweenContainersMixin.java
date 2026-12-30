package kgd.ironchest.mixin;

import kgd.ironchest.compat.ChestHooks;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Mixin(TransportItemsBetweenContainers.class)
abstract class TransportItemsBetweenContainersMixin {

    @Shadow
    protected abstract AABB getTargetSearchArea(PathfinderMob mob);

    @Shadow
    protected abstract int getHorizontalSearchDistance(PathfinderMob mob);

    @Shadow
    protected abstract TransportItemsBetweenContainers.@Nullable TransportItemTarget isTargetValidToPick(
        PathfinderMob body,
        Level level,
        BlockEntity blockEntity,
        Set<GlobalPos> visitedPositions,
        Set<GlobalPos> unreachablePositions,
        AABB targetBlockSearchArea
    );

    @Inject(method = "getTransportTarget", at = @At("RETURN"), cancellable = true)
    private void includeIronChestTargets(
        ServerLevel level,
        PathfinderMob body,
        CallbackInfoReturnable<Optional<TransportItemsBetweenContainers.TransportItemTarget>> cir
    ) {
        Optional<TransportItemsBetweenContainers.TransportItemTarget> current = cir.getReturnValue();
        TransportItemsBetweenContainers.TransportItemTarget best = current.orElse(null);
        double bestDistSq = best != null ? best.pos().distToCenterSqr(body.position()) : Double.MAX_VALUE;

        AABB searchArea = getTargetSearchArea(body);
        Set<GlobalPos> visited = body.getBrain().getMemory(MemoryModuleType.VISITED_BLOCK_POSITIONS).orElse(Set.of());
        Set<GlobalPos> unreachable = body.getBrain().getMemory(MemoryModuleType.UNREACHABLE_TRANSPORT_BLOCK_POSITIONS).orElse(Set.of());
        List<ChunkPos> chunks = ChunkPos.rangeClosed(
            ChunkPos.containing(body.blockPosition()),
            Math.floorDiv(getHorizontalSearchDistance(body), 16) + 1
        ).toList();

        boolean changed = false;
        for (ChunkPos chunkPos : chunks) {
            LevelChunk chunk = level.getChunkSource().getChunkNow(chunkPos.x(), chunkPos.z());
            if (chunk == null)
                continue;

            for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                if (!ChestHooks.isIronChestBlockEntity(blockEntity))
                    continue;

                double distSq = blockEntity.getBlockPos().distToCenterSqr(body.position());
                if (distSq < bestDistSq) {
                    TransportItemsBetweenContainers.TransportItemTarget candidate =
                        isTargetValidToPick(body, level, blockEntity, visited, unreachable, searchArea);
                    if (candidate != null) {
                        best = candidate;
                        bestDistSq = distSq;
                        changed = true;
                    }
                }
            }
        }

        if (changed) {
            cir.setReturnValue(Optional.ofNullable(best));
        }
    }

}
