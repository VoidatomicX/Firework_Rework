package arsenal.firework_rework.api;

import net.minecraft.entity.projectile.FireworkRocketEntity;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class FireworkExplosionScheduler {

    private static final List<ScheduledExplosion> EXPLOSIONS = new ArrayList<>();

    public static void schedule(FireworkRocketEntity rocket, int starCount, double powerMultiplier) {
        for (int i = 0; i < starCount; i++) {
            EXPLOSIONS.add(new ScheduledExplosion(
                    rocket.getWorld(),
                    rocket.getPos(),
                    rocket.getOwner(),
                    i * 3, // 3 ticks between explosions
                    powerMultiplier
            ));
        }
    }

    public static void tick() {
        Iterator<ScheduledExplosion> iterator = EXPLOSIONS.iterator();

        while (iterator.hasNext()) {
            ScheduledExplosion explosion = iterator.next();

            explosion.delay--;

            if (explosion.delay <= 0) {
                explosion.explode();
                iterator.remove();
            }
        }
    }
}