package entity.weapon;

import core.GameManager;
import inferface.GameObject;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import utils.SpriteManager;

public class Red extends Weapon{

    public Red(GameManager gameManager){
        super("red",8,1);
        this.setIcon(SpriteManager.load("weapon/icon/red.png"));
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
    public void upgrade(){
        this.setLevel(Integer.parseInt(getLevel())+1);
    }

    @Override
    public boolean isExpired() {
        return false;
    }

    @Override
    public GameObject copy() {
        return null;
    }
}
