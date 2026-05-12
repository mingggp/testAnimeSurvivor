module application {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.media;

    opens application to javafx.fxml;

    exports application;
    exports core;
    exports entity;
    exports entity.character;
    exports entity.enemy;
    exports entity.weapon;
    exports entity.weapon.evolvedWeapon;
    exports entity.accessory;
    exports entity.item;
    exports entity.item.craftable;
    exports entity.misc;
    exports entity.map;
    exports gui;
    exports gui.gameLayout;
    exports inferface;
    exports inferface.itemInterface;
    exports inferface.weaponInterface;
    exports utils;
    exports vfx;
    exports tile;
}