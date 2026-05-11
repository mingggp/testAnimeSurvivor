package entity.item;

import core.GameManager;
import inferface.itemInterface.Droppable;
import inferface.GameObject;
import inferface.itemInterface.Usable;
import javafx.geometry.BoundingBox;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import utils.SceneManager;
import utils.SpriteManager;

public class Soda extends Item implements Usable, Droppable {

    private GameManager gameManager;
    private double usageTime;
    private double cooldown;
    private BoundingBox itemHitBox;

    public Soda(GameManager gameManager){
        super("soda");
        this.setAmount(1);
        this.gameManager = gameManager;
        this.setIcon( SpriteManager.load("item/icon/" + this.getName() +".png"));
        usageTime = -10.0;
        this.cooldown = 3;
    }
    public Soda(Soda soda){
        super(soda.getName());
        this.setAmount(1);
        this.gameManager = soda.gameManager;
        this.setIcon(soda.getIcon());
        usageTime = -10;
        this.cooldown = soda.cooldown;
    }

    @Override
    public void use(int slot) {
        if(this.getAmount() > 0 && gameManager.getGameTimer() - usageTime > cooldown){
            this.setAmount(this.getAmount()-1);
            usageTime = gameManager.getGameTimer();
            gameManager.getCharacter().heal(1000);
            SceneManager.updateBackPack(gameManager.getBackpack());

        }
    }

    @Override
    public void updateAsDroppedItem(double accumulateDeltaTime) {
        double ex = this.getMapX();
        double ey = this.getMapY();
        double dx = gameManager.getCharacter().getMapX() - ex;
        double dy = gameManager.getCharacter().getMapY() - ey;
        double distance = Math.hypot(dx, dy);


        if (distance < gameManager.getCharacter().getMagnetRadius()) {
            dx /= distance;
            dy /= distance;
            this.setMapX(ex + (dx * 400 * accumulateDeltaTime));
            this.setMapY(ey + (dy * 400 * accumulateDeltaTime));
            this.setItemHitBox(new BoundingBox(this.getMapX()-25,this.getMapY()-25,50,50));
        }
    }

    @Override
    public void renderAsDroppedItem(GraphicsContext gc, double deltaTime) {
        //double screenX = this.getMapX() - gameManager.getCharacter().getMapX() + 960;
        //double screenY = this.getMapY() - gameManager.getCharacter().getMapY() + 540;
        double mapX = this.getMapX();
        double mapY = this.getMapY();

        if(gameManager.isCloseEnoughToRender(mapX,mapY)) {
            gc.drawImage(this.getIcon(), gameManager.getScreenX(mapX)-25, gameManager.getScreenY(mapY)-25);
        }
    }

    @Override
    public BoundingBox getItemHitBox() {
        return itemHitBox;
    }

    @Override
    public void setItemHitBox(BoundingBox itemHitBox) {
        this.itemHitBox = itemHitBox;
    }

    @Override
    public GameObject copy() {
        return new Soda(this);
    }


}
