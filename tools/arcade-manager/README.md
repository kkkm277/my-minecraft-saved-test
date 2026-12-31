# 统一小游戏管理器（`arcade_manager`）— Minecraft Java 1.21.1 / NeoForge 21.1.268

面向九款独立小游戏数据包的轻量统一入口数据包（`pack_format: 48`，单数目录 `data/arcade_manager/function/` 与 `data/minecraft/tags/function/`）。不修改九个原包、不修改地形或全局 `gamerule`、不清背包、不自动建场、不自动调用任何城市热恢复命令。

## 交付物清单

- `outputs/arcade_manager_datapack-1.21.1.zip`（42,354 字节，96 条目，93 个 `.mcfunction`）
- `outputs/SHA256SUMS.txt`（ZIP SHA-256：`e0db89f74cc258719a4bbe366367abfc23e90db8cf2a489823c2bf048ff2efcc`）
- `outputs/README.md`（本说明）
- `outputs/VALIDATION_REPORT.md`（静态校验与真实 NeoForge 21.1.268 十包共存实测证据及边界）
- 生成脚本与源码：`work/build_arcade_manager.py`、`work/arcade_manager/`

## 安装与初始化

1. 将 `arcade_manager_datapack-1.21.1.zip` 与所需的九款小游戏数据包一起放入存档的 `world/datapacks/` 目录。
2. 执行 `/reload`，再执行 `/datapack list enabled` 确认 `file/arcade_manager_datapack-1.21.1.zip` 与目标小游戏包已启用。
3. 主持人（OP 权限 2+）执行 `/function arcade_manager:host/init_host` 获取 `am_host` 标签（控制台/命令方块可直接调用）。
4. 普通玩家无需 OP，只需使用 `/trigger am_menu`（或 `/trigger am_join`、`am_leave`、`am_status`）。

## 主持人操作指南

打开总控面板：

```mcfunction
/function arcade_manager:host/menu
```

统一入口与状态机（`#state am_state`：`0` 空闲 / `1` 已选待准备 / `2` 进行中 / `3` 待人工确认复位）：

| 命令 | 权限 | 作用 |
| :--- | :---: | :--- |
| `/function arcade_manager:host/init_host` | OP | 为当前执行者赋予 `am_host` 主持标签 |
| `/function arcade_manager:host/menu` | 主持人 | 显示当前玩法/状态与可点击中文菜单 |
| `/function arcade_manager:host/select/<key>` | 主持人 | 选择玩法并探测目标包是否加载（`dig` / `kart` / `aircraft` / `redstone` / `photo` / `secret` / `chaos` / `liars` / `hungry`） |
| `/function arcade_manager:host/status` | 主持人 | 查看管理状态、跨游戏标签重叠警告与当前玩法详情 |
| `/function arcade_manager:host/open` | 主持人 | 委托开放报名/提示前置场地配置步骤 |
| `/function arcade_manager:host/start` | 主持人 | 校验已选包、已加载、无重叠参赛后调用原包开始函数 |
| `/function arcade_manager:host/stop` | 主持人 | 调用原包中止/结束函数，并进入 `3` 待人工确认复位态 |
| `/function arcade_manager:host/reset` | 主持人 | 仅在非 `2` 进行中态允许，调用原包复位函数（绝不调用 `/cityreset`） |
| `/function arcade_manager:host/confirm_idle` | 主持人 | 人工核对现场无误后，将管理器归零到 `0` 空闲态 |
| `/function arcade_manager:host/city_notice` | 主持人 | 查看城市热恢复 `cityreset.jar` 隔离边界声明 |

安全保护：
- 未选择玩法、目标包未加载、或检测到同一玩家同时持有多个小游戏参与标签时，拒绝 `open` / `start`。
- `#state=2`（进行中）禁止直接 `reset`、切换玩法或重复 `start`，必须先 `stop`。
- `#state=3`（待确认）禁止直接切换玩法或 `start`，必须先核对现场并 `reset` 或 `confirm_idle`。

## 普通玩家操作指南

