package arsenal.firework_rework.api;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

public class ScheduledExplosion {

    private final World world;
    private final Vec3d pos;
    private final Entity owner;
    public int delay;
    private final double powerMultiplier;

    public ScheduledExplosion(World world, Vec3d pos, Entity owner, int delay, double powerMultiplier) {
        this.world = world;
        this.pos = pos;
        this.owner = owner;
        this.delay = delay;
        this.powerMultiplier = powerMultiplier;
    }

    public boolean tickAndCheck() {
        delay--;
        return delay <= 0;
    }

    public void explode() {

        Vec3d explosionPos = pos.add(
                (world.random.nextDouble() - 0.5) * 1.0,
                0,
                (world.random.nextDouble() - 0.5) * 1.0
        );

        List<LivingEntity> entities = world.getEntitiesByClass(
                LivingEntity.class,
                Box.of(explosionPos, 8, 8, 8),
                entity -> entity.isAlive() && !entity.isSpectator()
        );

        for (LivingEntity entity : entities) {

            double distance = entity.getPos().distanceTo(explosionPos);
            if (distance > 4.0) continue;

            Vec3d push = entity.getPos().subtract(explosionPos);

            if (push.lengthSquared() == 0) {
                push = new Vec3d(0, 1, 0);
            } else {
                push = push.normalize();
            }

            double strength = (0.35 - (distance / 10.0)) * powerMultiplier;
            strength = Math.max(0.05, strength);

            entity.addVelocity(
                    push.x * strength,
                    push.y * strength,
                    push.z * strength
            );

            entity.timeUntilRegen = 0;

            entity.damage(
                    world.getDamageSources().explosion(null),
                    2.0F
            );

            entity.velocityModified = true;
        }
    }
}