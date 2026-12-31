# 验收报告（`arcade_manager`）

## 1. 交付文件与校验

- ZIP：`outputs/arcade_manager_datapack-1.21.1.zip`
- 大小：`42,354` 字节
- SHA-256：`e0db89f74cc258719a4bbe366367abfc23e90db8cf2a489823c2bf048ff2efcc`（见 `outputs/SHA256SUMS.txt`）

## 2. 静态校验（`work/validate_static.py`）

- 结论：**PASS（0 错误）**
- 此前 `host/menu.mcfunction:3` 与 `player/menu.mcfunction:3` 的 `tellraw` 字面换行 JSON 错误已修复并重新打包复验。
- 检查范围：96 个 ZIP 条目、93 个 `.mcfunction`、174 条函数引用、`pack_format=48`、单数目录 `function/` 与 `tags/function/`、全部 JSON 与 `tellraw` 载荷、目标函数在九个原包中的真实存在性。
- 命名空间隔离：
  - 记分板：`['am_game', 'am_join', 'am_leave', 'am_menu', 'am_state', 'am_status', 'am_tmp']`，与九个原包 **0 冲突**。
  - 写入标签：`['am_host', 'kartal_host', 'sl_host']`，无非预期冲突。
  - `cityreset` 隔离：非 `tellraw`/非注释命令中 `cityreset` 命中 **0 条**。

## 3. 真实 NeoForge 21.1.268 隔离服务端十包共存实测（`work/run_coexist_test.py`）

- 环境：从 `minigame-gametest-integration/work/server-v2` 只读复制 `libraries`、`mods`（`automobility-0.5.0.h+1.21.1-neoforge.jar`、`camera-neoforge-1.21.1-1.0.22.jar`、`immersive_aircraft-neoforge-1.8.0+1.21.1.jar`）、`eula.txt`、`user_jvm_args.txt` 到 `work/test-server/`；使用 HMCL Java 21，`127.0.0.1:25593`，独立世界 `world-arcade-test`，`nogui`，无 `cityreset.jar`。
- 日志：`work/coexist_test.log`（共 163 行，正常退出码 `0`）。
- 加载结果：
  - `Done (0.918s)!`
  - **12 个数据包全部启用**（`vanilla`、`mod_data`、`arcade_manager_datapack-1.21.1.zip` 与全部 9 个小游戏原包）。
  - **256 个记分板目标**完成创建，**0 函数解析错误**、**0 Unknown function**、**0 Exception**。
  - 唯一 `[main/ERROR]` 为测试配置 `generator-settings={}` 产生的超平坦预设提示 `No key layers in MapLike[{}]`，与数据包无关。
- 已实测通过的控制台场景：
  1. 空选状态（`#game=0`）：`host/open`、`host/start`、`host/stop`、`host/reset` 均拒绝并返回 `0`。
  2. 九款玩法逐一 `host/select/<key>` → `host/start`（未配置/无报名时均拒绝）→ `host/confirm_idle` 归零。
  3. `dig` 合成轮：`digrace:config` → `digrace:setup` → `host/open` → `host/start`（0 人拒绝，`$phase=0`、`#state=1`）→ `host/reset` → `digrace:clean` → `host/confirm_idle`。
  4. `aircraft` + 状态 `3` 锁：`ia_rally:admin/set_cp` → `host/status` → `host/start`（0 人拒绝）→ `host/stop`（`#state=3`）→ `host/select/kart`（返回 `0` 拒绝）→ `host/start`（返回 `0` 拒绝）→ `host/reset`（回到 `#state=1`）→ `host/confirm_idle` → `ia_rally:admin/clear_cps`。
  5. 状态 `2` 锁：人工置 `#state=2` 后 `host/reset`、`host/select/dig`、`host/start` 均返回 `0` 拒绝 → `host/stop` → `host/confirm_idle`。
  6. `sys/check_any_overlap` 执行正常（`#overlap=0`）；`host/city_notice`、`host/menu` 执行正常；`cityreset check` 返回 `Unknown or incomplete command`（确认无隐式依赖或调用）。

## 4. 未测边界与需真人验证项

- 本轮为 **静态校验 + 真实隔离 NeoForge 21.1.268 服务端/控制台实测**，**不含真人客户端连接**。
- 尚未真人验证：
  - 非 OP 玩家通过 `/trigger am_menu` / `am_join` / `am_leave` / `am_status` 实际点击聊天按钮与被拒绝访问 `host/*` 的端到端体验。
  - 多名在线玩家同时参赛时的 `mg_in_game` / `sys/check_overlap` 互斥拦截。
  - 九款小游戏各自完整真人开局→结算→复位流程（尤其是 Automobility 驾驶座检测、Immersive Aircraft 骑乘检测、Camera 拍照确认、互动实体右键）。
  - `arcade_manager` 接入目标整合包后的实际联机验收。
