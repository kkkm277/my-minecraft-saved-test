# FourTrial 双人测试版

两位玩家都使用 Java 21，在 HMCL 新建独立实例 1.21.1-NeoForge-FourTrial，安装 Minecraft 1.21.1 和 NeoForge 21.1.268，开启版本隔离。下载并解压 arcade-test 分支。

在实例目录的 mods 中放入以下三个文件。Packwiz 的 pack.toml 和 index.toml 仅管理模组，使用 Packwiz 安装模组的玩家可跳过手动下载。

- [automobility-0.5.0.h+1.21.1-neoforge.jar](https://cdn.modrinth.com/data/rqIsPf9F/versions/PHugwn1A/automobility-0.5.0.h%2B1.21.1-neoforge.jar)
- [camera-neoforge-1.21.1-1.0.22.jar](https://cdn.modrinth.com/data/oiuNWinn/versions/VKavoCru/camera-neoforge-1.21.1-1.0.22.jar)
- [immersive_aircraft-neoforge-1.8.0+1.21.1.jar](https://cdn.modrinth.com/data/x3HZvrj6/versions/UAcoOTV0/immersive_aircraft-neoforge-1.8.0%2B1.21.1.jar)

## 主持人建图

单人游戏 → 创建新的世界，命名 FourTrial，创造模式，允许命令，世界类型选超平坦，使用默认草地预设。创建前在数据包页面打开文件夹，复制 test-world 下四个 ZIP，保持压缩，返回并将四包移入已启用列表，再创建世界。可用 PowerShell 在 test-world 内运行 Get-FileHash *.zip 与 SHA256SUMS 对照。

进入后执行 /datapack list enabled，确认四个 file 项。退出并备份 saves/FourTrial，再进入并在可信局域网开放世界，允许命令。第二人使用同版客户端加入。两人清空背包，逐项开局。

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
