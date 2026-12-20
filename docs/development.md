# 🛠️ คู่มือนักพัฒนา

โครงสร้างโค้ด สถาปัตยกรรม วิธีเพิ่มฟีเจอร์ และข้อตกลงการเขียนโค้ด

---

## 🗂️ โครงสร้างโปรเจกต์

### DungeonHome (Maven)

```
DungeonHome/src/main/java/dev/dungeonstudio/dungeonhome/
├── DungeonHome.java            ← จุดเริ่มต้น (onEnable / onDisable)
├── command/                    ← /home, /sethome, /delhome, /renamehome, /homes, /dungeonhome
│   └── DungeonHomeTabCompleter
├── manager/                    ← HomeManager, TeleportManager, MessageManager,
│                                  SafetyManager, WorldManager, MenuManager, GroupManager,
│                                  SoundManager, CommandCostManager, ConfirmManager,
│                                  DamageImmunityManager, HomeStorage, UpdateChecker
├── gui/                        ← Dialog GUI (HomesGUI, ManageHomeGUI, ...)
├── chestgui/                   ← Chest GUI และ listener ของมัน
├── hook/                       ← WorldGuardHook, VaultHook, PlaceholderHook, DungeonHomeFlag
├── listener/                   ← GUIListener, TeleportListener
├── model/                      ← Home
└── util/                       ← Banner, HomeDisplay, SpriteResolver
```

### DungeonTPA / DungeonRTP / DungeonPay (Gradle)

ทั้งสามตัวใช้โครงสร้างเดียวกัน:

```
<Project>/src/main/java/dev/dungeonstudio/<project>/
├── <Project>Plugin.java        ← จุดเริ่มต้น
├── command/                    ← <X>Command, CommandRegistry, CommandSupport
├── config/                     ← PluginSettings, MessageService (+ WorldSetting สำหรับ RTP)
├── dialog/                     ← <X>Dialogs (สร้าง/เปิด Dialog)
├── listener/                   ← PlayerListener
├── request/ (TPA)              ← RequestService, TeleportRequest, TpaType
├── rtp/ (RTP)                  ← RtpService, RtpSession
├── economy/ (Pay)              ← EconomyService
├── teleport/ (TPA)             ← TpaTeleportService
└── util/                       ← Banner, Schedulers, Text, Money/Numbers
```

---

## 🏛️ สถาปัตยกรรม

### หลักการที่ใช้ร่วมกัน

1. **`PluginSettings`** โหลด `config.yml` ครั้งเดียว แล้วเก็บเป็นฟิลด์ typed — โค้ดอื่นไม่เรียก `getConfig()` ตรง ๆ
2. **`MessageService`** โหลด `messages_<lang>.yml` และมี method `send(player, key, placeholders)` — อย่า hardcode ข้อความในโค้ด
3. **`Schedulers`** ช่วยเลือก scheduler ที่ถูกต้อง — **สำคัญมากสำหรับ Folia** ห้ามเรียก `Bukkit.getScheduler()` ตรง ๆ
4. **`CommandRegistry`** ลงทะเบียนคำสั่งตอน runtime ผ่าน `CommandMap` (fallback prefix = ชื่อปลั๊กอิน)
5. **Dialog** เป็น stateless — สร้างใหม่ทุกครั้งที่เปิด เก็บ state ชั่วคราวใน service/session
6. **`Banner`** พิมพ์ ASCII logo ตอนเปิดปลั๊กอินใน console

### ลำดับการทำงานตอนเปิดปลั๊กอิน

```
onEnable()
 ├─ saveDefaultConfig()
 ├─ PluginSettings.load()
 ├─ MessageService.load(language)
 ├─ สร้าง manager / service
 ├─ ลงทะเบียน listener
 ├─ ลงทะเบียนคำสั่ง
 └─ พิมพ์ Banner
```

### ตัวอย่างการไหลของคำสั่ง (TPA)

```
/tpa <player>
 → TpaCommand.onCommand()
 → TpaDialogs.openTypePicker()
 → RequestService.create()
 → TpaTeleportService.execute()  (ผ่าน Schedulers)
```

---

## 🆕 วิธีเพิ่มฟีเจอร์

### 1. เพิ่มค่า config

`config.yml`
```yaml
my-feature:
  enabled: true
  seconds: 30
```

`PluginSettings.java`
```java
private final boolean myFeatureEnabled;
private final int myFeatureSeconds;
// อ่านใน constructor:
this.myFeatureEnabled = config.getBoolean("my-feature.enabled", true);
this.myFeatureSeconds = Math.max(0, config.getInt("my-feature.seconds", 30));
// เพิ่ม getter:
public boolean myFeatureEnabled() { return myFeatureEnabled; }
public int myFeatureSeconds() { return myFeatureSeconds; }
```

