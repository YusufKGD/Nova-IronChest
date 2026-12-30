<div align="center">
  <img src="icon.png" alt="IronChest Logo" width="128" height="128" />
  <h1>IronChest — Nova Addon</h1>
  <p><strong>Progressive, scrollable, animated Iron Chests for <a href="https://github.com/xenondevs/Nova">Nova</a> on Paper servers.</strong></p>

  <p>
    <a href="https://modrinth.com/plugin/iron-chests-paperized">
      <img src="https://img.shields.io/badge/Download%20on-Modrinth-1bd96a?style=for-the-badge&logo=modrinth&logoColor=white" alt="Download on Modrinth" />
    </a>
  </p>

  <p>
    <a href="https://modrinth.com/plugin/iron-chests-paperized">
      <img src="https://img.shields.io/modrinth/dt/iron-chests-paperized?style=flat-square&logo=modrinth&label=downloads&color=1bd96a" alt="Modrinth Downloads" />
    </a>
    <a href="https://modrinth.com/plugin/iron-chests-paperized">
      <img src="https://img.shields.io/modrinth/v/iron-chests-paperized?style=flat-square&logo=modrinth&label=modrinth&color=1bd96a" alt="Modrinth Version" />
    </a>
    <a href="https://github.com/YusufKGD/Nova-IronChest/stargazers">
      <img src="https://img.shields.io/github/stars/YusufKGD/Nova-IronChest?style=flat-square&logo=github" alt="GitHub Stars" />
    </a>
    <a href="LICENSE">
      <img src="https://img.shields.io/github/license/YusufKGD/Nova-IronChest?style=flat-square" alt="License: GPL-3.0" />
    </a>
    <img src="https://img.shields.io/badge/Minecraft-26.4.1-brightgreen?style=flat-square" alt="Minecraft 26.4.1" />
    <img src="https://img.shields.io/badge/Nova-0.26.x-blueviolet?style=flat-square" alt="Nova 0.26.x" />
  </p>
</div>

---

## Overview

