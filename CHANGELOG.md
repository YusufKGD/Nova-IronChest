# Changelog

All notable changes to **IronChest** will be documented in this file.

## [1.0.0] - 2026-12-30

### Added
- **5 Progressive Chest Tiers** with Smithing Table upgrades starting from any vanilla Copper Chest:
  - Iron Chest (56 slots), Gold Chest (96 slots), Emerald Chest (144 slots), Diamond Chest (192 slots), and blastproof/fireproof Netherite Chest (240 slots).
- **Scrollable 6x8 Chest GUI** using Nova's InvUI scrollbar (mouse-wheel scroll, drag-bar, and full-inventory shift-clicking).
- **Vanilla-Accurate 3D Lid Animations** with cubic ease-out interpolation, multi-viewer tracking, spectator filtering, and tier sounds.
- **Full Vanilla & Nova Automation**:
  - Native Copper Golem item transport and sorting support.
  - Native Hopper, Hopper Minecart, and Dropper push/pull with redstone & Activator Rail locking.
  - Redstone Comparator fullness output (`0`–`15`).
  - Full Nova Item Network support (Logistics cables & Nova machines) with automatic isolation from adjacent vanilla containers.
- **Vanilla Chest Parity**:
  - `WATERLOGGED` support, solid-block & sitting-cat obstruction checks, `CATS_CAN_SIT_ON` and `GUARDED_BY_PIGLINS` tags.
  - Sculk Sensor / Calibrated Sculk Sensor / Warden vibrations (`BLOCK_PLACE`, `BLOCK_DESTROY`, `CONTAINER_OPEN`, `CONTAINER_CLOSE`).
  - `CHEST_OPENED` stat tracking, Anvil custom name preservation, and material-matched sounds, hardness, pickaxe tiers, and explosion resistance.
- **Localizations**: English (`en_us`) and Turkish (`tr_tr`).
- Built for **Paper 26.4.1**, **Java 25**, and **Nova 0.26.x**.
