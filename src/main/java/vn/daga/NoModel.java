package vn.daga;

import org.bukkit.Sound;
import org.bukkit.entity.Entity;

/** Bản tạm: dùng gà vanilla, chưa gắn model. */
public final class NoModel implements ModelAdapter {
    @Override
    public void attach(Entity entity, String model) {}

    @Override
    public void play(Entity entity, String animation) {
        if (entity == null || !entity.isValid()) return;
        if ("crow".equals(animation)) {
            entity.getWorld().playSound(entity.getLocation(), Sound.ENTITY_CHICKEN_AMBIENT, 1.5f, 0.6f);
        }
    }

    @Override
    public void detach(Entity entity) {}
}