**IronChest** is a server-side [Nova](https://github.com/xenondevs/Nova) addon for Paper servers that lets players upgrade vanilla Copper Chests through **5 high-capacity metal and gem tiers** — **Iron**, **Gold**, **Emerald**, **Diamond**, and **Netherite** — without requiring any client-side mods.

Every chest is engineered to feel indistinguishable from a vanilla Minecraft chest: smooth 3D lid animations, material-matched breaking sounds and blast resistance, full redstone/hopper/dropper/Copper Golem automation, and seamless integration with Nova's Logistics & Machines networks.

---

## Features

- **5 Progressive Chest Tiers** — Scale single-block storage from **56 slots** up to **240 slots**.
- **Smooth Scrollable Chest GUI** — Clean 6x8 scrollable menu powered by Nova's InvUI scrollbar (mouse-wheel scrolling, drag-bar support, and seamless shift-clicking across the entire inventory).
- **Vanilla-Accurate 3D Lid Animations** — Cubic ease-out opening/closing animation matching vanilla chest speed, multi-viewer tracking, spectator filtering, and tier-appropriate chest sounds.
- **Full Vanilla & Nova Automation**
  - **Copper Golems** — Native sorting, item transport, lid opening animation, and top-block obstruction checks.
  - **Hoppers, Hopper Minecarts & Droppers** — Native push/pull, redstone locking, Activator Rail locking, and real-time GUI updates.
  - **Redstone Comparators** — Accurate 0–15 analog fullness output across the full chest capacity.
  - **Nova Item Networks** — Full compatibility with Nova Logistics cables, filters, channels, and Nova machines (while keeping adjacent vanilla containers cleanly isolated).
- **100% Vanilla Chest Parity**
  - Waterloggable (`WATERLOGGED`) without false bucket sounds.
  - Solid-block and sitting-cat obstruction checks; cats can sit on top.
  - Piglins get angered when players open or break chests nearby.
  - Sculk Sensor, Calibrated Sculk Sensor, and Warden vibration support (`BLOCK_PLACE`, `BLOCK_DESTROY`, `CONTAINER_OPEN`, `CONTAINER_CLOSE`).
  - `CHEST_OPENED` player statistic tracking & Anvil custom name preservation (shown as the chest GUI title).
  - Material-matched block sounds, hardness, required pickaxe tiers, and explosion resistance — including a **blastproof & fireproof Netherite Chest**.
- **Smithing Table Progression** — Craft tier upgrade templates and upgrade step-by-step starting from any vanilla Copper Chest (regular, exposed, weathered, or oxidized).
- **Multi-Language Support** — Ships with English (`en_us`) and Turkish (`tr_tr`) localizations.

---

## Chest Tiers

| Tier | Storage Slots | Required Pickaxe | Hardness / Blast Res. | Smithing Upgrade Path |
| :--- | :---: | :---: | :---: | :--- |
| **Iron Chest** | 56 | Stone+ | 5.0 / 6.0 | Any Copper Chest + Iron Block + Copper → Iron Template |
| **Gold Chest** | 96 | Iron+ | 3.0 / 6.0 | Iron Chest + Gold Block + Iron → Gold Template |
| **Emerald Chest** | 144 | Iron+ | 5.0 / 6.0 | Gold Chest + Emerald Block + Gold → Emerald Template |
| **Diamond Chest** | 192 | Iron+ | 5.0 / 6.0 | Emerald Chest + Diamond Block + Emerald → Diamond Template |
| **Netherite Chest** | 240 | Diamond+ | 50.0 / 1200.0 (Blast & Fireproof) | Diamond Chest + Netherite Block + Diamond → Netherite Template |

Each upgrade template is crafted in a Crafting Table by surrounding the target tier's ingot/gem with 8 of the previous tier's ingot/gem.

---

## Requirements

- **Server:** [Paper](https://papermc.io/) `26.4.1`
- **Java:** Java `25`
- **Framework:** [Nova](https://modrinth.com/plugin/nova-framework) `0.26.0-alpha.2` or newer (`0.26.x`)

---

## Download & Installation

> [!IMPORTANT]
> **Pre-built JAR files are NOT uploaded to GitHub Releases.**
> Please download official builds exclusively from [**Modrinth**](https://modrinth.com/plugin/iron-chests-paperized).

1. Install [**Nova**](https://modrinth.com/plugin/nova-framework) on your Paper `26.4.1` server and start it once.
2. Download the latest `IronChest-<version>+Nova-0.26.jar` from [**Modrinth**](https://modrinth.com/plugin/iron-chests-paperized).
3. Place the JAR into your server's `plugins/` folder alongside Nova.
4. Restart your server so Nova rebuilds and serves the updated resource pack.

---

## Building from Source

Requires **JDK 25**:

```bash
./gradlew addonJar
```

The compiled addon JAR will be generated in `build/libs/IronChest-<version>+Nova-0.26.jar`.

---

## Contributing & Support

Found a bug or have a feature suggestion?

- Open an issue using the [GitHub Issues](https://github.com/YusufKGD/Nova-IronChest/issues) tracker.
- Pull requests for fixes, optimizations, and additional translations are always welcome!

---

## Credits & License

This project is licensed under the **GNU General Public License v3.0 (GPL-3.0)** — see [LICENSE](LICENSE).

- Chest textures adapted from [4nner/IronChests](https://github.com/4nner/IronChests) (**GPL-3.0**).
- Scrollable chest GUI texture adapted from [xenondevs/Nova-Addons](https://github.com/xenondevs/Nova-Addons) (`gigantic-chests`, **GPL-3.0**).
- Built on the [Nova](https://github.com/xenondevs/Nova) framework by XenonDevs (**LGPL-3.0**).

Full third-party license details are available in [THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md).
