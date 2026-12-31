# NewYear27 Arcade Trial · 1.21.1 / NeoForge 21.1.268

仅供已有实例在隔离目录验证。基于 main 78d2283，按 24To25 保存环境锁定 52 个启用模组下载引用，并新增 Jujutsu Kaisen: Fallen 1.1.0（共 53 个启用引用，外加本地 Fireworks）。Ping in Tablist 保留清单并从安装索引排除。使用已有实例时确认它处于禁用状态。保留本地 Fireworks，核对下方 SHA-512。Java 21，开启版本隔离。

## 新增模组：Jujutsu Kaisen: Fallen 1.1.0

- 官方页面：`https://www.curseforge.com/minecraft/mc-mods/jujutsu-kaisen-fallen/files/10567986`（Project ID `1867042`，File ID `10567986`，许可 `All rights reserved`，客户端与服务端均需安装）。
- 本仓库不托管第三方 JAR。请从官方 CurseForge 链接下载 `jujutsu-kaisen-fallen-neoforge-1.1.0.jar`（9,018,295 字节）并放入实例 `mods/`。
- SHA-256：`bd1f8ae80d4742934a957cd697676ee4c7091b6818bd87d2ad4197564952011d`
- SHA-512：`c49ecb364c1b68c0703553fc5710baf6fed503ef78d662abef7410370a6fd78f9fd60ff35148ee4f9495a6997138b0aa0f230729ed77a13e19029e0943cb81cc`
- 依赖：Minecraft `1.21.1`、NeoForge `>= 21.1.72`（无其他前置模组）。
- 附带配置 `config/fallen.json`：`terrainDamage` 设为 `false`、`noUnstable` 为 `false`、`cooldownMultiplier` 为 `1.0`，已在隔离专服加载并确认持久化。该开关可抑制技能常规地形破坏，但不能保证整座城市绝对安全，仍需配合冒险模式、人工守门和离线备份。

主持人先备份世界，在独立副本的 `saves/24To25/datapacks` 中放入 `test-world` 的全部十份 ZIP，并用 `test-world/SHA256SUMS` 校验。原始 `24To25` 世界、玩家数据、第三方 JAR 与未授权媒体均不在本仓库托管，由主持人本地提供。首次进入执行 `/datapack list enabled`，确认十个 `file/` 项均已启用。遇到缺失注册或安全模式提示时退出并检查版本。第二位玩家也需相同版本和模组。

## 十款数据包清单（含统一管理器）

全部十包均为 `pack_format = 48`（Minecraft 1.21.1），静态核对无文件、命名空间和计分板目标冲突，并在隔离 NeoForge 21.1.268 服务端（43 个主包服务端模组 + `cityreset` + Fallen 1.1.0，共 45 JAR）中共同启用并通过 `#minecraft:tick` 加载验证。真人双人/多人玩法仍待实测。

| 数据包 | 命名空间 | 计分板目标数 | 说明 |
| --- | --- | --- | --- |
| `arcade_manager_datapack-1.21.1.zip` | `arcade_manager` | 7 | 统一小游戏管理器（主持菜单与玩家入口，不自动建场、不调用 `cityreset`） |
| `rc_core_datapack.zip` | `rc_core` | 30 | 红石稳定核 |
| `dig-race-1.21.1.zip` | `digrace` | 7 | 向下挖掘 |
| `kartal-rally-1.1.zip` | `kartal` | 10 | 城市卡丁车 |
| `ia_rally_datapack-1.21.1-v1.0.0.zip` | `ia_rally` | 10 | 飞行器拉力 |
| `photo-hunt-dp-1.21.1.zip` | `photohunt` | 7 | 摄影寻宝（真人拍照与计时待测） |
| `secret_life_1.21.1_neoforge.zip` | `secret_life` | 19 | 秘密任务（`keeper/spawn` 已修复，真人交互待测） |
| `ca_arena_datapack.zip` | `ca_arena` | 52 | 混沌竞技场（真人玩法待测） |
| `lt_tavern_datapack.zip` | `lt_tavern` | 50 | 骗子酒馆（真人玩法待测） |
| `hc_core_datapack-1.21.1.zip` | `hc_core` | 64 | 饥饿核心（真人玩法待测） |

## 统一管理器使用方法

详见 `tools/arcade-manager/README.md` 与 `tools/arcade-manager/VALIDATION_REPORT.md`。

