package entity.accessory;

import core.GameManager;
import inferface.GameObject;
import javafx.scene.image.Image;

public class GojoGlasses extends Accessory{

    public GojoGlasses(GameManager gameManager){
        super("gojoglass",8);
        this.setIcon(new Image("accessory/icon/gojoglass.png"));
    }

    @Override
    public GameObject copy() {
        return null;
    }
}
