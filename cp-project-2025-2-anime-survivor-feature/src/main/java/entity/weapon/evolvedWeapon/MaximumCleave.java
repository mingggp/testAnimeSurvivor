package entity.weapon.evolvedWeapon;

import entity.weapon.Weapon;
import inferface.GameObject;
import javafx.scene.canvas.GraphicsContext;

public class MaximumCleave extends Weapon {

    public MaximumCleave(String name, int maxLevel, double cooldown) {
        super(name, maxLevel, cooldown);
    }

    @Override
    public void use(double accumulateDeltaTime) {

    }

    @Override
    public void update(double accumulateDeltaTime) {

    }

    @Override
    public void render(GraphicsContext gc, double deltaTime) {

    }

    @Override
    public boolean isExpired() {
        return false;
    }

    @Override
    public void upgrade() {

    }

    @Override
    public GameObject copy() {
        return null;
    }
}
