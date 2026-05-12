package entity.weapon;

import core.GameManager;
import entity.accessory.Accessory;
import entity.accessory.SukunaArm;
import entity.enemy.Enemy;
import entity.weapon.evolvedWeapon.MaximumDismantle;
import inferface.GameObject;
import inferface.weaponInterface.Evolvable;
import javafx.geometry.BoundingBox;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import utils.SpriteManager;

import java.util.ArrayList;
import java.util.Objects;
import utils.SpriteManager;

public class Dismantle extends Weapon implements Evolvable {

    private GameManager gameManager;
    private double timeSinceUse;
    private Enemy target;
    private Image sprite;
    private ArrayList<Enemy> hittedEnemyList;
    private int speed;
    private double dx;
    private double dy;
    private BoundingBox hitbox;
    private double damage;


    private double width;
    private double height;

    //for all weapon list
    public Dismantle(GameManager gameManager){
        super("dismantle",8,3);
        sprite = SpriteManager.load("weapon/asset/dismantle.png");
        this.setIcon(SpriteManager.load("weapon/icon/dismantle.png"));
        this.gameManager = gameManager;
        this.speed = 1000;
        timeSinceUse = 0;
        width = 100;
        height = 100;
        damage = 10;
    }
    //for copy
    public Dismantle(Dismantle dismantle){
        super(dismantle.getName(), dismantle.getMaxLevel(), dismantle.getCooldown());
        sprite = dismantle.sprite;
        this.setIcon(dismantle.getIcon());
        this.gameManager = dismantle.gameManager;
        this.speed = dismantle.getSpeed();
        timeSinceUse = 0;
        width = dismantle.width;
        height = dismantle.height;
        damage = dismantle.damage;
    }
    //for use
    public Dismantle(Dismantle dismantle,Enemy target){
        super(dismantle.getName(), dismantle.getMaxLevel(), dismantle.getCooldown());
        this.speed = dismantle.getSpeed();
        this.gameManager = dismantle.gameManager;
        this.setMapX(gameManager.getCharacter().getMapX());
        this.setMapY(gameManager.getCharacter().getMapY());
        this.sprite = dismantle.sprite;
        this.target = target;
        hittedEnemyList = new ArrayList<>();
        width = dismantle.width;
        height = dismantle.height;
        damage = dismantle.damage;
        timeSinceUse = 0;
    }

    @Override
    public void use(double accumulateDeltaTime){
        if(timeSinceUse >= 0) {
            gameManager.getUsingWeaponList().add(new Dismantle(this,gameManager.getClosestTarget()));
            timeSinceUse -= this.getCooldown();
        }
        timeSinceUse += accumulateDeltaTime;
    }
    @Override
    public void update(double accumulateDeltaTime){


        if(timeSinceUse == 0 && target != null) {
            double wx = this.getMapX();
            double wy = this.getMapY();
            dx = target.getMapX() - wx;
            dy = target.getMapY() - wy;
            double distance = Math.hypot(dx, dy);
            dx /= distance;
            dy /= distance;
        }
        else if(target == null){
            dx = 1;
        }
        if(timeSinceUse > 0) {
            for(Enemy enemy : gameManager.getInGameEnemyList()){
                if(!hittedEnemyList.contains(enemy) && enemy.getHitbox().intersects(this.getHitbox())){
                    enemy.takeDamage(damage,0,0.2, Color.RED);
                    hittedEnemyList.add(enemy);
                }
            }
        }





        timeSinceUse += accumulateDeltaTime;

        this.setMapX(this.getMapX() + (dx * this.getSpeed() * accumulateDeltaTime));
        this.setMapY(this.getMapY() + (dy * this.getSpeed() * accumulateDeltaTime));
        this.hitbox = new BoundingBox(this.getMapX() -(width/2.0), this.getMapY() -(height/2.0), width, height);

    }
    @Override
    public void render(GraphicsContext gc, double deltaTime){
        double mapX = this.getMapX();
        double mapY = this.getMapY();
        //double screenX = mapX - gameManager.getCharacter().getMapX() + 960;
        //double screenY = mapY - gameManager.getCharacter().getMapY()  + 540;


        if(gameManager.isCloseEnoughToRender(mapX,mapY)) {

            gc.save();

            gc.translate(gameManager.getScreenX(mapX), gameManager.getScreenY(mapY));
            gc.rotate(Math.toDegrees(Math.atan2(dy, dx)));
            //gc.drawImage(sprite, -sprite.getWidth()/2, -sprite.getHeight()/2);
            gc.drawImage(sprite, -width/2, -height/2,width,height);

            gc.restore();
        }
    }
    @Override
    public boolean isExpired(){
        return timeSinceUse > 1;
    }
    @Override
    public GameObject copy(){
        return new Dismantle(this);
    }

    @Override
    public void upgrade(){
        this.setLevel(Integer.parseInt(getLevel())+1);
        width *= 1.1;
        height *= 1.1;
        setCooldown(getCooldown()-0.2);
        damage += 10;
    }


    @Override
    public boolean isEvolvable() {

        for(Accessory accessory : gameManager.getAccessoryList()){
            if(accessory instanceof SukunaArm){
                return Objects.equals(this.getLevel(), "Max");
            }
        }
        return false;
    }

    @Override
    public void Evolve(int index) {
        gameManager.getWeaponList()[index] = new MaximumDismantle(this.gameManager);
    }


    public int getSpeed() {
        return speed;
    }

    public BoundingBox getHitbox() {
        return hitbox;
    }


}
