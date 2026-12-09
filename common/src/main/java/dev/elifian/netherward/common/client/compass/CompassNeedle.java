package dev.elifian.netherward.common.client.compass;

import dev.elifian.netherward.common.item.InfernalCompassItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class CompassNeedle {
    private static final double SPIN_DISTANCE_SQUARED = 0.001;

    private static double rotation;
    private static double deltaRotation;
    private static long lastUpdateTick;

    private CompassNeedle() {
    }

    public static float angle(ItemStack stack, ClientLevel clientLevel, LivingEntity entity, int seed) {
        Entity holder = entity != null ? entity : stack.getEntityRepresentation();
        if (holder == null) return 0.0F;
        Level level = clientLevel != null ? clientLevel : holder.level();
        long gameTime = level.getGameTime();
        BlockPos target = InfernalCompassItem.target(stack, level);
        double deltaX = target == null ? 0.0 : target.getX() + 0.5 - holder.getX();
        double deltaZ = target == null ? 0.0 : target.getZ() + 0.5 - holder.getZ();
        if (deltaX * deltaX + deltaZ * deltaZ < SPIN_DISTANCE_SQUARED) return spin(seed, gameTime);
        double targetAngle = Math.atan2(deltaZ, deltaX) / (Math.PI * 2.0);
        double holderAngle = Mth.positiveModulo(holder.getYRot() / 360.0, 1.0);
        float rawAngle = Mth.positiveModulo((float) (1.0 - (holderAngle - 0.25 - targetAngle)), 1.0F);
        if (!(holder instanceof Player player) || !player.isLocalPlayer()) return rawAngle;
        double baseRotation = Mth.positiveModulo(0.25 - holder.getVisualRotationYInDegrees() / 360.0, 1.0);
        if (lastUpdateTick != gameTime) update(gameTime, baseRotation);
        return Mth.positiveModulo((float) (Mth.positiveModulo(rawAngle - baseRotation, 1.0) + rotation), 1.0F);
    }

    private static float spin(int seed, long gameTime) {
        if (lastUpdateTick != gameTime) update(gameTime, Math.random());
        return Mth.positiveModulo((float) (rotation + (double) (seed * 1327217883) / Integer.MAX_VALUE), 1.0F);
    }

    private static void update(long gameTime, double target) {
        lastUpdateTick = gameTime;
        double delta = Mth.positiveModulo(target - rotation + 0.5, 1.0) - 0.5;
        deltaRotation += delta * 0.1;
        deltaRotation *= 0.8;
        rotation = Mth.positiveModulo(rotation + deltaRotation, 1.0);
    }
}
