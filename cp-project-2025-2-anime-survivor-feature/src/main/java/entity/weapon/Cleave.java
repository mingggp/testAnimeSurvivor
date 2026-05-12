package entity.weapon;

import core.GameManager;
import entity.character.Character;
import entity.enemy.Enemy;
import inferface.GameObject;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import vfx.VFXManager;
import utils.SpriteManager;

import java.util.Random;
import utils.SpriteManager;

public class Cleave extends Weapon {

    private final GameManager gameManager;
    private final Image sprite;
    private double timeSinceUse;
    private int size;
    private double damage;
    private double hitInterval;
    private double timeSinceLastHit;
    private double range;
    private boolean haveTarget;

    public Cleave(GameManager gameManager){
        super("cleave",8,0);
        this.setIcon(SpriteManager.load("weapon/icon/cleave.png"));
        this.sprite = (SpriteManager.load("weapon/asset/blackSlash.png"));
        this.gameManager = gameManager;
        timeSinceUse = 10;
        size = 288;
        damage = 10;
        hitInterval = 0.15;
        timeSinceLastHit =0.5;
        range = 192;
    }
    public Cleave(Cleave cleave){
        super(cleave.getName(), cleave.getMaxLevel(), cleave.getCooldown());
        this.setIcon(cleave.getIcon());
        this.sprite = (cleave.sprite);
        this.gameManager = cleave.gameManager;
        this.timeSinceUse = this.getCooldown();
        this.size = cleave.size;
        this.damage = cleave.damage;
        this.hitInterval = cleave.hitInterval;
        this.timeSinceLastHit = cleave.timeSinceLastHit;
        this.range = cleave.range;
    }

    @Override
    public void use(double accumulateDeltaTime) {
        if(timeSinceUse >= this.getCooldown()) {
            timeSinceUse =0;
            if(!gameManager.getUsingWeaponList().contains(this))gameManager.getUsingWeaponList().add(this);
        }
    }

    @Override
    public void update(double accumulateDeltaTime) {
        timeSinceLastHit += accumulateDeltaTime;
        haveTarget = false;
        if( timeSinceLastHit >=hitInterval) {
            timeSinceLastHit = 0;
            Enemy enemy = gameManager.getClosestTarget();
            Character character = gameManager.getCharacter();
                if (((enemy.getMapX() - character.getMapX()) *
                        (enemy.getMapX() - character.getMapX()) +
                        ((enemy.getMapY() - character.getMapY()) *
                                (enemy.getMapY() - character.getMapY()))) < range * range) {
                    //this.setMapX(enemy.getMapX());
                    //this.setMapY(enemy.getMapY());
                    enemy.takeDamage(damage, 0.02, 0, Color.BLACK);
                    VFXManager.spawnSlash(enemy.getMapX(), enemy.getMapY(), size,true);
                    haveTarget = true;
                }

        }
    }

    @Override
    public void render(GraphicsContext gc, double deltaTime) {
/*
        if(haveTarget) {
            gc.save();

            gc.translate(gameManager.getScreenX(this.getMapX()), gameManager.getScreenY(this.getMapY()));
            gc.rotate(360 * Math.random());
            gc.drawImage(sprite, -size / 2.0, -size / 2.0, size, size);
            gc.restore();

            gc.setGlobalAlpha(1.0);
        }*/
    }

    @Override
    public boolean isExpired() {
        return false;
    }

    @Override
    public void upgrade(){
        this.setLevel(Integer.parseInt(getLevel())+1);
        damage += 8;
        hitInterval-=0.01;
        range += 10;
    }

    @Override
    public GameObject copy() {
        return new Cleave(this);
    }
}
