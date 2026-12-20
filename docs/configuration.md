# ⚙️ การตั้งค่าและการปรับแต่ง

อธิบายไฟล์ตั้งค่าทุกตัว วิธีแก้ข้อความ เปลี่ยน GUI และปรับพฤติกรรมของปลั๊กอิน

---

## 🏠 DungeonHome

### โครงสร้างโฟลเดอร์ข้อมูล

หลังเปิดเซิร์ฟเวอร์ครั้งแรก จะมีโฟลเดอร์ `plugins/DungeonHome/`:

```
plugins/DungeonHome/
├── config.yml            ← ค่าหลักทั้งหมด
├── gui/
│   ├── dialog.yml        ← หน้าตา Dialog GUI
│   └── chest.yml         ← หน้าตา Chest GUI
├── lang/<code>.yml       ← ไฟล์ภาษา (en_us, th_th, de_de, ...)
├── sprites/mapping.yml   ← แมปไอเทมกับ sprite
└── data/homes.yml        ← ข้อมูลบ้านของผู้เล่น (ห้ามแก้มือ)
```

### config.yml — หมวดที่สำคัญ

| หมวด | ค่า | อธิบาย |
|---|---|---|
| `language` | `en_us` | ภาษาเริ่มต้น (มีให้ 13 ภาษา: en_us, de_de, es_es, fa_ir, fr_fr, hi_in, it_it, ja_jp, ko_kr, pt_br, ru_ru, tr_tr, zh_cn) |
| `teleport.delay` | `5` | วินาทีก่อนวาป (0 = ไม่หน่วง) |
| `teleport.cooldown` | `15` | คูลดาวน์หลังวาป (0 = ปิด) |
| `teleport.cancel.on-move` / `move-distance` | `true` / `0.15` | ยกเลิกเมื่อผู้เล่นขยับเกินระยะ |
| `teleport.cancel.on-damage` | `true` | ยกเลิกเมื่อโดนดาเมจ |
| `teleport.cost` | `enabled: false`, `amount: 100` | ค่าวาป (ต้องมี Vault) |
| `teleport.sounds` | countdown / success | เสียงระหว่างนับถอยหลังและตอนวาป |
| `teleport.damage-immunity` | `enabled: true`, `duration: 3` | กันดาเมจหลังวาป |
| `unsafe-blocks` | LAVA, WATER, FIRE | บล็อกที่ถือว่าไม่ปลอดภัย |
| `unsafe-sethome.mode` | `DENY` | `ALLOW` / `CONFIRM` / `DENY` เมื่อตั้งบ้านในที่อันตราย |
| `unsafe-teleport.mode` | `DENY` | เช่นกัน แต่ตอนวาป |
| `unsafe.confirmation-time` | `10` | เวลายืนยัน (วินาที) |
| `home-limits.default` | `3` | จำนวนบ้านเริ่มต้น (0 = สร้างไม่ได้) |
| `home-limits.restrict-teleport` | `true` | ห้ามวาปไปบ้านที่เกินลิมิตปัจจุบัน |
| `home.overwrite.enabled` | `true` | ตั้งบ้านทับชื่อเดิมได้ |
| `home.name-filter` | `enabled`, `blocked-characters` | กรองอักขระต้องห้ามในชื่อบ้าน |
| `gui.type` | `DIALOG` | `DIALOG` / `CHEST` / `BOTH` / `NONE` |
| `world.blacklist` | `enabled`, `worlds` | ห้ามใช้ในโลกที่ระบุ |
| `command-costs` | delhome / sethome / renamehome | ค่าธรรมเนียมต่อคำสั่ง (Vault) |
| `hooks` | worldguard, vault, placeholderapi | เปิด/ปิดการเชื่อมปลั๊กอินอื่น |
| `update-checker` | enabled, notify-console, notify-ops | แจ้งเตือนเมื่อมีเวอร์ชันใหม่ |

### วิธีปรับแต่ง GUI

**Dialog GUI** — แก้ `gui/dialog.yml`
- เปลี่ยน `title`, `body.item`, `description`
- แก้ป้ายปุ่มใน `buttons:` เช่น `home.occupied.label`, `empty.label`
- ปรับ `layout`: `columns`, `default-visible`, `show-more-amounts`, `max-visible`
- แต่ละปุ่มมี `action`: `manage` / `teleport` / `nothing`

**Chest GUI** — แก้ `gui/chest.yml`
- แต่ละ step มี `size`, `home-slots`, `filler-slots`, `navigation`

รองรับการจัดรูปแบบข้อความ:
- สีเดิม `&0`–`&f`, hex `&#RRGGBB`
- **MiniMessage**: `<red>...</red>`, `<#RRGGBB>...`
- Placeholder: `%home%`, `%home_number%`, `%page%`, `%max_page%`

### วิธีแก้ข้อความ (lang)

