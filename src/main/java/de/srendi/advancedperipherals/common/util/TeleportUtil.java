package de.srendi.advancedperipherals.common.util;

import net.minecraft.world.entity.EntitySpawnReason;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class TeleportUtil {
    private TeleportUtil() {}

    @Nullable
    public static <T extends Entity> T teleportToWithPassengers(@NotNull T entity, ServerLevel newLevel, Vec3 newPos) {
        Vec3 oldPos = entity.position();
        List<Entity> passengers = new ArrayList<>(entity.getPassengers());
        T newEntity;
        if (entity instanceof ServerPlayer player) {
            player.teleportTo(newLevel, newPos.x, newPos.y, newPos.z, Set.of(), player.getYRot(), player.getXRot(), true);
            newEntity = entity;
        } else {
            newEntity = (T) entity.getType().create(newLevel, EntitySpawnReason.DIMENSION_TRAVEL);
            if (newEntity == null) {
                return null;
            }
            entity.ejectPassengers();
            newEntity.restoreFrom(entity);
            newEntity.snapTo(newPos.x, newPos.y, newPos.z, newEntity.getYRot(), newEntity.getXRot());
            newLevel.addDuringTeleport(newEntity);
            entity.setRemoved(Entity.RemovalReason.CHANGED_DIMENSION);
        }
        for (Entity p : passengers) {
            Entity newPassenger = teleportToWithPassengers(p, newLevel, p.position().subtract(oldPos).add(newPos));
            if (newPassenger != null) {
                newPassenger.startRiding(newEntity, true, false);
            }
        }
        return newEntity;
    }
}
