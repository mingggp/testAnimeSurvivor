package entity.accessory;

import core.GameManager;
import inferface.GameObject;
import javafx.scene.image.Image;
import utils.SpriteManager;

public class AcolyteHat extends Accessory{
    public AcolyteHat(GameManager gameManager){
        super("acolytehat",8);
        this.setIcon(SpriteManager.load("accessory/icon/acolytehat.png"));
    }

    @Override
    public GameObject copy() {
        return null;
    }
}
