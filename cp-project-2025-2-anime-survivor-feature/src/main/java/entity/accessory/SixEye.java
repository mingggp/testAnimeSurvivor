package entity.accessory;

import core.GameManager;
import inferface.GameObject;
import javafx.scene.image.Image;
import utils.SpriteManager;

public class SixEye extends Accessory{
    public SixEye(GameManager gameManager){
        super("sixeye",8);
        this.setIcon(SpriteManager.load("accessory/icon/sixeye.png"));
    }

    @Override
    public GameObject copy() {
        return null;
    }
}
