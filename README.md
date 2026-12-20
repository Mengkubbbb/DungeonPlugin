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

**Minecraft plugins for Paper & Folia servers**

[![Discord](https://img.shields.io/badge/Discord-Join%20Server-5865F2?logo=discord&logoColor=white)](https://discord.gg/ZzCWn9eHPd)
[![Website](https://img.shields.io/badge/Website-dungeonstudio.dev-00C853?logo=googlechrome&logoColor=white)](https://dungeonstudio.dev)

🌐 **English** · [🇹🇭 ภาษาไทย](README.th.md) · 📚 [Developer Docs](docs/README.md)

</div>

---

## 📦 Projects

| Project | Description | Stack |
|---|---|---|
| 🏠 **[DungeonHome](DungeonHome)** | Homes plugin — Dialog GUI + Chest GUI, 13 languages, WorldGuard / Vault / PlaceholderAPI hooks | Java 25, Maven |
| 🧭 **[DungeonTPA](DungeonTPA)** | Native Dialog teleport requests | Java 21, Gradle |
| 🎲 **[DungeonRTP](DungeonRTP)** | Native Dialog random teleport with world picker | Java 21, Gradle |
| 💸 **[DungeonPay](DungeonPay)** | Native Dialog player payments (Vault) | Java 21, Gradle |

---

## ✨ Features

- **Native Minecraft Dialogs** — no resource pack needed
- **Paper & Folia support** — Folia-safe schedulers
- **English + Thai messages** — DungeonHome has 13 languages
- **Easy config** — YAML files with reload support
- **Optional hooks** — Vault, WorldGuard, PlaceholderAPI, ViaVersion

---

## 🔨 Build (Compile)

Requirements: **JDK 25** + **Maven 3.9+** for DungeonHome, **JDK 21** + **Gradle** for TPA / RTP / Pay.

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

| Project | Command | Output |
|---|---|---|
| DungeonHome | `cd DungeonHome && mvn clean package` | `target/dungeonhome-1.0.1.jar` |
| DungeonTPA | `cd DungeonTPA && gradle build` | `build/libs/DungeonTPA-*.jar` |
| DungeonRTP | `cd DungeonRTP && gradle build` | `build/libs/DungeonRTP-*.jar` |
| DungeonPay | `cd DungeonPay && gradle build` | `build/libs/DungeonPay-*.jar` |

Full build guide: **[docs/build.md](docs/build.md)**

---

## 📥 Install

1. Copy the `.jar` into `plugins/`
2. Restart the server
3. Edit `plugins/<Project>/config.yml`
4. Use the plugin in game

> ⚠️ TPA / RTP / Pay declare `depend: [DungeonCore]`. The server must have DungeonCore installed.

---

## 📚 Documentation

| File | Content |
|---|---|
| [docs/build.md](docs/build.md) | How to compile each project |
| [docs/usage.md](docs/usage.md) | Commands, permissions, install |
| [docs/configuration.md](docs/configuration.md) | Config files, GUI, messages |
| [docs/development.md](docs/development.md) | Code structure, how to add features |

---

## 📋 Requirements

- **Minecraft server**: Paper or Folia 1.21.x
- **Java 21** for DungeonTPA / DungeonRTP / DungeonPay
- **Java 25** for DungeonHome
- **Optional**: Vault, WorldGuard, PlaceholderAPI, ViaVersion

---

<div align="center">

**Join our community**

[💬 Discord](https://discord.gg/ZzCWn9eHPd) · [🌐 dungeonstudio.dev](https://dungeonstudio.dev)

*© Dungeon Studio*

</div>
