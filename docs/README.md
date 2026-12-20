# 📚 เอกสารสำหรับนักพัฒนา (Dev Docs)

เอกสารชุดนี้สำหรับผู้ที่ต้องการ **ใช้งาน**, **ปรับแต่ง** และ **พัฒนาต่อ** ปลั๊กอินทั้งหมดในโฟลเดอร์นี้

> ⚠️ เอกสารนี้เขียนจากโค้ดและไฟล์ตั้งค่าจริงใน repo ถ้าแก้โค้ดแล้ว ควรอัปเดตเอกสารด้วย

---

## 📑 สารบัญ

| ไฟล์ | เนื้อหา |
|---|---|
| [build.md](build.md) | วิธี compile / build แต่ละโปรเจกต์ (Gradle, Maven) และสิ่งที่ต้องมี |
| [usage.md](usage.md) | วิธีติดตั้ง ใช้งาน คำสั่ง และสิทธิ์ของแต่ละปลั๊กอิน |
| [configuration.md](configuration.md) | อธิบายไฟล์ config ทุกตัว และวิธีปรับแต่ง GUI / ข้อความ / ระบบ |
| [development.md](development.md) | โครงสร้างโค้ด สถาปัตยกรรม วิธีเพิ่มฟีเจอร์ และข้อตกลงการเขียนโค้ด |

---

## 📦 โปรเจกต์ในโฟลเดอร์

| โปรเจกต์ | ชนิด | ภาษา / บิลด์ | คำอธิบาย |
|---|---|---|---|
| [DungeonHome](../DungeonHome) | ปลั๊กอินบ้าน | Java 25, Maven | ระบบบ้าน `/home` ปรับแต่งได้สูง มีทั้ง Dialog GUI และ Chest GUI |
| [DungeonTPA](../DungeonTPA) | ปลั๊กอิน | Java 21, Gradle | ขอวาปไปหาผู้เล่นผ่าน Dialog (`/tpa`) |
| [DungeonRTP](../DungeonRTP) | ปลั๊กอิน | Java 21, Gradle | วาปสุ่มผ่าน Dialog (`/rtp`) เลือกโลกได้ |
| [DungeonPay](../DungeonPay) | ปลั๊กอิน | Java 21, Gradle | โอนเงินระหว่างผู้เล่นผ่าน Dialog (`/pay`) ใช้คู่กับ Vault |

---

## ⚡ เส้นทางที่แนะนำ

**ผู้เล่น / เจ้าของเซิร์ฟเวอร์**
1. อ่าน [usage.md](usage.md) — วิธีติดตั้งและคำสั่ง
2. อ่าน [configuration.md](configuration.md) — ปรับแต่งค่าและข้อความ
3. ดู [build.md](build.md) — ถ้าต้อง compile เอง

**นักพัฒนา**
1. อ่าน [build.md](build.md) — ตั้งค่าเครื่องมือและ build
2. อ่าน [development.md](development.md) — โครงสร้างโค้ดและวิธีทำงาน
3. อ่าน [configuration.md](configuration.md) — เข้าใจระบบ setting และ message ก่อนแก้โค้ด

---

## 🔗 ลิงก์

- 💬 Discord: https://discord.gg/ZzCWn9eHPd
- 🌐 เว็บไซต์: https://dungeonstudio.dev
