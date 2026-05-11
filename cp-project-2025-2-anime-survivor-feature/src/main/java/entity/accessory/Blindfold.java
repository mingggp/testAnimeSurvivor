package entity.accessory;

import core.GameManager;
import inferface.GameObject;
import javafx.scene.image.Image;

public class Blindfold extends Accessory{
    public Blindfold(GameManager gameManager){
        super("gojoblindfold",8);
        this.setIcon(new Image("accessory/icon/gojoblindfold.png"));
    }

    @Override
    public GameObject copy() {
        return null;
    }
}
