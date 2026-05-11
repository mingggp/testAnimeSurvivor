package entity.item;

import core.GameManager;
import inferface.itemInterface.Droppable;
import inferface.GameObject;
import inferface.Updatable;
import inferface.itemInterface.Usable;
import javafx.geometry.BoundingBox;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import utils.SceneManager;
import utils.SpriteManager;


public class Harvest extends Item implements Usable, Updatable , Droppable {

    private GameManager gameManager;
    private double time;
    private double usageTime;
    private double duration;
    private double cooldown;
    private BoundingBox itemHitBox;
    //for all item list
    public Harvest(GameManager gameManager){
        super("harvest");
        this.setAmount(1);
        this.gameManager = gameManager;
        this.setIcon( SpriteManager.load("item/icon/" + this.getName() +".png"));
        usageTime = -10.0;
        this.duration = 5;
        this.cooldown = 5;
    }
    //for copy
    public Harvest(Harvest harvest){
        super(harvest.getName());
        this.setAmount(1);
        this.setIcon( harvest.getIcon());
        this.gameManager = harvest.gameManager;
        this.duration = harvest.duration;
        this.cooldown = 5;
        usageTime = -10.0;
        time = 0.0;
    }

    @Override
    public void use(int slot) {
        if(this.getAmount() > 0 && gameManager.getGameTimer() - usageTime > cooldown){
            this.setAmount(this.getAmount()-1);
            usageTime = gameManager.getGameTimer();
            gameManager.getUsingItemList().add(new Harvest(this));
            SceneManager.updateBackPack(gameManager.getBackpack());

        }/*
        else if (this.getAmount() == 1 && gameManager.getGameTimer() - usageTime > cooldown){
            gameManager.backpack[slot] = null;
            gameManager.usingItemList.add(new Harvest(this));
            SceneManager.updateBackPack(gameManager.backpack);
        }*/
    }
    @Override
    public void update(double accumulateDeltaTime){
        if(time == 0){
            gameManager.getCharacter().setMagnetRadius(1000*gameManager.getCharacter().getMagnetRadius());
        }
        time += accumulateDeltaTime;
        if(time>= duration){
            gameManager.getCharacter().setMagnetRadius(gameManager.getCharacter().getMagnetRadius()/1000);
        }
    }
    @Override
    public boolean isExpired(){
        return time >= duration;
    }
    @Override
    public void updateAsDroppedItem(double accumulateDeltaTime){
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
    public void renderAsDroppedItem(GraphicsContext gc , double deltaTime){
        //double screenX = this.getMapX() - gameManager.getCharacter().getMapX() + 960;
        //double screenY = this.getMapY() - gameManager.getCharacter().getMapY() + 540;
        double mapX = this.getMapX();
        double mapY = this.getMapY();

        if(gameManager.isCloseEnoughToRender(mapX,mapY)) {
            gc.drawImage(this.getIcon(), gameManager.getScreenX(mapX)-25, gameManager.getScreenY(mapY)-25);
        }
    }
    @Override
    public BoundingBox getItemHitBox(){
        return itemHitBox;
    }
    @Override
    public void setItemHitBox(BoundingBox itemHitBox){
        this.itemHitBox = itemHitBox;
    }
    public GameObject copy(){
        return new Harvest(this);
    }
}
