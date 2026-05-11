package entity.accessory;

import core.GameManager;
import inferface.GameObject;
import javafx.scene.image.Image;

public class SukunaArm extends Accessory{
    public SukunaArm(GameManager gameManager){
        super("sukunaArm",8);
        this.setIcon(new Image("accessory/icon/sukunaArm.png"));
    }

    @Override
    public GameObject copy() {
        return null;
    }
}
