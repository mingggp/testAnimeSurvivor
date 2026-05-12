package entity.accessory;

import core.GameManager;
import inferface.GameObject;
import javafx.scene.image.Image;
import utils.SpriteManager;

public class KeyPad extends Accessory{

    public KeyPad(GameManager gameManager){
        super("keypad",8);
        this.setIcon(SpriteManager.load("accessory/icon/keypad.png"));
    }

    @Override
    public GameObject copy() {
        return null;
    }
}
