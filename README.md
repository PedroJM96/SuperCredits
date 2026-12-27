# SuperCredits

Simple, fast, and reliable virtual credits currency plugin for Minecraft servers running **Spigot / Paper `1.8.8 – 1.21.x / 26.4`** on **Java 8+**.

---

## Features

- **Safe, Async Database Storage:** Full **MySQL** (HikariCP) and **SQLite** (WAL mode + synchronized connection) support backed by parameterized `PreparedStatement` queries (`CoreLibBukkit 2.1.4`) with automatic `UNIQUE(uuid)`, `INDEX(name)`, and `INDEX(value)` indexes.
- **High Performance & Atomic Balances:** Thread-safe `ConcurrentHashMap<UUID, Integer>` in-memory cache, atomic SQL balance updates (`SET value = value + ?` / `WHERE value >= ?`), and zero database blocking on the main server thread.
- **TTL-Cached Leaderboard:** `/credits top` and top placeholders use a 45-second TTL cache to protect the database against spam.
- **Configurable GUI Shops:** Create custom reward shops in `shops.yml` with per-world checks, permissions, sounds, glow items, custom skulls, and optional ViaVersion client-version requirements.
- **Interactive MysteryBoxes:** Set up chest-based MysteryBoxes (`mysterybox.yml`) with `DEFAULT` and `LAVA` animations, cross-version particles (`CoreParticleCompat`), player-head skins (`CoreSkullCompat` / `PlayerProfile` API with legacy fallback), and fireworks (`CoreFirework`).
- **Secure Player Payments:** Atomic `/credits pay` transfers that debit the sender before crediting the receiver, preventing double-spending and self-payments.
- **Optional Integrations:**
  - **Vault** — Optionally register SuperCredits as your server's `Economy` provider and hook permissions/chat safely.
  - **PlayerPoints** — Execute `points:` reward commands from shops and MysteryBoxes.
  - **PlaceholderAPI (`2.11.6`)** — Full expansion supporting online and offline players plus cached leaderboards.
  - **ViaVersion (`5.1.1`)** — Optional per-item client version checks inside shops.

---

## Placeholders (PlaceholderAPI)

| Placeholder | Description | Example |
| :--- | :--- | :--- |
| `%supercredits_credits%` | Player's raw credits balance (supports offline players). | `1500` |
| `%supercredits_value%` | Alias of `%supercredits_credits%`. | `1500` |
| `%supercredits_credits-format%` | Formatted balance using commas (`Locale.US`). | `1,500` |
| `%supercredits_credits_short%` | Compact human-readable balance (`K`, `M`, `B`). | `1.5K` |
| `%supercredits_top_name_<1-10>%` | Player name at leaderboard rank `1`–`10` (cached). | `Steve` |
| `%supercredits_top_value_<1-10>%` | Credits balance at leaderboard rank `1`–`10` (cached). | `12400` |

---

## Commands & Permissions

The main player command defaults to `/credits` (configurable in `config.yml`, with aliases such as `/creditos`).

### Player Commands (`supercredits.player.*` — default: `true`)
- `/credits` / `/credits balance` — Check your balance (`supercredits.player.balance`).
- `/credits pay <player> <amount>` — Transfer credits to an online player (`supercredits.player.pay`).
- `/credits top` — View the top 10 credits leaderboard (`supercredits.player.top`).
- `/credits shop <name>` — Open a configured shop GUI (`supercredits.player.shop`).
- `/credits shops` — List available shops (`supercredits.player.shops`).
- `/credits help` — Display player command help (`supercredits.player.use`).

### Admin Commands (`supercredits.admin.*` — default: `op`)
- `/supercredits add <player> <amount>` — Add credits (`supercredits.admin.add`).
- `/supercredits remove <player> <amount>` — Remove credits (`supercredits.admin.remove`).
- `/supercredits set <player> <amount>` — Set a player's balance (`supercredits.admin.set`).
- `/supercredits check <player>` — Inspect a player's balance (`supercredits.admin.check`).
- `/supercredits open <player> <shop>` — Open a shop GUI for a player (`supercredits.admin.open`).
- `/supercredits mysterybox create|remove <name>` — Manage MysteryBoxes (`supercredits.admin.mysterybox`).
- `/supercredits reload` — Reload configuration, messages, shops, and MysteryBoxes (`supercredits.admin.reload`).

*(Aliases for `/supercredits`: `/sc`, `/supercreditos`.)*

For full configuration guides and examples, visit the documentation on GitHub Pages:
**https://pedrojm96.github.io/minecraft-plugin/**

---

## Building from Source

### Prerequisites
- **Java JDK 8, 17, or 21** (on JDK 9+, the `java9-plus-release-8` Maven profile automatically compiles with `--release 8` to produce Java 8-compatible bytecode).
- **Apache Maven 3.8+**
- **`CoreLibBukkit 2.1.4`** installed in your local Maven repository (`~/.m2`).

### Build
```bash
mvn clean package
```

The final distributable jar is generated at:
```text
loader/target/SuperCredits-2.4.1-shaded.jar
```
