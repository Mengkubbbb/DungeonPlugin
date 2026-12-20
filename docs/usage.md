# 🎮 วิธีใช้งาน

วิธีติดตั้ง คำสั่ง และสิทธิ์ของแต่ละปลั๊กอิน

---

## ⚙️ ความต้องการของเซิร์ฟเวอร์

- **Paper** หรือ **Folia** 1.21.x
- **Java 21** (DungeonHome ต้องใช้ **Java 25**)
- ปลั๊กอินเสริม (ไม่บังคับ): Vault, WorldGuard, PlaceholderAPI, ViaVersion
- **DungeonCore**: ต้องมีในเซิร์ฟเวอร์ เพราะ TPA / RTP / Pay ระบุ `depend: [DungeonCore]`

---

## 📥 การติดตั้ง (ทุกปลั๊กอิน)

1. Build หรือใช้ไฟล์ `.jar` ที่มีอยู่
2. วาง `.jar` ลงใน `plugins/` ของเซิร์ฟเวอร์
3. รีสตาร์ทเซิร์ฟเวอร์ (หรือ `/reload` ถ้าจำเป็น แต่แนะนำ restart)
4. แก้ไฟล์ config ใน `plugins/<ชื่อปลั๊กอิน>/`
5. รีสตาร์ท หรือใช้คำสั่ง reload ของปลั๊กอินนั้น

---

## 🏠 DungeonHome — ระบบบ้าน

### คำสั่ง

| คำสั่ง | ใช้ทำอะไร | สิทธิ์ |
|---|---|---|
| `/home` | เปิดเมนูบ้าน (Dialog หรือ Chest ตาม config) | `dungeonhome.command.home` |
| `/sethome <ชื่อ> [ผู้เล่น]` | ตั้งบ้าน | `dungeonhome.command.sethome` |
| `/delhome <ชื่อ> [ผู้เล่น]` | ลบบ้าน | `dungeonhome.command.delhome` |
| `/renamehome <เดิม> <ใหม่> [ผู้เล่น]` | เปลี่ยนชื่อบ้าน | `dungeonhome.command.renamehome` |
| `/homes` | ดูรายการบ้าน | `dungeonhome.command.homes` |
| `/dungeonhome reload` | โหลด config ใหม่ | `dungeonhome.admin` |

### สิทธิ์พิเศษ

| สิทธิ์ | ผล |
|---|---|
| `dungeonhome.limit.<number>` | กำหนดจำนวนบ้านสูงสุดของผู้เล่น (เช่น `dungeonhome.limit.10`) |
| `dungeonhome.bypass.delay` | ข้ามเวลารอวาป |
| `dungeonhome.bypass.cooldown` | ข้ามคูลดาวน์ |
| `dungeonhome.bypass.cancel.move` | วาปไม่ถูกยกเลิกเมื่อขยับ |
| `dungeonhome.bypass.cancel.damage` | วาปไม่ถูกยกเลิกเมื่อโดนดาเมจ |
| `dungeonhome.bypass.cost` | ไม่เสียค่าใช้จ่าย |
| `dungeonhome.bypass.command-cost` | ไม่เสียค่าใช้จ่ายต่อคำสั่ง |
| `dungeonhome.bypass.world-blacklist` | ใช้ได้ในโลกที่ถูก blacklist |
| `dungeonhome.bypass.worldguard` | ข้าม WorldGuard flag |
| `dungeonhome.admin.*` | จัดการบ้านของผู้เล่นคนอื่น |

### หน้าจอ (GUI)

- **Dialog GUI** — ใช้ Dialog ของ Minecraft 1.21 (ไม่ต้องใช้ resource pack)
- **Chest GUI** — หน้าต่างหีบแบบเดิม ทำงานได้ทุกเวอร์ชัน
- ตั้งค่าโหมดได้ใน `gui.type`: `DIALOG`, `CHEST`, `BOTH`, `NONE`

---

