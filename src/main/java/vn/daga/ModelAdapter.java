package vn.daga;

import org.bukkit.entity.Entity;

/** Lớp trung gian để gắn model (BetterModel) sau. Animation: idle, walk, attack, crow. */
public interface ModelAdapter {
    void attach(Entity entity, String model);

    void play(Entity entity, String animation);

    void detach(Entity entity);
}