1. คัดลอก `lang/en_us.yml` เป็น `lang/th_th.yml`
2. แปลข้อความทั้งหมด (ทุก key ต้องครบ)
3. ตั้ง `language: th_th` ใน `config.yml`
4. `/dungeonhome reload`

Placeholder ที่ใช้ได้: `%prefix%`, `%home%`, `%old%`, `%new%`, `%time%`, `%amount%`, `%player%`

### วิธีเพิ่มจำนวนบ้านให้ผู้เล่นกลุ่มหนึ่ง

ใช้สิทธิ์ `dungeonhome.limit.<number>` ผ่านปลั๊กอินสิทธิ์ (LuckPerms ฯลฯ):
```
/lp group vip permission set dungeonhome.limit.10 true
```

---

## 🧭 DungeonTPA

ไฟล์ใน `plugins/DungeonTPA/`: `config.yml`, `messages_en.yml`, `messages_th.yml`

| ค่า | ค่าเริ่มต้น | อธิบาย |
|---|---|---|
| `language` | `en` | `en` หรือ `th` |
| `request.timeout-seconds` | `60` | อายุคำขอ |
| `request.cooldown-seconds` | `10` | ระยะห่างระหว่างคำขอ (0 = ปิด) |
| `dialogs.players-per-page` | `9` | จำนวนการ์ดผู้เล่นต่อหน้า (3 คอลัมน์) |
| `teleport.allowed-worlds` | `[]` | รายชื่อโลกที่อนุญาต (ว่าง = ทุกโลก) |
| `debug` | `false` | เปิด log เพิ่ม |

แก้ข้อความ: แก้ `messages_<lang>.yml` (MiniMessage, Placeholder `<player>`, `<type>`, `<seconds>`, `<count>`, `<page>`, `<pages>`)

---

## 🎲 DungeonRTP

ไฟล์ใน `plugins/DungeonRTP/`: `config.yml`, `messages_en.yml`, `messages_th.yml`

| ค่า | อธิบาย |
|---|---|
| `language` | `en` / `th` |
| `rtp.warmup-seconds` | เวลารอก่อนเริ่มสุ่ม |
| `rtp.cancel-on-move` / `cancel-on-damage` | ยกเลิกระหว่างรอ |
| `rtp.max-attempts` | จำนวนครั้งที่ลองสุ่มเริ่มต้น |
| `rtp.default-min-y` / `default-max-y` | ขอบเขตแกน Y เมื่อโลกไม่ได้กำหนด |
| `dialogs.columns` | จำนวนคอลัมน์ใน Dialog (2 = 4 โลกเป็นตาราง 2x2) |
| `worlds.<key>` | นิยามโลกแต่ละโลก (ดูด้านล่าง) |

### การเพิ่ม/แก้โลกใน `worlds:`

```yaml
worlds:
  sky:
    enabled: true
    world: world_sky          # ชื่อโลกจริงในเซิร์ฟเวอร์
    display-name: "Sky World"
    description: "ลอยฟ้า"
    icon: END_STONE           # วัสดุที่ใช้เป็นไอคอน
    size: 10000               # ความกว้างสุ่ม (10,000 = รัศมี 5,000)
    permission: dungeonrtp.world.sky
    cooldown-seconds: 60
    max-attempts: 24
    min-y: 0
    max-y: 200
    center-x: 0
    center-z: 0
```

- `size` คือความกว้างเต็มของพื้นที่สุ่ม (ไม่ใช่รัศมี)
- อย่าลืมสร้างสิทธิ์ `dungeonrtp.world.<key>` ในปลั๊กอินสิทธิ์

---

## 💸 DungeonPay

ไฟล์ใน `plugins/DungeonPay/`: `config.yml`, `messages_en.yml`, `messages_th.yml`

| ค่า | ค่าเริ่มต้น | อธิบาย |
|---|---|---|
| `language` | `en` | `en` / `th` |
| `economy.confirm-threshold` | `10000` | ยอดนี้ขึ้นไปต้องยืนยันเพิ่ม |
| `economy.minimum-amount` | `1` | ยอดโอนต่ำสุด |
| `dialogs.players-per-page` | `9` | การ์ดผู้เล่นต่อหน้า (3 คอลัมน์) |
| `debug` | `false` | เปิด log เพิ่ม |

---

## 🔄 หลังแก้ไฟล์

- **DungeonHome**: `/dungeonhome reload`
- **TPA / RTP / Pay**: รีสตาร์ทเซิร์ฟเวอร์ (หรือตรวจว่ามีคำสั่ง reload ในตัว)
- ถ้าแก้ `plugin.yml` หรือโค้ด ต้อง build ใหม่และรีสตาร์ทเสมอ

---

## 🧪 ทดสอบการปรับแต่ง

1. แก้ค่าใน `config.yml`
2. เรียก reload
3. เข้าเกมทดสอบคำสั่งจริง
4. ดู console ว่าไม่มี error
5. ถ้ามี error ให้ย้อนค่ากลับเป็นค่าเดิมก่อน แล้วไล่ทีละบรรทัด
