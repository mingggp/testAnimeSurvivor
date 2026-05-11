package entity.accessory;

import core.GameManager;
import inferface.GameObject;
import javafx.scene.image.Image;

public class SixEye extends Accessory{
    public SixEye(GameManager gameManager){
        super("sixeye",8);
        this.setIcon(new Image("accessory/icon/sixeye.png"));
    }

    @Override
    public GameObject copy() {
        return null;
    }
}
