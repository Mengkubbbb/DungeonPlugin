```text
█▀▀▄ █  █ █▄ █ ▄▀▀▄ █▀▀▀ ▄▀▀▄ █▄ █
█  █ █  █ █ ▀█ █ ▀▀ █▀▀  █  █ █ ▀█
█  █ █  █ █  █ █  █ █    █  █ █  █
█  █ █  █ █  █ █  █ █    █  █ █  █
█▄▄▀ ▀▀▀▀ █  █ ▀▄▄▀ █▄▄▄ ▀▄▄▀ █  █

▄▀▀▀ ▀▀▀▀ █  █ █▀▀▄ ▀▀▀▀ ▄▀▀▄
█▄▄   ██  █  █ █  █  ██   █  █
▀▀▄   ██  █  █ █  █  ██   █  █
   █  ██  █  █ █  █  ██   █  █
▄▄▄▀  ██  ▀▀▀▀ █▄▄▀ ▄▄▄▄ ▀▄▄▀
```

<div align="center">

**ปลั๊กอิน Minecraft สำหรับเซิร์ฟเวอร์ Paper และ Folia**

[![Discord](https://img.shields.io/badge/Discord-เข้าร่วมเซิร์ฟเวอร์-5865F2?logo=discord&logoColor=white)](https://discord.gg/ZzCWn9eHPd)
[![Website](https://img.shields.io/badge/Website-dungeonstudio.dev-00C853?logo=googlechrome&logoColor=white)](https://dungeonstudio.dev)

[🇬🇧 English](README.md) · **🇹🇭 ภาษาไทย** · 📚 [เอกสารนักพัฒนา](docs/README.md)

</div>

---

## 📦 โปรเจกต์ในโฟลเดอร์นี้

| โปรเจกต์ | รายละเอียด | เทคโนโลยี |
|---|---|---|
| 🏠 **[DungeonHome](DungeonHome)** | ปลั๊กอินระบบบ้าน — Dialog GUI + Chest GUI, 13 ภาษา, รองรับ WorldGuard / Vault / PlaceholderAPI | Java 25, Maven |
| 🧭 **[DungeonTPA](DungeonTPA)** | ระบบขอวาปไปหาผู้เล่นผ่าน Dialog | Java 21, Gradle |
| 🎲 **[DungeonRTP](DungeonRTP)** | ระบบวาปสุ่มผ่าน Dialog เลือกโลกได้ | Java 21, Gradle |
| 💸 **[DungeonPay](DungeonPay)** | ระบบโอนเงินระหว่างผู้เล่นผ่าน Dialog (Vault) | Java 21, Gradle |

---

## ✨ จุดเด่น

- **ใช้ Dialog ของ Minecraft** — ไม่ต้องใช้ resource pack
- **รองรับ Paper และ Folia** — ใช้ scheduler ที่ปลอดภัยกับ Folia
- **ข้อความ 2 ภาษา** — อังกฤษ + ไทย (DungeonHome มี 13 ภาษา)
- **ตั้งค่าง่าย** — ไฟล์ YAML รองรับ reload
- **เชื่อมปลั๊กอินอื่นได้** — Vault, WorldGuard, PlaceholderAPI, ViaVersion

---

## 🔨 วิธี Build (Compile)

ต้องมี: **JDK 25** + **Maven 3.9+** สำหรับ DungeonHome, **JDK 21** + **Gradle** สำหรับ TPA / RTP / Pay

```bash
# DungeonHome (Maven, Java 25)
cd DungeonHome
mvn clean package
# -> target/dungeonhome-1.0.1.jar

# DungeonTPA / DungeonRTP / DungeonPay (Gradle, Java 21)
cd DungeonTPA && gradle build
cd ../DungeonRTP && gradle build
cd ../DungeonPay && gradle build
# -> build/libs/<Project>-<version>.jar
```

| โปรเจกต์ | คำสั่ง | ไฟล์ผลลัพธ์ |
|---|---|---|
| DungeonHome | `cd DungeonHome && mvn clean package` | `target/dungeonhome-1.0.1.jar` |
| DungeonTPA | `cd DungeonTPA && gradle build` | `build/libs/DungeonTPA-*.jar` |
| DungeonRTP | `cd DungeonRTP && gradle build` | `build/libs/DungeonRTP-*.jar` |
| DungeonPay | `cd DungeonPay && gradle build` | `build/libs/DungeonPay-*.jar` |

คู่มือ build ฉบับเต็ม: **[docs/build.md](docs/build.md)**

---

## 📥 วิธีติดตั้ง

1. copy ไฟล์ `.jar` ลงใน `plugins/`
2. รีสตาร์ทเซิร์ฟเวอร์
3. แก้ `plugins/<ชื่อปลั๊กอิน>/config.yml`
4. เข้าเกมใช้งานได้เลย

> ⚠️ TPA / RTP / Pay ระบุ `depend: [DungeonCore]` ใน `plugin.yml` — เซิร์ฟเวอร์ต้องมี DungeonCore ติดตั้งอยู่

---

## 📚 เอกสาร

| ไฟล์ | เนื้อหา |
|---|---|
| [docs/build.md](docs/build.md) | วิธี compile แต่ละโปรเจกต์ |
| [docs/usage.md](docs/usage.md) | คำสั่ง สิทธิ์ และการติดตั้ง |
| [docs/configuration.md](docs/configuration.md) | ไฟล์ config, GUI, ข้อความ |
| [docs/development.md](docs/development.md) | โครงสร้างโค้ด วิธีเพิ่มฟีเจอร์ |

---

## 📋 ความต้องการของระบบ

- **เซิร์ฟเวอร์ Minecraft**: Paper หรือ Folia 1.21.x
- **Java 21** สำหรับ DungeonTPA / DungeonRTP / DungeonPay
- **Java 25** สำหรับ DungeonHome
- **ไม่บังคับ**: Vault, WorldGuard, PlaceholderAPI, ViaVersion

---

<div align="center">

**เข้าร่วมคอมมูนิตี้ของเรา**

[💬 Discord](https://discord.gg/ZzCWn9eHPd) · [🌐 dungeonstudio.dev](https://dungeonstudio.dev)

*© Dungeon Studio*

</div>
