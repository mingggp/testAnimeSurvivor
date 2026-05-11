package entity.weapon.evolvedWeapon;

import core.GameManager;
import entity.enemy.Enemy;
import entity.weapon.Standard;
import entity.weapon.Weapon;
import inferface.GameObject;
import javafx.geometry.BoundingBox;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import utils.SpriteManager;

public class Lazer extends Weapon {

    private final GameManager gameManager;
    private final Image sprite;
    private double timeSinceUse;
    private double width;
    private double height;
    private double damage;
    private BoundingBox hitbox;
    private double duration;
    private double hitInterval;
    private double timeSinceLastHit;
    private int spriteCounterColumn;
    private int spriteCounterRow;
    private Standard standard;

    public Lazer(GameManager gameManager,Standard standard){
        super("Lazer",1,30);
        this.gameManager = gameManager;
        this.setIcon(SpriteManager.load("weapon/icon/Lazer.png"));
        this.sprite = SpriteManager.load("weapon/asset/mania3.png");
        timeSinceUse = this.getCooldown();
        width = 616;
        height = 1080;
        damage = 40;
        duration = 15;
        hitInterval = 0.3;
        timeSinceLastHit =0.5;
        this.standard = standard;
    }
    //don't actually need this anymore
    public Lazer(Lazer lazer){
        super(lazer.getName(), lazer.getMaxLevel(), lazer.getCooldown());
        this.setIcon(lazer.getIcon());
        this.gameManager = lazer.gameManager;
        this.sprite = lazer.sprite;
        this.timeSinceUse = lazer.timeSinceUse;
        this.height = lazer.height;
        this.width = lazer.width;
        this.damage = lazer.damage;
        this.duration = lazer.duration;
        this.hitInterval = lazer.hitInterval;
        this.timeSinceLastHit = lazer.timeSinceLastHit;
        this.spriteCounterColumn = 0;
        this.spriteCounterRow = 0;
    }
    @Override
    public void use(double accumulateDeltaTime) {
        if(timeSinceUse >= this.getCooldown()) {
            timeSinceUse =0;
            if(!gameManager.getUsingWeaponList().contains(this))gameManager.getUsingWeaponList().add(this);
        }
        standard.use(accumulateDeltaTime);
    }

    @Override
    public void update(double accumulateDeltaTime) {
        this.setMapX(gameManager.getCharacter().getMapX());
        this.setMapY(gameManager.getCharacter().getMapY());
        this.hitbox = new BoundingBox(this.getMapX()-width/2,this.getMapY()-height/2,width,height);
        if(timeSinceUse<duration && timeSinceLastHit > hitInterval) {
            timeSinceLastHit =0;
            for (Enemy enemy : gameManager.getInGameEnemyList()) {
                if (enemy.getHitbox().intersects(this.hitbox)) {
                    enemy.takeDamage(damage, 0.25, 0, Color.PINK);
                }
            }
        }
        timeSinceUse+=accumulateDeltaTime;
        timeSinceLastHit+=accumulateDeltaTime;
        spriteCounterColumn ++;
        if(spriteCounterColumn>8){
            spriteCounterColumn=0;
            spriteCounterRow++;
        }
        if(timeSinceUse<duration-0.66){
            if(spriteCounterRow ==4 && spriteCounterColumn ==5){
                spriteCounterRow=3;
                spriteCounterColumn =2;
            }
        }
        if(spriteCounterRow ==7 && spriteCounterColumn >4){
            spriteCounterColumn=4;
        }
        if(timeSinceUse>=duration) {
            spriteCounterColumn = 0;
            spriteCounterRow = 0;
        }
    }

    @Override
    public void render(GraphicsContext gc, double deltaTime) {
        gc.drawImage(sprite, spriteCounterColumn*256,spriteCounterRow*448 ,256,448,gameManager.getScreenX(this.getMapX())-width/2,gameManager.getScreenY(this.getMapY())-height/2,width,height);
    }
    @Override
    public void upgrade(){

    }

    @Override
    public boolean isExpired() {
        return false;//timeSinceUse>duration;
    }

    @Override
    public GameObject copy() {
        return new Lazer(this);
    }
}
