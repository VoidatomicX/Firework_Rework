package arsenal.firework_rework;

import arsenal.firework_rework.api.FireworkExplosionScheduler;
import arsenal.firework_rework.enchantment.ModEnchantments;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public class Firework_rework implements ModInitializer {

    @Override
    public void onInitialize() {
        ModEnchantments.register();

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            FireworkExplosionScheduler.tick();
        });
    }
}