| 命令 | 作用 |
| :--- | :--- |
| `/trigger am_menu` | 打开玩家中文菜单与各玩法原生指令速查 |
| `/trigger am_join` | 报名当前选中的玩法（若该玩法支持自助报名且无重叠标签/`mg_in_game` 冲突） |
| `/trigger am_leave` | 退出当前正在参与的受管玩法 |
| `/trigger am_status` | 查看当前选中玩法与自身参与标签数量 |

普通玩家无法执行任何 `arcade_manager:host/*` 权限函数，不能开赛、切玩法或复位。

## 九款小游戏 Adapter 映射表

| Key | 玩法 | 命名空间 | 优先级 | 探测记分板 / 假名 | 参与标签 | 原生自助入口 | 需人工前置步骤 |
| :--- | :--- | :--- | :---: | :--- | :--- | :--- | :--- |
| `dig` | 掘进赛 | `digrace` | 优先 | `digrace_state` / `$phase` | `digrace.member` | 无 trigger（可经 `/trigger am_join` 代理） | 需先 `digrace:config {...}` + `digrace:setup` |
| `kart` | 卡丁车拉力 | `kartal` | 优先 | `kartal_run` / `#state` | `kartal_racer` | 仅 `kartal_ready`；白名单制 | 依赖 Automobility；需设 ≥2 检查点并 `kartal:host/load_allowed` |
| `aircraft` | 飞行器拉力 | `ia_rally` | 优先 | `ia_rally_state` / `#state` | `ia_rally_racer` | `ia_rally_join` / `ia_rally_leave` | 依赖 Immersive Aircraft；需设 ≥1 空中检查点 `ia_rally:admin/set_cp` |
| `redstone` | 红石稳定核 | `rc_core` | 优先 | `rc_state` / `#state` | `rc_core.player` | `rc_menu` / `rc_join` / `rc_role` / `rc_leave` / `rc_reissue` | 需高空纯空气处执行 `rc_core:admin/set_anchor`（2–6 人） |
| `photo` | 照片寻物 | `photohunt` | 扩展 | `ph_state` / `$game` | `photohunt_player` | `ph_join` / `ph_leave` / `ph_submit` | 依赖 Camera；拍照后需主持人靠近 5 格执行 `photohunt:game/confirm` |
| `secret` | 秘密任务 | `secret_life` | 扩展 | `sl_round` / `#active` | `sl_participant` | `sl_menu` / `sl_join` / `sl_leave_cmd` 等 | 审批与面板在 `secret_life:host/panel` |
| `chaos` | 脑洞竞技场 | `ca_arena` | 扩展 | `ca_state` / `#state` | `ca_arena.player` | `ca_join` / `ca_team` / `ca_pick` / `ca_leave` | 需高空 35×25×35 纯空气中心 `ca_arena:admin/set_anchor`（2–8 人） |
| `liars` | 酒馆吹牛桌 | `lt_tavern` | 扩展 | `lt_state` / `#sys` | `lt_tavern.player` | `lt_join` / `lt_leave` / `lt_act` | 需桌边 `lt_tavern:admin/set_table`，玩家靠近 8 格内报名（2–6 人） |
| `hungry` | 饥饿营火车 | `hc_core` | 扩展 | `hc_state` / `#game` | `hc_core.player` | `hc_join` / `hc_leave` | 需开阔地设站 `hc_core:admin/set_station`（2–6 人） |

## 城市热恢复（`cityreset.jar`）边界说明

- `arcade_manager` 与 `minecraft-city-protection-restore-test/outputs/cityreset.jar` **完全解耦**。
- 管理器的 `reset` 仅委托对应小游戏自身的复位/中止函数，**绝不调用** `/cityreset`，也不扩大区域、不清全图方块/背包/实体、不改全局 `gamerule`。
- `cityreset.jar` 仅作用于固定 64 格小样区域 `(2,76,181)`；确需恢复时，仅限封场确认无实体后由 OP 在精确坐标手动执行 `/cityreset seal|check|restore`。
- 严禁触及 MTR 或真实城市建筑。