## 🧭 DungeonTPA — ขอวาป

| คำสั่ง | ใช้ทำอะไร |
|---|---|
| `/tpa` | เปิดเมนูเลือกผู้เล่น แล้วเลือก `TPA` หรือ `TPAHere` |
| `/tpa <ผู้เล่น>` | ส่งคำขอไปยังผู้เล่นคนนั้นทันที |
| `/dungeontpa` | ชื่อเต็มของคำสั่ง (alias ของ `/tpa`) |

- ผู้รับคำขอจะเห็นข้อความพร้อมปุ่ม **Accept / Deny** (คลิกเพื่อเปิด Dialog)
- คำขอหมดอายุตาม `request.timeout-seconds` (ค่าเริ่มต้น 60 วินาที)
- ส่งซ้ำเร็วเกินไปจะติด cooldown (`request.cooldown-seconds`)

| สิทธิ์ | ผล |
|---|---|
| `dungeontpa.use` | ใช้ `/tpa` และเปิดเมนู (default: true) |
| `dungeontpa.bypass.cooldown` | ไม่ติด cooldown (default: op) |

---

## 🎲 DungeonRTP — วาปสุ่ม

| คำสั่ง | ใช้ทำอะไร |
|---|---|
| `/rtp` | เปิด Dialog เลือกโลก (Build / Resource / Nether / End) |
| `/dungeonrtp` | ชื่อเต็มของคำสั่ง |

ขั้นตอน: เลือกโลก → รอ warmup (`rtp.warmup-seconds`) → ระบบสุ่มตำแหน่งที่ปลอดภัย → วาป
- ขยับหรือโดนดาเมจระหว่างรอ = ยกเลิก (ตั้งได้ใน `rtp.cancel-on-move`, `rtp.cancel-on-damage`)
- พยายามสุ่มสูงสุด `max-attempts` ครั้งก่อนยอมแพ้

| สิทธิ์ | ผล |
|---|---|
| `dungeonrtp.use` | ใช้ `/rtp` |
| `dungeonrtp.world.<key>` | วาปเข้าโลกนั้น (build, resource, nether, end) |

เพิ่มโลกใหม่ได้ใน `worlds:` ของ `config.yml` — ดู [configuration.md](configuration.md)

---

## 💸 DungeonPay — โอนเงิน

| คำสั่ง | ใช้ทำอะไร |
|---|---|
| `/pay` | เปิด Dialog เลือกผู้เล่น → ใส่จำนวนเงิน → ยืนยัน |
| `/pay <ผู้เล่น>` | ไปหน้าใส่จำนวนเงินทันที |
| `/dungeonpay` | ชื่อเต็มของคำสั่ง |

- ต้องมี **Vault** และปลั๊กอินเศรษฐกิจ (เช่น EssentialsX) ติดตั้งอยู่
- ยอดเงิน ≥ `economy.confirm-threshold` (ค่าเริ่มต้น 10,000) ต้องยืนยันเพิ่มอีกครั้ง
- ยอดต่ำสุดที่โอนได้: `economy.minimum-amount`

| สิทธิ์ | ผล |
|---|---|
| `dungeonpay.use` | ใช้ `/pay` (default: true) |

---

## 🧯 แก้ปัญหาเบื้องต้น

| อาการ | ตรวจอะไร |
|---|---|
| `/tpa`, `/rtp`, `/pay` ใช้ไม่ได้ | มี DungeonCore ติดตั้งหรือยัง ดู console |
| `/pay` ฟ้องเรื่องเงิน | Vault + ปลั๊กอินเศรษฐกิจทำงานอยู่ไหม |
| GUI ไม่เปิด | `gui.type` เป็น `NONE` หรือใช้เวอร์ชันเก่าเกินไป (Dialog ต้อง 1.21+) |
| ข้อความไม่เปลี่ยน послеแก้ | เรียก `/dungeonhome reload` หรือรีสตาร์ท |
