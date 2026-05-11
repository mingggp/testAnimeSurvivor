package entity.weapon;

import core.GameManager;
import inferface.GameObject;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class Blue extends Weapon{

    public Blue(GameManager gameManager){
        super("blue",8,1);
        this.setIcon(new Image("weapon/icon/blue.png"));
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
    public void upgrade(){
        this.setLevel(Integer.parseInt(getLevel())+1);
    }

    @Override
    public GameObject copy() {
        return null;
    }
}
