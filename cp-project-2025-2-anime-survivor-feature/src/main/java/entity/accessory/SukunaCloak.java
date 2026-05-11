package entity.accessory;

import core.GameManager;
import inferface.GameObject;
import javafx.scene.image.Image;
import utils.SpriteManager;

public class SukunaCloak extends Accessory {
    public SukunaCloak(GameManager gameManager){
        super("sukunaCloak",8);
        this.setIcon(SpriteManager.load("accessory/icon/sukunaCloak.png"));
    }

    @Override
    public GameObject copy() {
        return null;
    }
}