### 2. เพิ่มข้อความ

เพิ่ม key ใน `messages_en.yml` และ `messages_th.yml` แล้วเรียก:
```java
messages.send(player, "my-feature.done", Map.of("seconds", String.valueOf(seconds)));
```

### 3. เพิ่มคำสั่ง

1. สร้างคลาส implements `CommandExecutor, TabCompleter` ในโฟลเดอร์ `command/`
2. ลงทะเบียนใน `CommandRegistry` หรือ `plugin.yml`
3. เพิ่ม `if (!player.hasPermission("..."))` และเช็ก `CommandSupport.requirePlayer(...)`
4. เพิ่มสิทธิ์ใน `plugin.yml` ถ้าปลั๊กอินใช้

### 4. เพิ่มโลก RTP

ไม่ต้องแก้โค้ด — เพิ่มใน `worlds:` ของ `config.yml` และสร้างสิทธิ์ตามชื่อ key
ถ้าจะเพิ่มชนิดข้อมูลในโลก ให้แก้ `WorldSetting.java` และอ่านค่าใน `PluginSettings`

### 5. เพิ่มปุ่ม Dialog

แก้ไฟล์ `gui/dialog.yml` (DungeonHome) หรือ `messages_*.yml` (TPA/RTP/Pay) แล้วเพิ่ม handler ในคลาส Dialog นั้น

---

## ⚠️ ข้อควรระวัง

- **Folia**: ใช้ `Schedulers.run(player, ...)` / `Schedulers.runAsync(...)` เท่านั้น อย่าใช้ `Bukkit.getScheduler()`
- **Thread safety**: state ของผู้เล่น (คำขอ, session) ต้องเก็บใน map ที่ปลอดภัย และล้างเมื่อผู้เล่นออก (`PlayerQuitEvent`)
- **อย่าเก็บ object `Player`** ระยะยาว ให้เก็บ `UUID` แล้วดึงใหม่ตอนใช้
- **ปิด resource ใน `onDisable()`**: ยกเลิก task ทั้งหมด, บันทึกข้อมูล, ยกเลิกคำสั่ง (`unregisterAll`)
- **ห้ามแก้ `data/homes.yml`** ในโค้ดของ DungeonHome — ใช้ `HomeManager` / `HomeStorage`
- **MiniMessage** ต้องใช้ `Text` / `MessageService` เพื่อ serialize และ escape ให้ถูกต้อง

---

## 🧹 แนวทางการเขียนโค้ด

- ตั้งชื่อคลาสเป็น PascalCase, method เป็น camelCase, ค่าคงที่เป็น UPPER_SNAKE
- หนึ่งคลาสมีหน้าที่เดียว — อย่ารวม manager หลายอย่างในคลาสเดียว
- คอมเมนต์เฉพาะส่วนที่ไม่อ่านแล้วเข้าใจยาก
- ข้อความทั้งหมดต้องมาจากไฟล์ข้อความ ไม่ฝังในโค้ด
- ทุกฟีเจอร์ใหม่ต้องมีค่า config ให้ปิด/เปิดได้ถ้าเกี่ยว
- อัปเดต `docs/` เมื่อเปลี่ยนวิธีใช้หรือค่า config

---

## 🐞 การ debug

1. เปิด `debug: true` ใน `config.yml` ของปลั๊กอินนั้น
2. ดู console ว่ามี error ระหว่างทำคำสั่งไหม
3. ถ้าเป็น GUI ให้ลองสลับ `gui.type` เป็น `CHEST` เพื่อดูว่าเป็นปัญหาเฉพาะ Dialog หรือไม่
4. ลอง build ใหม่แล้วรีสตาร์ทเพื่อตัดปัญหา jar เก่า

---

## 📤 การส่งงาน (Pull Request)

1. แก้โค้ด + ทดสอบบนเซิร์ฟเวอร์ Paper/Folia
2. รัน build ให้ผ่าน (`mvn clean package` หรือ `gradle build`)
3. อย่า commit ไฟล์ `build/`, `target/`, `.jar` ที่ไม่จำเป็น
4. อัปเดต `docs/` ถ้าเปลี่ยนพฤติกรรม
5. ระบุใน PR ว่าทดสอบอะไรแล้วและอะไรยังไม่ได้ทดสอบ

---

## 💬 ติดต่อ

- Discord: https://discord.gg/ZzCWn9eHPd
- เว็บไซต์: https://dungeonstudio.dev