- 主持人（OP 2+）执行 `/function arcade_manager:host/init_host` 获取 `am_host` 标签，再执行 `/function arcade_manager:host/menu` 打开中文总控面板（含 `select/<key>`、`open`、`start`、`stop`、`reset`、`confirm_idle`、`status`、`city_notice`）。
- 普通玩家无需 OP，使用 `/trigger am_menu` 打开菜单，通过 `/trigger am_join`、`/trigger am_leave`、`/trigger am_status` 报名、退出和查看状态。
- 管理器与 `cityreset` 完全解耦，不会自动调用 `/cityreset`，也不会在未配置或无人报名时强行开局。

## 城区小样复位工具源码

`mods/cityreset.jar`（5,981 字节，SHA-256 `d007859dc7da06067fbaafa1123d68ff7d5dbcc404637957fc1589ef1e9a33c4`）为本项目自制原创 NeoForge 21.1.268 小样复位工具，不含任何游戏或第三方代码与素材，已纳入 Packwiz 索引作为可安装文件。对应源码与主持交接说明位于 `tools/cityreset/City.java` 与 `tools/cityreset/README.md`。

使用限制：工具仅限固定范围 `minecraft:overworld` `X 2..3、Y 76..79、Z 181..188`（16 格白色混凝土 + 48 格空气，邻近 Z 176 电梯），不能代表整座城区保护。主持人须先确认无实体/容器并按 `tools/cityreset/README.md` 现场执行，配合冒险模式与人工守门。管理器 `arcade_manager` 绝不自动调用 `/cityreset`。

另需本机保留 Kyubion Studios 的 Fireworks（包内标注 CC-BY-NC-4.0，项目 https://modrinth.com/project/yFGB1mRk ）。旧版本已不在公开版本列表中，未托管或重分发。不要用新版代替。此快照不支持从空目录还原全部游戏内容。

kyb-fireworks-1.1.0.21.1.jar SHA-512 A75C587C9BBAA3862310A639C451A6F7A59E65BB91E3B6CD342680A7F50322AA64F61BA1ADB47527BB0AC61BB0841395D76245A25D21BC28BC8A0F9E507A3F92


## 四项测试参考（独立练习场）

## 红石稳定核

主持人创造飞行，/tp @s 0 220 0，然后 /function rc_core:admin/set_anchor 和 /function rc_core:admin/open_lobby。两人各留至少三个空槽并 /trigger rc_join。主持 /function rc_core:admin/start，按两人手册协作，记录解题进度与最终结果。/function rc_core:admin/abort 后 /function rc_core:admin/teardown，核对物品与空域。

## 向下挖掘

主持 /tp @s 0 -60 -6，在空地执行

```
/function digrace:config {base_x:0,base_z:0,top_y:-20,height:12,lanes:2,spacing:4,seed:2027,checkpoint_every:4,safe_x:0,safe_y:-60,safe_z:-6}
/function digrace:setup
```

双方换生存，各执行 /function digrace:join 和 /function digrace:kit，主持 /function digrace:start。依次挖到底，核对工具耐久、名次和返场。赛后 /function digrace:reset，再 /function digrace:clean。清理会移除赛道列内方块。

## 城市卡丁车

主持 /function kartal:host/config，再 /function kartal:host/clear_cps。依次站到 (80,-60,0)、(120,-60,0)、(120,-60,40)、(80,-60,40)，每处执行 /function kartal:host/add_marker_here。两人各 /scoreboard players set @s kartal_allowed 1，主持 /function kartal:host/load_allowed。准备两辆装好发动机的 Automobility 赛车，坐好后 /function kartal:host/start。按序跑三圈，一人先跳点再补点，核对名次。/function kartal:host/abort 和 /function kartal:host/clear_cps 复位。

## 飞行器拉力

主持创造飞行，依次到 (-80,0,0)、(-140,0,0)、(-110,0,60)，各执行 /function ia_rally:admin/set_cp。两人 /trigger ia_rally_join，驾驶 Immersive Aircraft 飞机，主持 /function ia_rally:admin/start。顺序穿点，核对跳点、圈数和排名。/function ia_rally:admin/reset 后 /function ia_rally:admin/clear_cps。

## 双人验收

每局记录两人报名、开局、进度、结算和复位再报名。原测试环境四包共存加载通过，模拟客户端加入时无法接收 immersive_aircraft:vehicle_upgrades。新建世界与真人双人玩法待复验。
