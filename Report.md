# Anime Survivor — Project Report

**วิชา:** Programming Methodology (CP Project 2025-2)
**โปรเจกต์:** Anime Survivor (Vampire Survivors-style Roguelite)
**ภาษา / Framework:** Java 21, JavaFX 24.0.2, JUnit 5.10.0, Gradle

---

## สารบัญ

1. [ภาพรวมโปรแกรม](#1-ภาพรวมโปรแกรม)
2. [วิธีใช้งานโปรแกรม (คู่มือผู้ใช้)](#2-วิธีใช้งานโปรแกรม-คู่มือผู้ใช้)
3. [การออกแบบโดยรวม (Overall Design)](#3-การออกแบบโดยรวม-overall-design)
4. [UML Diagram](#4-uml-diagram)
5. [Inheritance](#5-inheritance)
6. [Interface](#6-interface)
7. [Polymorphism](#7-polymorphism)
8. [Access Modifier](#8-access-modifier)
9. [Coding Style](#9-coding-style)
10. [JUnit Testing](#10-junit-testing)
11. [ความสมบูรณ์และความสวยงามของเกม](#11-ความสมบูรณ์และความสวยงามของเกม)
12. [ความยากในการพัฒนา](#12-ความยากในการพัฒนา)
13. [JavaDoc](#13-javadoc)

---

## 1. ภาพรวมโปรแกรม

**Anime Survivor** เป็นเกม Roguelite แนว Vampire Survivors ที่พัฒนาด้วย Java + JavaFX โดยผู้เล่นควบคุมตัวละครจากอนิเมะ (Gojo / Sukuna) เพื่อต่อสู้กับศัตรูที่หลั่งไหลเข้ามาไม่หยุด เก็บ Experience Orb เพื่อ Level Up อัปเกรดอาวุธ และพยายามอยู่รอดให้นานที่สุด

**ฟีเจอร์หลัก:**
- ระบบ Top-Down Shooter/Survivor พร้อม Game Loop ด้วย JavaFX `AnimationTimer`
- อาวุธ 7 ชนิด (+ 4 รูปแบบ Evolved) แต่ละชนิดมี Mechanics ไม่เหมือนกัน
- ระบบ Item / Accessory / Backpack 6×6 ช่อง
- ระบบ Evolution: อาวุธ + Accessory ที่ถูกต้อง → Evolved Weapon
- ระบบ Crafting: MalevolentKitchen (Shrine AOE สุดโหด)
- VFX: Damage Text, Slash Effect, Ground Effect, Skill Popup
- BGM: `aonosumika.mp3` ผ่าน `SoundManager`
- Tilemap-based World พร้อม Collision Detection
- หลาย Scene: Menu → Character Select → Playing → Level Up → Chest → Death

---

## 2. วิธีใช้งานโปรแกรม (คู่มือผู้ใช้)

### 2.1 การรันโปรแกรม

**วิธีที่ 1 — รัน JAR:**
```
# สร้าง folder ใหม่ แล้วนำ jar ไปไว้ข้างใน
mkdir AnimeSurvivorGame
cp AnimeSurvivor.jar AnimeSurvivorGame/
cd AnimeSurvivorGame
java -jar AnimeSurvivor.jar
```

**วิธีที่ 2 — Build & Run ด้วย Gradle:**
```
cd cp-project-2025-2-anime-survivor-feature
./gradlew run
```

**วิธีที่ 3 — Build JAR:**
```
./gradlew jlink
```

### 2.2 หน้า Main Menu

```
┌──────────────────────────────────┐
│         ANIME SURVIVOR           │
│                                  │
│         [  PLAY  ]               │
│         [ COLLECTION ]           │
│         [ ACHIEVEMENT ]          │
│         [ SETTINGS ]             │
│         [  QUIT  ]               │
└──────────────────────────────────┘
```

| ปุ่ม | คำอธิบาย |
|------|----------|
| PLAY | ไปหน้าเลือกตัวละคร |
| COLLECTION | ดู Item/Weapon ที่เคยเก็บได้ |
| ACHIEVEMENT | ดูความสำเร็จในเกม |
| SETTINGS | ปรับ Volume BGM |
| QUIT | ออกจากโปรแกรม |

### 2.3 หน้าเลือกตัวละคร (Character Select)

- คลิกการ์ด **Gojo** หรือ **Sukuna** เพื่อเลือก
- กด **Back** เพื่อกลับเมนู

### 2.4 การควบคุมในเกม

| ปุ่ม | การกระทำ |
|------|----------|
| `W` | เดินขึ้น |
| `A` | เดินซ้าย |
| `S` | เดินลง |
| `D` | เดินขวา |
| `W+A` / `W+D` / ฯลฯ | เดินทแยง (Normalized) |
| `E` | เปิด/ปิด Backpack |
| `Tab` | เปิด/ปิด Stat Panel |
| `Esc` | เปิดเมนูออกจากเกม |
| คลิก Item ใน Backpack | ใช้ Item (Usable) |

### 2.5 UI ในหน้าเกม

```
┌─────────────────────────────────────────────────────────────────────────┐
│  [TopPanel: เวลา 00:00]                                                  │
│                                                                          │
│  [StatPanel]          ─── World ───         [BackpackPanel 6×6]          │
│  HP: ████░░          (Tile-based Map)        ┌──┬──┬──┬──┬──┬──┐        │
│  Speed: 192                                  │  │  │  │  │  │  │        │
│  Damage:                                     ├──┼──┼──┼──┼──┼──┤        │
│  Magnet: 96                                  │  │  │  │  │  │  │        │
│                                              └──┴──┴──┴──┴──┴──┘        │
│                                                                          │
│  [WeaponAndAccessoryPanel]          [LevelPanel: EXP ████░░░]           │
│  Weapon[1..6]  Accessory[1..6]                                           │
└─────────────────────────────────────────────────────────────────────────┘
```

### 2.6 ระบบ Level Up

เมื่อ EXP เต็ม จะขึ้นหน้าต่าง **Level Up** ให้เลือก 1 ใน 3 ตัวเลือก:
- อัปเกรดอาวุธ (เพิ่ม Damage / ลด Cooldown / เพิ่มขนาด)
- อัปเกรด Accessory
- เพิ่ม Item ใหม่ในกระเป๋า

### 2.7 ระบบ Chest

ศัตรูที่ตายมีโอกาส 1% ทิ้ง Chest → เปิดได้รับ Item หรือ Weapon

### 2.8 ระบบ Backpack

- กดปุ่ม `E` เปิด Backpack
- คลิก Item ที่มี `Usable` interface เพื่อใช้งาน
- Item บาง slot จะ Cooldown หลังใช้

### 2.9 ระบบ Evolution

เมื่อ:
1. อาวุธ Reach Level Max (8)
2. มี Accessory คู่กันครบ

อาวุธจะ Evolve เป็นรูปแบบแรงขึ้น:

| อาวุธ | Accessory | Evolved Form |
|-------|-----------|-------------|
| Dismantle | SukunaArm | Maximum Dismantle |
| Infinity | SixEye | Maximum Output Infinity |
| Standard | KeyPad | Lazer |

### 2.10 ระบบ Crafting (MalevolentKitchen)

เงื่อนไข:
- MaximumDismantle Max Level
- Cleave Max Level
- SukunaFinger × 20 ในกระเป๋า

ผล: วางศาลเจ้า (Shrine) ขนาด 1920×1080 ที่ Deal damage = 100% maxHP ของศัตรูทุก 0.25 วินาที นาน 30 วินาที

### 2.11 การ Game Over

เมื่อ HP = 0 → หน้าจอ Death แสดงขึ้น

**ยกเว้น** ถ้ามี SubaruShirt ใน Backpack → ฟื้นขึ้นมาอัตโนมัติด้วย HP เต็ม (ใช้ได้ 1 ครั้ง)

---

## 3. การออกแบบโดยรวม (Overall Design)

### 3.1 Architecture Overview

โปรแกรมแบ่งเป็น Layer ดังนี้:

```
┌──────────────────────────────────────────────────────────┐
│                   Application Layer                       │
│              Launcher → Main (JavaFX App)                 │
└──────────────────────┬───────────────────────────────────┘
                       │
┌──────────────────────▼───────────────────────────────────┐
│                  GUI / Canvas Layer                       │
│  MenuCanvas  GameCanvas  CharacterMenuCanvas  ...         │
│              SceneManager (Singleton)                     │
└──────────────────────┬───────────────────────────────────┘
                       │
┌──────────────────────▼───────────────────────────────────┐
│                    Core Layer                             │
│   GameManager (Game Loop)  GameState (Enum)               │
│   EnemySpawner                                            │
└──────────────────────┬───────────────────────────────────┘
                       │
┌──────────────────────▼───────────────────────────────────┐
│                   Entity Layer                            │
│  Entity (abstract)                                        │
│  ├── Character                                            │
│  ├── Enemy                                                │
│  ├── Weapon (abstract) → [Cleave, Dismantle, Infinity...] │
│  │                    └── evolvedWeapon/                  │
│  ├── Accessory (abstract) → [SukunaArm, SixEye, KeyPad…] │
│  ├── Item (abstract) → [Soda, Harvest, SubaruShirt…]     │
│  │                  └── craftable/MalevolentKitchen       │
│  └── misc/ → ExpOrb, Chest                               │
└──────────────────────┬───────────────────────────────────┘
                       │
┌──────────────────────▼───────────────────────────────────┐
│               Utility & Support Layer                     │
│  InputManager  CollisionChecker  SoundManager             │
│  SpriteManager  VFXManager  TileManager                   │
└──────────────────────────────────────────────────────────┘
```

### 3.2 Game Loop

GameManager ใช้ JavaFX `AnimationTimer` เป็น Game Loop โดยเรียก `update(deltaTime)` ทุก Frame:

```
AnimationTimer.handle(now)
  └── deltaTime = (now - lastTime) / 1_000_000_000.0
  └── GameManager.update(deltaTime)
        ├── 1. EnemySpawner.spawn()
        ├── 2. Character.update() (input, move, collision)
        ├── 3. Enemy.update() × N (AI, collision, knockback)
        ├── 4. Weapon.update() × M (attack, cooldown)
        ├── 5. Item/Accessory.update()
        ├── 6. ExpOrb pickup detection
        ├── 7. Enemy-Character collision (Sweep & Prune)
        ├── 8. VFXManager.update()
        └── 9. Level-up check → GameState change
```

### 3.3 Design Patterns ที่ใช้

| Pattern | ตำแหน่งในโค้ด | เหตุผล |
|---------|--------------|--------|
| **Singleton** | `SoundManager`, `SceneManager` (static) | Resource เดียวทั้งโปรแกรม |
| **Template Method** | `Weapon`, `Item`, `Accessory` (abstract + override) | กำหนดโครงสร้างใน abstract class ให้ subclass implement |
| **Strategy** | `Updatable.update()`, `Renderable.render()` | เปลี่ยนพฤติกรรมอาวุธ/item โดยไม่เปลี่ยน caller |
| **Prototype/Clone** | `GameObject.copy()` | Clone entity สำหรับ Level-up choice |
| **Enum State Machine** | `GameState` | ควบคุม flow ของเกม |
| **Marker Interface** | `Unique`, `Material`, `RenderBehind` | ติด label ให้ object โดยไม่เพิ่ม method |
| **Sweep & Prune** | GameManager (enemy collision) | Optimize collision detection |

### 3.4 Package Structure

```
src/main/java/
├── application/     — Entry point (Launcher, Main)
├── core/            — Game loop, state machine, spawner
├── entity/          — Domain objects ทั้งหมด
│   ├── character/
│   ├── enemy/
│   ├── weapon/
│   │   └── evolvedWeapon/
│   ├── accessory/
│   ├── item/
│   │   └── craftable/
│   ├── misc/
│   └── map/
├── gui/             — JavaFX Canvas / Panel
│   └── gameLayout/
├── inferface/       — Interfaces ทั้งหมด
│   ├── itemInterface/
│   └── weaponInterface/
├── utils/           — Utility classes
├── vfx/             — Visual effects
└── tile/            — Tilemap system
```

---

## 4. UML Diagram

### 4.1 Class Hierarchy (Inheritance Tree)

```
                         ┌─────────────┐
                         │  <<abstract>>│
                         │   Entity    │
                         │─────────────│
                         │#name: String│
                         │#mapX: double│
                         │#mapY: double│
                         │+copy()      │ ◄── implements GameObject
                         └──────┬──────┘
              ┌─────────────────┼──────────────────────┐
    ┌─────────▼──────┐   ┌──────▼──────┐   ┌──────────▼──────────┐
    │   Character    │   │    Enemy    │   │  <<abstract>> Weapon  │
    │────────────────│   │─────────────│   │──────────────────────│
    │-currentHP      │   │-currentHP   │   │#level: int            │
    │-maxHP          │   │-speed       │   │#cooldown: double      │
    │-speed          │   │-knockback   │   │+use()                 │
    │-magnetRadius   │   │+update()    │   │+upgrade()             │
    │+takeDamage()   │   │+render()    │   │+update()  [abstract]  │
    │+heal()         │   └─────────────┘   │+render()  [abstract]  │
    │+isDead()       │                     └──────────┬────────────┘
    └────────────────┘           ┌────────────────────┤
                         ┌───────▼───┐  ┌────────▼──────┐  ┌─────▼─────┐  ...
                         │  Cleave   │  │  Dismantle    │  │ Infinity  │
                         │(Updatable,│  │(Evolvable)    │  │(Evolvable)│
                         │Renderable)│  └───────┬───────┘  └─────┬─────┘
                         └───────────┘          │                │
                                       ┌────────▼──────┐  ┌──────▼─────────────┐
                                       │MaximumDismantle│  │MaximumOutputInfinity│
                                       └───────────────┘  └─────────────────────┘

              ┌────────────────────────────────────────────────────────────┐
              │               <<abstract>> Item                            │
              │────────────────────────────────────────────────────────────│
              │   Soda        Harvest       SubaruShirt   SukunaFinger     │
              │ (Usable,     (Usable,       (Unique,      (Material,       │
              │  Droppable)   Updatable,     Droppable)    Droppable)      │
              │               Droppable)                                   │
              │                                                            │
              │   MalevolentKitchen (Craftable,Unique,Renderable,Updatable)│
              └────────────────────────────────────────────────────────────┘

              ┌──────────────────────────────────────────────┐
              │            <<abstract>> Accessory            │
              │──────────────────────────────────────────────│
              │  SukunaArm  SixEye  KeyPad  GojoGlasses ...  │
              └──────────────────────────────────────────────┘
```

### 4.2 Interface Hierarchy

```
             ┌─────────────┐     ┌────────────┐    ┌────────────┐
             │ GameObject  │     │ Renderable │    │ Updatable  │
             │─────────────│     │────────────│    │────────────│
             │+copy()      │     │+render()   │    │+update()   │
             └──────┬──────┘     └─────┬──────┘    │+isExpired()│
                    │                  │            └─────┬──────┘
             (Entity impl.)     (Weapon, Item impl.)  (Weapon, Item impl.)

  Item Interfaces:                 Weapon Interfaces:
  ┌──────────┐ ┌──────────┐       ┌──────────┐ ┌──────────────┐
  │ Usable   │ │Droppable │       │ Evolvable│ │  Unitable    │
  │──────────│ │──────────│       │──────────│ │──────────────│
  │+use(slot)│ │+update() │       │+isEvolv()│ │+isUnitable() │
  └──────────┘ │+render() │       │+Evolve() │ │+Unite()      │
               └──────────┘       └──────────┘ └──────────────┘
  ┌──────────┐ ┌──────────┐
  │ Material │ │  Unique  │       (marker interfaces — no methods)
  └──────────┘ └──────────┘
  ┌──────────┐
  │Craftable │
  │──────────│
  │+isCraft()│
  │+deduct() │
  └──────────┘
```

### 4.3 Core Layer Class Diagram

```
┌─────────────────────────────────────────────┐
│               GameManager                   │
│─────────────────────────────────────────────│
│-character: Character                         │
│-inGameEnemyList: ArrayList<Enemy>           │
│-inGameWeaponList: ArrayList<Weapon>         │
│-inGameItemList: ArrayList<Item>             │
│-inGameAccessoryList: ArrayList<Accessory>  │
│-spawner: EnemySpawner                       │
│-level: int                                  │
│-currentExperience: int                      │
│-gameTimer: double                           │
│─────────────────────────────────────────────│
│+update(deltaTime: double)                   │
│+render(gc: GraphicsContext)                 │
│+initializeGame(characterName: String)       │
│+generateChoice()                            │
│+applyUpgrade(index: int)                    │
└─────────────────────────────────────────────┘
         │uses                │uses
┌────────▼──────┐   ┌─────────▼────────┐
│ EnemySpawner  │   │   GameState      │
│───────────────│   │──────────────────│
│-spawnTimer    │   │ MAIN_MENU        │
│-spawnCooldown │   │ CHARACTER_MENU   │
│+spawn()       │   │ PLAYING          │
└───────────────┘   │ PAUSED           │
                    │ LEVEL_UP         │
                    │ CHEST            │
                    │ DEATH            │
                    │ STAGE_COMPLETE   │
                    └──────────────────┘
```

### 4.4 Sequence Diagram — Weapon Evolution

```
Player          GameManager         Weapon(Dismantle)    SukunaArm(Accessory)
  │                  │                     │                    │
  │  [Level Up]      │                     │                    │
  │─────────────────►│                     │                    │
  │                  │ isEvolvable()       │                    │
  │                  │────────────────────►│                    │
  │                  │ ◄── true ───────────│                    │
  │                  │ check Accessory list│                    │
  │                  │────────────────────────────────────────►│
  │                  │ ◄── SukunaArm found ────────────────────│
  │                  │ weapon.Evolve(idx)  │                    │
  │                  │────────────────────►│                    │
  │                  │ ◄── MaximumDismantle│                    │
  │                  │ replace in list     │                    │
```

---

## 5. Inheritance

### 5.1 โครงสร้าง Inheritance

โปรเจกต์นี้ใช้ Inheritance เพื่อสร้าง **Hierarchical class structure** ที่ลดการเขียนโค้ดซ้ำ (Code Reuse) และบังคับ contract ของ subclass

#### 5.1.1 Entity → Character / Enemy / Weapon / Item / Accessory

**`Entity.java`** (abstract) เป็น Base Class ที่เก็บ Property ร่วมของ Object ทุกชนิดในเกม:
- `name: String` — ชื่อ object
- `mapX, mapY: double` — ตำแหน่งบน World Map

**เหตุผลที่ใช้ Inheritance:**
ทุก Object ในเกม (ตัวละคร, ศัตรู, อาวุธ, ไอเทม) ล้วนมีชื่อและตำแหน่งในโลก แทนที่จะประกาศ field เหล่านี้ซ้ำในทุก class เราใส่ไว้ใน `Entity` แล้วให้ subclass extend — ลด duplication และรับประกันว่าทุก Object มี common state

```java
// Entity.java — Base class ทุกอย่างใน game world
public abstract class Entity implements GameObject {
    protected String name;
    protected double mapX;
    protected double mapY;
}

// Character.java — เพิ่ม HP, speed, และ player-specific logic
public class Character extends Entity {
    private double currentHP;
    private double maxHP;
    private double speed;
    // ...
}

// Enemy.java — เพิ่ม AI, knockback, stun
public class Enemy extends Entity {
    private double currentHP;
    private double speed;
    private double knockbackTimer;
    // ...
}
```

#### 5.1.2 Weapon Hierarchy (2 ชั้น)

```
Entity
  └── Weapon (abstract)         ← ประกาศ level, cooldown, use(), upgrade()
        ├── Cleave               ← Melee AOE เน้นตี
        ├── Dismantle            ← Homing Projectile
        ├── Infinity             ← Circle AOE รอบตัว
        ├── Standard             ← Bouncing Orbital
        └── evolvedWeapon/
              ├── MaximumDismantle   ← Dismantle ที่แรงขึ้น
              ├── MaximumOutputInfinity
              ├── MaximumCleave
              └── Lazer              ← Standard ที่ evolve
```

**เหตุผลที่ใช้ Inheritance ใน Weapon:**
- `Weapon` กำหนด contract ว่าทุกอาวุธต้อง `update()`, `render()`, `upgrade()`, `use()`, `copy()`
- แต่ละ subclass implement ต่างกัน เช่น `Cleave.update()` ตรวจ Enemy ในรัศมี 192px ส่วน `Infinity.update()` apply damage ต่อเนื่องในวงกลม
- `evolvedWeapon` extend `Weapon` (ไม่ extend weapon ปกติ) เพราะ Evolved Weapon คือ Object ใหม่ที่มี state ต่างออกไปทั้งหมด

#### 5.1.3 Item Hierarchy

```
Entity
  └── Item (abstract)
        ├── Soda          — Heals 1000 HP (Usable, Droppable)
        ├── Harvest       — ดูด ExpOrb radius ×1000 (Usable, Updatable, Droppable)
        ├── SubaruShirt   — ฟื้นชีพ (Unique, Droppable)
        ├── SukunaFinger  — วัตถุดิบ Craft (Material, Droppable)
        └── craftable/
              └── MalevolentKitchen  — Shrine AOE (Craftable, Unique, Renderable, Updatable)
```

**เหตุผล:** `Item` เก็บ common field (icon, rarity, stackSize) และ method stub ร่วมกัน แต่ละ item เพิ่ม effect เฉพาะตัว

#### 5.1.4 Accessory Hierarchy

```
Entity
  └── Accessory (abstract)  ← name, level, icon, upgrade()
        ├── SukunaArm     — Unlock Dismantle → MaximumDismantle
        ├── SixEye        — Unlock Infinity → MaximumOutputInfinity
        ├── KeyPad        — Unlock Standard → Lazer
        ├── GojoGlasses
        ├── Blindfold
        ├── SukunaCloak
        └── AcolyteHat
```

---

## 6. Interface

### 6.1 รายการ Interface ทั้งหมด

#### 6.1.1 Core Game Interfaces

| Interface | Method(s) | เหตุผลในการออกแบบ |
|-----------|-----------|-------------------|
| `GameObject` | `copy(): Object` | บังคับให้ทุก Entity clone ตัวเองได้ สำหรับใช้ใน Level-up choice generation |
| `Renderable` | `render(GraphicsContext gc, double dt)` | แยก Object ที่ต้องวาดออกจาก Object ที่ไม่ต้องวาด |
| `Updatable` | `update(double dt)`, `isExpired(): boolean` | แยก Object ที่มี state เปลี่ยนตาม frame ออกจากที่ static |

#### 6.1.2 Item Interfaces

| Interface | Method(s) | เหตุผล |
|-----------|-----------|--------|
| `Usable` | `use(int slot)` | Item ที่ใช้ได้ต้องมี use() — Soda, Harvest, MalevolentKitchen ใช้ต่างกัน |
| `Droppable` | `updateAsDroppedItem()`, `renderAsDroppedItem()`, hitbox | Item ที่ Drop จากศัตรูได้ต้องมี behavior เคลื่อนที่ไปหาผู้เล่น |
| `Unique` | (marker) | ป้องกัน Backpack มี item ประเภทนี้ >1 ชิ้น |
| `Material` | (marker) | ระบุว่า item นี้ใช้เป็นวัตถุดิบ Craft ได้ |
| `Craftable` | `isCraftable(): boolean`, `deductMaterial()` | Item ที่ Craft ได้ต้องตรวจสอบเงื่อนไขและหักวัตถุดิบ |

#### 6.1.3 Weapon Interfaces

| Interface | Method(s) | เหตุผล |
|-----------|-----------|--------|
| `Evolvable` | `isEvolvable(): boolean`, `Evolve(int idx): Weapon` | อาวุธที่ Evolve ได้ต้องบอกเงื่อนไขและคืน Evolved version |
| `Unitable` | `isUnitable(): boolean`, `Unite(int idx): Weapon` | อาวุธที่ Unite (รวมกัน) ได้ |

**เหตุผลหลักที่ใช้ Interface แทน Inheritance:**

1. **Multiple Inheritance Problem**: Java ไม่อนุญาต extend หลาย class แต่ implement หลาย interface ได้ เช่น `MalevolentKitchen extends Item implements Usable, Renderable, Updatable, Craftable, Unique` — ต้องการ behavior ทั้งหมดพร้อมกัน

2. **Decoupling**: `GameManager` ตรวจ `instanceof Evolvable` เพื่อรู้ว่าอาวุธนี้ Evolve ได้หรือไม่ โดยไม่ต้องรู้ว่าเป็น subclass ไหน

3. **Marker Interfaces**: `Unique`, `Material`, `RenderBehind` ไม่มี method แต่ใช้ tag object เพื่อให้ `instanceof` check ทำงานได้ เช่น ตรวจว่า Item ใน Backpack เป็น `Unique` หรือไม่ก่อน add

```java
// GameManager — ตัวอย่าง instanceof check ผ่าน interface
if (weapon instanceof Evolvable evolvable) {
    if (evolvable.isEvolvable()) {
        Weapon evolved = evolvable.Evolve(idx);
        inGameWeaponList.set(idx, evolved);
    }
}

// Backpack — ป้องกัน Unique item ซ้ำ
if (item instanceof Unique && hasUniqueItem(item.getClass())) {
    return; // ไม่เพิ่ม
}
```

---

## 7. Polymorphism

### 7.1 Runtime Polymorphism ผ่าน Method Overriding

#### 7.1.1 Weapon.update() — แต่ละอาวุธ update ต่างกัน

```java
// Weapon (abstract) — กำหนด signature
public abstract void update(double deltaTime);

// Cleave.update() — หา Enemy ใกล้ที่สุด ตีในรัศมี 192px
@Override
public void update(double deltaTime) {
    cooldownTimer -= deltaTime;
    if (cooldownTimer <= 0) {
        Enemy nearest = findNearestEnemy();
        if (nearest != null && distanceTo(nearest) <= range) {
            nearest.takeDamage(damage);
            VFXManager.spawnSlash(nearest.getMapX(), nearest.getMapY(), angle);
            cooldownTimer = cooldown;
        }
    }
}

// Dismantle.update() — เคลื่อน projectile ไปหา target
@Override
public void update(double deltaTime) {
    moveTowardTarget(deltaTime);
    checkHit();
    if (expired) { /* remove */ }
}

// Infinity.update() — apply damage AOE วนซ้ำ
@Override
public void update(double deltaTime) {
    hitTimer -= deltaTime;
    if (hitTimer <= 0) {
        for (Enemy e : GameManager.getEnemies()) {
            if (distanceTo(e) <= radius) e.takeDamage(damage);
        }
        hitTimer = hitInterval;
    }
}
```

**เหตุผล:** `GameManager` เรียก `weapon.update(dt)` แบบ polymorphic ไม่ต้องรู้ว่าเป็น Cleave หรือ Dismantle — แต่ละอาวุธจัดการตัวเองถูกต้อง

#### 7.1.2 Renderable.render() — แต่ละ VFX render ต่างกัน

```java
// DamageText.render() — วาดตัวเลขลอยขึ้น
@Override
public void render(GraphicsContext gc, double dt) {
    gc.setGlobalAlpha(lifespan / 0.7);
    gc.fillText(String.valueOf(amount), screenX, screenY);
}

// Slash.render() — วาดรูป slash หมุน
@Override
public void render(GraphicsContext gc, double dt) {
    gc.save();
    gc.rotate(angle);
    gc.drawImage(slashSprite, x, y, size, size);
    gc.restore();
}

// GroundEffect.render() — วาด overlay สี/รูป fade in-out
@Override
public void render(GraphicsContext gc, double dt) {
    double alpha = calculateAlpha();
    gc.setGlobalAlpha(alpha);
    if (image != null) gc.drawImage(image, x, y, w, h);
    else { gc.setFill(color); gc.fillRect(x, y, w, h); }
}
```

**GameCanvas loop:**
```java
for (Renderable effect : VFXManager.getEffects()) {
    effect.render(gc, deltaTime);  // Polymorphic — ไม่ if/else
}
```

#### 7.1.3 Droppable — Item เคลื่อนที่ไปหาผู้เล่นต่างกัน

```java
// Soda.updateAsDroppedItem() — เคลื่อนไปหาผู้เล่นถ้าอยู่ใน magnet radius
// Harvest.updateAsDroppedItem() — เหมือนกัน แต่มี special behavior
// SubaruShirt.updateAsDroppedItem() — เหมือนกัน

// GameManager ใช้ polymorphism:
for (Item item : droppedItems) {
    if (item instanceof Droppable d) {
        d.updateAsDroppedItem();  // แต่ละ item จัดการเอง
        d.renderAsDroppedItem(gc);
    }
}
```

#### 7.1.4 Usable.use() — Item ใช้แล้วได้ผลต่างกัน

```java
// Soda.use(slot) — heal 1000 HP
// Harvest.use(slot) — boost magnet 5 วินาที
// MalevolentKitchen.use(slot) — deploy Shrine

// BackpackPanel — click handler:
if (item instanceof Usable usable) {
    usable.use(slotIndex);  // Polymorphic
}
```

#### 7.1.5 GameObject.copy() — Clone แต่ละ type ต่างกัน

```java
// GameManager.generateChoice() สร้าง Level-up options:
List<GameObject> choices = new ArrayList<>();
for (Weapon w : allWeapons) {
    choices.add(w.copy());  // Polymorphic — แต่ละ weapon copy ตัวเอง
}
```

### 7.2 สรุป Polymorphism ในโปรเจกต์

| Interface/Method | ที่ใช้ | จำนวน implementations |
|-----------------|--------|----------------------|
| `Weapon.update()` | GameManager loop | 7+ |
| `Weapon.render()` | GameCanvas | 7+ |
| `Renderable.render()` | VFXManager | 5 |
| `Updatable.update()` | GameManager loop | หลาย classes |
| `Droppable.update/render` | GameManager | 4 |
| `Usable.use()` | BackpackPanel | 3 |
| `GameObject.copy()` | Choice generation | 15+ |
| `Evolvable.Evolve()` | GameManager | 3 |

---

## 8. Access Modifier

### 8.1 หลักการที่โปรเจกต์ใช้

โปรเจกต์ใช้ Access Modifier ตาม **Encapsulation Principle** — ซ่อน state ภายในไม่ให้ถูก modify โดยตรงจากภายนอก

### 8.2 `private` — ป้องกัน state สำคัญ

```java
// Character.java — HP เป็น private เสมอ
// ต้องใช้ takeDamage() / heal() เท่านั้น — มี logic i-frame และ cap
private double currentHP;
private double maxHP;
private double iFrameTimer;

public void takeDamage(double amount) {
    if (iFrameTimer > 0) return;      // i-frame ป้องกัน
    currentHP -= amount;
    iFrameTimer = 0.2;                // ป้องกัน 0.2 วินาที
}

public void heal(double amount) {
    currentHP = Math.min(currentHP + amount, maxHP);  // ไม่เกิน maxHP
}
```

**เหตุผล:** ถ้า `currentHP` เป็น `public` ใคร ๆ ก็ `character.currentHP -= 100` ได้โดยตรง ทำให้ i-frame, death check, heal cap ถูก bypass

```java
// GameManager.java — List ของ Enemy เป็น private
private ArrayList<Enemy> inGameEnemyList;
private ArrayList<Weapon> inGameWeaponList;

// เข้าถึงผ่าน getter ที่คืน unmodifiable view
public List<Enemy> getEnemies() {
    return Collections.unmodifiableList(inGameEnemyList);
}
```

**เหตุผล:** ป้องกัน external code modify list โดยตรง (เช่น remove enemy ระหว่าง update loop → ConcurrentModificationException)

### 8.3 `protected` — ให้ subclass เข้าถึงได้

```java
// Entity.java
protected String name;
protected double mapX;
protected double mapY;
```

**เหตุผล:** `Character`, `Enemy`, `Weapon` ฯลฯ ต้องใช้ `mapX/mapY` บ่อย — `protected` ให้ subclass อ่าน/เขียนได้โดยตรง ไม่ต้อง getter ทุกครั้ง แต่ class นอก hierarchy ยังไม่สามารถ access ได้

```java
// Weapon.java (abstract)
protected int level;
protected double cooldown;
protected double damage;

// Cleave.java (subclass)
@Override
public void upgrade() {
    damage += 8;          // เข้าถึง protected field ของ parent ได้โดยตรง
    cooldown -= 0.01;
    range += 10;
}
```

### 8.4 `public` — API ที่ต้องการให้ใช้จากภายนอก

```java
// GameManager.java — public methods ที่ GUI ต้องเรียก
public void update(double deltaTime) { ... }
public void render(GraphicsContext gc) { ... }
public void initializeGame(String characterName) { ... }
public void applyUpgrade(int index) { ... }
public Character getCharacter() { return character; }
```

### 8.5 สรุปตาราง

| Modifier | ตัวอย่าง | เหตุผล |
|----------|---------|--------|
| `private` | `Character.currentHP`, `GameManager.inGameEnemyList` | ป้องกัน direct mutation, บังคับใช้ validated method |
| `protected` | `Entity.mapX/mapY`, `Weapon.damage/level` | ให้ subclass access ได้ ป้องกัน external |
| `public` | `GameManager.update()`, `Character.takeDamage()` | API ที่ GUI/core ต้องเรียก |
| `public final` | constants | ค่าคงที่ไม่เปลี่ยน |

---

## 9. Coding Style

### 9.1 Naming Convention

โปรเจกต์ทำตาม **Java Naming Convention** อย่างสม่ำเสมอ:

| ประเภท | Convention | ตัวอย่าง |
|--------|-----------|---------|
| Class | `PascalCase` | `GameManager`, `EnemySpawner`, `MaximumDismantle` |
| Interface | `PascalCase` | `Renderable`, `Updatable`, `Evolvable` |
| Method | `camelCase` | `takeDamage()`, `isEvolvable()`, `updateAsDroppedItem()` |
| Variable | `camelCase` | `currentHP`, `cooldownTimer`, `inGameEnemyList` |
| Constant | `UPPER_SNAKE_CASE` | `GameState.MAIN_MENU`, `LEVEL_UP` |
| Package | `lowercase` | `entity`, `gui`, `utils`, `vfx` |

### 9.2 ตัวอย่างชื่อที่อ่านแล้วเข้าใจทันที

```java
// ชื่อ method สื่อความหมายชัดเจน
character.takeDamage(30.0);       // รับดาเมจ 30
weapon.isEvolvable();              // อาวุธ evolve ได้ไหม?
item.updateAsDroppedItem();        // update item ที่ drop บนพื้น
spawner.spawn(deltaTime);          // spawn ศัตรู

// ชื่อ variable ชัดเจน
double iFrameTimer;                // Timer สำหรับ invincibility frame
ArrayList<Enemy> inGameEnemyList;  // List ของ enemy ที่อยู่ในเกม
double magnetRadius;               // รัศมีดูด item
```

### 9.3 Code Organization

- แต่ละ class อยู่ใน package ที่สื่อความหมาย
- Interface แยก package `inferface/` (สะกดผิดจาก `interface` ซึ่งเป็น reserved keyword)
- Sub-package แยกตามหน้าที่: `weaponInterface/`, `itemInterface/`

---

## 10. JUnit Testing

### 10.1 Test Coverage

โปรเจกต์มี JUnit 5 test ใน 5 ไฟล์ครอบคลุม class สำคัญ:

| Test File | Class ที่ทดสอบ | จำนวน Test Case |
|-----------|---------------|-----------------|
| `CharacterTest.java` | `Character` | 4 |
| `EnemyTest.java` | `Enemy` | 3 |
| `ChestTest.java` | `Chest` | 2 |
| `ExpOrbTest.java` | `ExpOrb` | 2 |
| `InputManagerTest.java` | `InputManager` | 3 |

### 10.2 รายละเอียด Test Cases

#### CharacterTest.java

```java
@Test
void testInitialState()
```
**เหตุผล:** ตรวจว่า Character ถูก instantiate ด้วย HP เต็ม, speed ถูกต้อง ก่อนจะ test อื่น baseline ต้องถูกต้องก่อน

```java
@Test
void testReceiveDamageWithIFrame()
```
**เหตุผล:** I-Frame คือ mechanic สำคัญที่ป้องกันผู้เล่นรับดาเมจซ้ำทันที ต้อง test ว่า: รับดาเมจครั้งแรกได้, ครั้งที่ 2 ทันทียัง i-frame อยู่ HP ไม่ลด

```java
@Test
void testHealNotExceedMaxHP()
```
**เหตุผล:** heal() ต้องไม่ให้ HP เกิน maxHP — ถ้า Character HP = 90/100 แล้ว heal 50 ควรได้ 100 ไม่ใช่ 140

```java
@Test
void testIsDead()
```
**เหตุผล:** `isDead()` เป็น method ที่ GameManager ใช้ตรวจสอบ Game Over ต้อง return true เมื่อ HP <= 0 เท่านั้น

#### EnemyTest.java

```java
@Test
void testInitialState()
```
**เหตุผล:** ตรวจ state เริ่มต้น — maxHP, speed ถูกกำหนดตาม constructor

```java
@Test
void testTakeDamage()
```
**เหตุผล:** Enemy.takeDamage() ต้อง reduce HP อย่างถูกต้อง เป็น core mechanic ของระบบ combat

```java
@Test
void testMovementDirection()
```
**เหตุผล:** Enemy AI เคลื่อนที่ไปหา Character ต้องตรวจว่า direction vector ถูกต้อง (normalize แล้ว) — ถ้าผิด Enemy จะวิ่งผิดทิศ

#### ChestTest.java

```java
@Test
void testChestCreation()
```
**เหตุผล:** Chest ถูกสร้างที่ตำแหน่ง enemy ที่ตาย — ต้องตรวจ mapX/mapY ถูกต้อง

```java
@Test
void testHitboxInitialization()
```
**เหตุผล:** Hitbox ใช้ตรวจ collision กับผู้เล่น ถ้า hitbox ผิดผู้เล่นเปิด Chest ไม่ได้

#### ExpOrbTest.java

```java
@Test
void testInitialState()
```
**เหตุผล:** ตรวจ XP amount ถูกต้อง — ถ้าผิดระบบ leveling จะพัง

```java
@Test
void testOrbName()
```
**เหตุผล:** ตรวจ name เพื่อยืนยัน type identification ใช้งานได้

#### InputManagerTest.java

```java
@Test
void testAddKey()
```
**เหตุผล:** ตรวจว่า key ที่กดถูก register เข้า set — Character movement ขึ้นอยู่กับ test นี้

```java
@Test
void testRemoveKey()
```
**เหตุผล:** ตรวจว่า key ที่ปล่อยถูก remove — ถ้าผิด Character จะเดินต่อเนื่องแม้ปล่อยปุ่ม

```java
@Test
void testMultipleKeys()
```
**เหตุผล:** Diagonal movement ต้องการกด 2 ปุ่มพร้อมกัน ต้อง test ว่า HashSet รองรับ multiple keys

### 10.3 Test Infrastructure

```java
// JavaFXInitializer.java — utility สำหรับ init JavaFX ใน unit test
// ใช้กับ CharacterTest, EnemyTest ที่ต้องการ JavaFX runtime
@BeforeAll
static void initJavaFX() {
    JavaFXInitializer.initialize();
}
```

---

## 11. ความสมบูรณ์และความสวยงามของเกม

### 11.1 ภาพ (Graphics)

โปรเจกต์มี Sprite/Image ครบถ้วน:

| หมวดหมู่ | Assets |
|---------|--------|
| **ตัวละคร** | gojo.png, sukuna.png (sprite sheet), gojoIcon.png, sukunaIcon.png |
| **ศัตรู** | slime.png, FingerBearer.png |
| **อาวุธ** | dismantle.png, infinity.png, blackSlash.png, whiteSlash.png, mania.png/mania2/mania3 (Lazer sprite), maximumDismantle.png, maximumInfinity.png |
| **ไอเทม** | harvest.png, soda.png, subaruShirt.png, sukunaFinger.png, malevolentKitchen.png, chest.png |
| **Accessory** | sukunaArm.png, sixeye.png, keypad.png, gojoglass.png, ... |
| **VFX** | slash1/2/3.png |
| **Tilemap** | grass.png, dirt.png |
| **UI** | menuBG.jpeg, STAGECOMPLETE.png, shrine.png, shrineSign.png |
| **ExpOrb** | redorb.png, greenorb.png, blueorb.png, yelloworb.png |

### 11.2 เสียง (Sound)

- **BGM:** `aonosumika.mp3` — เพลงจากอนิเมะ Jujutsu Kaisen
- **SoundManager:** Singleton pattern, รองรับ volume control, play/pause/resume

### 11.3 UI Components ในเกม (> 10 components)

1. `TopPanel` — Game Timer
2. `LevelPanel` — EXP Bar
3. `StatPanel` — Character Stats
4. `BackpackPanel` — Inventory Grid 6×6
5. `WeaponAndAccessoryPanel` — Equipment display
6. `ItemSquare` — Individual inventory cell
7. `LevelUpChoice` — Level-up selection popup
8. `ChestChoice` — Chest reward popup
9. `QuitGamePanel` — Pause/Death menu
10. `MenuCanvas` — Main menu
11. `CharacterMenuCanvas` — Character select
12. `SettingCanvas` — Volume setting
13. `UpgradeMenuCanvas` — Upgrade screen
14. `AchievementCanvas` — Achievement screen
15. `CollectionCanvas` — Collection screen

---

## 12. ความยากในการพัฒนา

เกมนี้มีความซับซ้อนเทียบได้กับ **Battle City / Paint** เพราะ:

1. **Real-time Game Loop** ด้วย `AnimationTimer` + deltaTime calculation
2. **Collision Detection System** — Tile-based + Entity-Entity (Sweep & Prune)
3. **Complex Entity Hierarchy** — 3+ ชั้น inheritance, 15+ interface implementations
4. **Weapon Evolution System** — ตรวจเงื่อนไข Accessory + Level, replace weapon dynamically
5. **Crafting System** — ตรวจ prerequisites หลายชั้น, consume materials
6. **VFX System** — Damage text floating, Slash animation, Ground overlay fade
7. **Tilemap Rendering** — scroll ตาม camera position (mapX/mapY offset)
8. **Dynamic Enemy Spawning** — spawn rate scale ตาม level
9. **Backpack System** — item stacking, unique check, drag-and-drop
10. **Multi-Scene Management** — transition ระหว่าง 7 GameState

---

## 13. JavaDoc

JavaDoc สำหรับทุก class และ method หลักสามารถ generate ได้ด้วย:

```bash
cd cp-project-2025-2-anime-survivor-feature
./gradlew javadoc
# Output: build/docs/javadoc/index.html
```

### Key Classes Documentation Summary

#### `GameManager`
จัดการ Game Loop กลาง อัปเดตและ render entity ทั้งหมด ควบคุม state transition

#### `Entity` (abstract)
Base class ของ object ทุกชนิดในเกม มี `name`, `mapX`, `mapY` และ implement `GameObject`

#### `Weapon` (abstract)
Base class อาวุธ กำหนด `level`, `cooldown`, `damage` และ abstract methods `update()`, `render()`, `upgrade()`, `use()`, `copy()`

#### `Character`
ตัวละครผู้เล่น มีระบบ HP, i-frame, auto-heal, magnet radius สำหรับดูด ExpOrb

#### `Enemy`
ศัตรู AI เดินตามผู้เล่น มีระบบ knockback, stun, death drop

#### `VFXManager`
จัดการ Visual Effects ทั้งหมด: DamageText, Slash, GroundEffect, SkillPopUp

#### `SoundManager`
Singleton สำหรับเล่น BGM รองรับ volume control

#### `CollisionChecker`
Static utility ตรวจ tile collision ใช้กับ Character และ Enemy

#### `InputManager`
Singleton จัดการ keyboard input ผ่าน HashSet ของ active keys

#### `SceneManager`
Static utility จัดการ Scene switching และ update UI components

---

*รายงานนี้ครอบคลุมทุกหัวข้อใน Scoring Sheet:*
*การทำงานโดยรวม / JUnit / ความสมบูรณ์ / ความยาก / Inheritance / Interface / Polymorphism / Access Modifier / การออกแบบ / Coding Style / วิธีใช้งาน / UML*
