package inferface;

import entity.enemy.Enemy;

import java.util.ArrayList;

public interface Updatable {
    void update(double accumulateDeltaTime);
    boolean isExpired();
}
