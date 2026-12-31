# ArcadeTest `.mrpack` 发布说明（MC 1.21.1 / NeoForge 21.1.268）

基于 `arcade-test` 分支 `7edd9a40eba38348848a9060e6d4b8a55f5cd2ee` 生成，供 HMCL 直接导入创建独立实例。

- 发布文件：`ArcadeTest-1.21.1-NeoForge.mrpack`（330,555 字节）
- 校验文件：`ArcadeTest-1.21.1-NeoForge.mrpack.sha256`（`77da9fa3891b964f504534319a1163f0151a3a397a5ceede8f5353f996eb4ecd`）
- 格式：`modrinth.index.json`（`formatVersion: 1`，`game: minecraft`，`minecraft: 1.21.1`，`neoforge: 21.1.268`）

## 内含内容

- `modrinth.index.json` 包含 53 个启用模组的官方固定下载引用（46 项 Modrinth + 7 项 CurseForge 官方下载 API，含 Jujutsu Kaisen: Fallen 1.1.0，均带 SHA-1、SHA-512、精确字节数与 `env` 端标识）。
- `overrides/mods/cityreset.jar` 为本项目原创自制 64 格固定小样复位工具（`minecraft:overworld` `X 2..3、Y 76..79、Z 181..188`，邻近 Z 176 电梯，不代表整座城区保护）。
- `overrides/config/` 包含 5 份安全配置（含 `fallen.json`：`terrainDamage: false`、`noUnstable: false`、`cooldownMultiplier: 1.0`）。
- `overrides/arcade-datapacks/` 包含全部 10 份原创数据包（9 款小游戏 + `arcade_manager`）与 `SHA256SUMS`。
- `overrides/arcade-docs/` 包含分支说明、统一管理器文档与 `cityreset` 源码及主持交接文档。
- **不含**任何存档、`24To25` 地图、玩家数据、启动器账号配置、日志或第三方 JAR。

## 缺少项与注意事项（重要）

- 本包**不包含** `kyb-fireworks-1.1.0.21.1.jar`（Fireworks，原项目 `https://modrinth.com/project/yFGB1mRk`）。该旧版已从 Modrinth 公开列表下架，包内虽标注 `CC-BY-NC-4.0`，但缺少独立 LICENSE 文本及版权方对该下架版本再分发的明确确认，因此未打包或替换为新版。
- 已有该 JAR 的玩家需自行放入实例 `mods/` 并核对 SHA-512 `A75C587C9BBAA3862310A639C451A6F7A59E65BB91E3B6CD342680A7F50322AA64F61BA1ADB47527BB0AC61BB0841395D76245A25D21BC28BC8A0F9E507A3F92`。缺失此模组可能影响已有世界与联机兼容性，本包并非一键完全替代品。
- `fallen.json` 的 `terrainDamage: false` 可抑制常规技能地形破坏，但不能保证整座城市绝对安全。

## HMCL 导入与使用

1. 将 `.mrpack` 拖入 HMCL 或通过“导入整合包”选择 `ArcadeTest-1.21.1-NeoForge.mrpack`，使用 Java 21 并确认版本隔离。
2. 如需匹配已有 `24To25` 环境，手动补入本地 `kyb-fireworks-1.1.0.21.1.jar`。
3. 主持人从实例目录 `arcade-datapacks/` 将 10 个 ZIP 复制到目标世界的 `datapacks/` 目录，进服后执行 `/datapack list enabled` 确认 10 个 `file/` 项均已启用，再执行 `/function arcade_manager:host/init_host` 与 `/function arcade_manager:host/menu`。
4. 普通玩家使用 `/trigger am_menu` 参与。

## 远端直链说明（推送后生效）

本提交推送到 GitHub `arcade-test` 分支并经远端核对存在后，可通过以下直链下载：

`https://raw.githubusercontent.com/kkkm277/my-minecraft-saved-test/arcade-test/releases/ArcadeTest-1.21.1-NeoForge.mrpack`
