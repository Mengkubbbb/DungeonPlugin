# 🔨 วิธี Build / Compile

วิธี compile ปลั๊กอินแต่ละตัว พร้อมสิ่งที่ต้องมีก่อน build

---

## 📋 สิ่งที่ต้องมี

| เครื่องมือ | ต้องใช้กับ | เวอร์ชันขั้นต่ำ |
|---|---|---|
| **JDK 21** | DungeonTPA, DungeonRTP, DungeonPay | 21 |
| **JDK 25** | DungeonHome | 25 (ตั้งไว้ใน `pom.xml` ที่ `java.version`) |
| **Maven 3.9+** | DungeonHome | 3.9 |
| **Gradle** | DungeonTPA, DungeonRTP, DungeonPay | ใช้ `gradle` ที่ติดตั้งไว้ (มี wrapper ไม่ครบ ตรวจก่อน) |

ตรวจเวอร์ชันก่อนเริ่ม:

```bash
java -version
mvn -version
gradle -version
```

> 💡 ใช้ `sdkman` หรือ `apt` ก็ได้ ขอแค่ `java` / `mvn` / `gradle` อยู่ใน PATH

---

## 🏠 DungeonHome (Maven, Java 25)

```bash
cd DungeonHome
mvn clean package
```

ผลลัพธ์: `DungeonHome/target/dungeonhome-1.0.1.jar` (สร้าง shade jar พร้อมใช้)

- ถ้าไม่ขึ้น `BUILD SUCCESS` ให้ดู error บรรทัดแรก — มักเป็น Java version ไม่ตรง (`java.version` = 25)
- ไฟล์ jar มีอยู่แล้วใน `DungeonHome/dungeonhome-1.0.1.jar` เป็น build ล่าสุด

---

## 🧭 DungeonTPA / 🎲 DungeonRTP / 💸 DungeonPay (Gradle, Java 21)

แต่ละโปรเจกต์เป็น Gradle โปรเจกต์เดี่ยว:

```bash
cd DungeonTPA && gradle build
cd ../DungeonRTP && gradle build
cd ../DungeonPay && gradle build
```

หรือรวมเป็นคำสั่งเดียว:

```bash
for d in DungeonTPA DungeonRTP DungeonPay; do (cd "$d" && gradle build); done
```

ผลลัพธ์: `<Project>/build/libs/<Project>-<version>.jar`

หมายเหตุ:
- **DungeonPay** ใช้ `VaultAPI` (compileOnly) เพื่อเรียก economy — ไม่ได้ bundle เข้า jar
- ทั้งสามตัว `depend: [DungeonCore]` ใน `plugin.yml` — compile ได้โดยไม่ต้องมี DungeonCore ในเครื่อง แต่ตอนรันจริงต้องมีปลั๊กอิน DungeonCore อยู่ในเซิร์ฟเวอร์
- อย่า copy ไฟล์ `plugin.yml` ไปแก้ใน `build/` — แก้ที่ `src/main/resources/plugin.yml` เท่านั้น (Gradle แทน `${version}` ให้ตอน build)

---

## 🧪 ตรวจผลลัพธ์หลัง build

```bash
ls -lh DungeonTPA/build/libs DungeonRTP/build/libs DungeonPay/build/libs
ls -lh DungeonHome/target/*.jar
```

นำไปวางในโฟลเดอร์ `plugins/` ของเซิร์ฟเวอร์ แล้วรีสตาร์ท

---

## ⚠️ ปัญหาที่พบบ่อย

| อาการ | สาเหตุ | วิธีแก้ |
|---|---|---|
| `invalid target release: 25` | JDK ไม่ใช่ 25 | เปลี่ยน JAVA_HOME ไป JDK 25 (DungeonHome) |
| `Could not resolve paper-api` | ไม่มีเน็ต หรือ repo ล่ม | ลองใหม่ / ตรวจ network |
| `cannot find symbol ... Vault` | ลืม dependency ใน `build.gradle` | ตรวจ `compileOnly 'com.github.MilkBowl:VaultAPI:1.7'` |
| ปลั๊กอินไม่โหลด | ไม่มี DungeonCore | ติดตั้ง DungeonCore หรือตรวจ console log |
| แก้ config แล้วไม่มีผล | ไม่ได้ reload | ใช้ `/dungeonhome reload` หรือรีสตาร์ท |
