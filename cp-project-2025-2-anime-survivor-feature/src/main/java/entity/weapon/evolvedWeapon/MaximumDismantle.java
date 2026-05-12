package entity.weapon.evolvedWeapon;

import core.GameManager;
import entity.enemy.Enemy;
import entity.weapon.Dismantle;
import entity.weapon.Weapon;
import inferface.GameObject;
import javafx.geometry.BoundingBox;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import utils.SpriteManager;

import java.util.ArrayList;
import utils.SpriteManager;

public class MaximumDismantle extends Weapon {

    private GameManager gameManager;
    private double timeSinceUse;
    private Enemy target;
    private Image sprite;
    private ArrayList<Enemy> hittedEnemyList;
    private int speed;
    private double dx,dy;
    private BoundingBox hitbox;
    private double damage;


    private double width;
    private double height;

    public MaximumDismantle(GameManager gameManager){
        super("maximumDismantle",1,2);
        sprite = SpriteManager.load("weapon/asset/maximumDismantle.png");
        this.setIcon(SpriteManager.load("weapon/icon/maximumDismantleIcon.png"));
        this.gameManager = gameManager;
        this.speed = 2000;
        timeSinceUse = 0;
        width = 400;
        height = 400;
        damage = 100;
    }
    public MaximumDismantle(MaximumDismantle maximumDismantle, Enemy target){
        super(maximumDismantle.getName(), maximumDismantle.getMaxLevel(), maximumDismantle.getCooldown());
        this.speed = maximumDismantle.speed;
        this.gameManager = maximumDismantle.gameManager;
        this.setMapX(gameManager.getCharacter().getMapX());
        this.setMapY(gameManager.getCharacter().getMapY());
        this.sprite = maximumDismantle.sprite;
        this.target = target;
        hittedEnemyList = new ArrayList<>();
        width = maximumDismantle.width;
        height = maximumDismantle.height;
        damage = maximumDismantle.damage;
        timeSinceUse = 0;
    }

    @Override
    public void use(double accumulateDeltaTime) {
        if(timeSinceUse >= 0) {
            gameManager.getUsingWeaponList().add(new MaximumDismantle(this,gameManager.getClosestTarget()));
            timeSinceUse -= this.getCooldown();
        }
        timeSinceUse += accumulateDeltaTime;
    }

    @Override
    public void update(double accumulateDeltaTime) {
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
                if(!hittedEnemyList.contains(enemy) && enemy.getHitbox().intersects(this.hitbox)){
                    enemy.takeDamage(damage,0,0.3, Color.RED);
                    hittedEnemyList.add(enemy);
                }
            }
        }





        timeSinceUse += accumulateDeltaTime;

        this.setMapX(this.getMapX() + (dx * this.speed * accumulateDeltaTime));
        this.setMapY(this.getMapY() + (dy * this.speed * accumulateDeltaTime));
        this.hitbox = new BoundingBox(this.getMapX() -(width/2.0), this.getMapY() -(height/2.0), width, height);
    }

    @Override
    public void render(GraphicsContext gc, double deltaTime) {
        double mapX = this.getMapX();
        double mapY = this.getMapY();

        if(gameManager.isCloseEnoughToRender(mapX,mapY)) {

            gc.save();

            gc.translate(gameManager.getScreenX(mapX), gameManager.getScreenY(mapY));
            gc.rotate(Math.toDegrees(Math.atan2(dy, dx)));
            gc.drawImage(sprite, -width/2, -height/2,width,height);

            gc.restore();
        }
    }

    @Override
    public boolean isExpired() {
        return timeSinceUse > 1;
    }

    @Override
    public void upgrade() {

    }

    @Override
    public GameObject copy() {
        return null;
    }
}
