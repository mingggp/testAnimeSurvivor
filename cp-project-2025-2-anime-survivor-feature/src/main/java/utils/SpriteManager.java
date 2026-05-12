package utils;

import javafx.scene.image.Image;

public class SpriteManager {

    public static Image load(String path) {
        return new Image(SpriteManager.class.getResourceAsStream("/" + path));
    }
}
