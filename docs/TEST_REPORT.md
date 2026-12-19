# Priest Prototype V0.2 测试报告

测试日期：2026-10-13。“编译成功”、“Mod 实际加载”和“战斗内牌效已验收”分开记录。

## 已执行命令与结果

1. `java -version`：Temurin OpenJDK `1.8.0_504`。
2. `mvn -version`：Maven `3.9.16`，实际使用 Java `1.8.0_504`。
3. `mvn "-Dmaven.repo.local=.m2" clean test`：成功；46 个主源文件以 Java 8 目标编译；6 个 JUnit 测试全部通过。
4. `mvn "-Dmaven.repo.local=.m2" package`：成功；JSON 全部验证通过；JAR 构建并复制到游戏 `mods`。
5. `.\jre\bin\java.exe -jar .\ModTheSpire.jar --skip-launcher --mods basemod,stslib,priestprototype`：实际启动成功。

## 自动验证

- 70 个候选卡规格 ID 全部唯一。
- 稀有度分布为普通 20、罕见 35、稀有 15。
- 分身 25% 生命向上取整：101 → 26。
- 分身伤害 50%/75% 向下取整：10 → 5/7，1 → 0。
- 减益 2 种×3 计算为 6；1.5 倍向下取整：7 → 10。
- 全部/最多支付在 0、2、7 资源下不超支。

## 实际加载结果

- ModTheSpire 识别 `basemod 5.56.0`、`stslib 2.12.0`、`priestprototype 0.2.0`。
- 补丁注入和编译成功，`priestprototype.PriestPrototype` 初始化成功。
- 中英文卡牌、Power、遗物文本均加载；卡库总数为 444，与原牌 + V0.2 新注册 74 张一致。
- 日志确认 `THE_PRIEST` 初始遗物为 `priestprototype:SacramentalChalice`，且 `Successfully recreated THE_PRIEST`。
- 进程稳定进入主菜单/存档识别阶段，然后主动结束。没有 Priest 例外或卡牌注册崩溃。

启动时 Steam Workshop 枚举仍打印已知的原生 DLL/Steam API 警告，但随后继续完成 Mod 初始化和游戏启动。根据用户指示，该警告不当作本 Mod 编译错误。

## 尚未完成的游戏内验收

本轮无法可靠操作原生游戏窗口，因此没有把任何一张新卡标记为“游戏内已测”。下列高风险项必须由玩家使用 BaseMod 控制台逐项回归：

- 首回合圣餐杯 0→2，后续 5→7；众生圣杯替换而不叠加。
- 格挡3 + 临时生命4 承受6点攻击后，格挡0、临时生命1、HP不变。
- 回响、复刻、增殖、教团的上限、站位、行动、母体死亡和胜利判定。
- 祝福 + 荆冠 + 苦行僧，告解 + 圣典，以及同甘共苦的防重入。
- 无实体在玩家/敌人之间复制的实际递减语义。
- 齐诵与 BaseMod/其他 Mod 的技能双打兼容性。

## 成品

- 构建 JAR：`target\priestprototype.jar`
- 安装 JAR：`<game>\mods\priestprototype.jar`
- 本次构建与安装副本 SHA-256：`ECF1620073EDC0411112F4BD928125FBCA5C5A589872FC23FE5E8828B57E6E22`
- V0.1 回滚备份：`releases\priestprototype-v0.1-stable.jar`，SHA-256 `EEBDD1FA8D57C87213C60D3353346ABFBB4114169CCFC039D375D4A29073C93A`。

## 2026-10-14 V0.2.1 减益回归

- 根因：`debuffKinds` 误用“可复制减益白名单”作为“所有有效减益种类”，因此 `FrailPower` 无法被苦难之盾、钉刑、殉道等卡计数。
- 修复：新增独立 `DebuffCountService`，以 `PowerType.DEBUFF` 为主、Power ID 去重，层数不影响种类数；排除 0 层和 No Draw/Draw Reduction/Entangle/Confusion/Hex 等牌组状态。
- 复制：将脆弱加入允许减益快照，因此回敬、传染、镜像祷言、共感、易位、同甘共苦和赎罪均能处理脆弱。
- 敌方效果：保留原版 `FrailPower` 的图标、层数、文案和回合衰减；仅在敌人 `addBlock(int)` 新增格挡入口将正数格挡×0.75 并向下取整。
- 同甘共苦：从 Power 回调改为在 `ApplyPowerAction` 完成后读取实际差值，人工制品抵消时不会错触发，连续叠层不会重复统计。
- `mvn "-Dmaven.repo.local=.m2" test`：成功；50 个主源文件按 Java 8 编译，16 项测试全部通过。
- `mvn "-Dmaven.repo.local=.m2" clean package`：成功；16/16 测试再次通过，生成 JAR 并安装到游戏 `mods`。
- 使用游戏自带 JRE 和独立 ModTheSpire 启动命令实际加载：识别 `priestprototype 0.2.1`，补丁注入/编译成功，牧师主类初始化成功，444 张总卡库和 `THE_PRIEST` 重建成功，未见 Priest 异常。
- 最终构建 JAR 与安装 JAR SHA-256 均为 `169AC74B12DAA2213ACB50709B67243C8F007357B7DFDD45A47684317AA52329`。

自动测试已覆盖：脆弱 1/3 层都只算 1 种；脆弱+虚弱+易伤算 3 种；0 层不计；施加来源不参与计数；脆弱进入复制白名单；敌人 10 格挡变 7，无脆弱时仍为 10。

本段证明编译、确定性规则和 Mod 实际加载通过；敌人图标、回合衰减、十张关联卡与真实敌人格挡动作仍需战斗内复测，未标记为游戏内通过。

## 2026-10-14 V0.2.1 分身意图回归

- 根因已复现到源码：`getMove` 和 `takeTurn` 都写死单次攻击，`SpawnMonsterAction` 不调用新怪物的 `createIntent()`，而旧分身自己的 `RollMoveAction` 会额外消耗全局 AI 随机数。
- 新快照模型覆盖普通/多段攻击、防御、强化、减益、强减益和四类复合意图；危险特殊意图确定性降级为未知并等待。
- `mvn "-Dmaven.repo.local=.m2" test`：成功；52 个主源文件按 Java 8 编译，20/20 测试通过。
- 自动断言包括多段攻击段数/标记、攻击复合类型、标准非攻击映射、特殊意图安全降级，以及原有 25% 生命、50%/75% 伤害取整不变。
- `mvn "-Dmaven.repo.local=.m2" clean package`：成功；20/20 测试再次通过，JAR 自动安装到游戏 `mods`。
- 构建 JAR 与安装 JAR SHA-256 均为 `39D5911DF7B867C4377E1BECBBC9C11E9D8605633625938E74DD0641B777D601`。
- 使用游戏自带 JRE 实际启动 ModTheSpire：识别 `priestprototype 0.2.1`，新补丁注入/编译成功，Priest 初始化、444 张总卡库和 `THE_PRIEST` 重建成功；主菜单阶段后主动关闭，未见 Priest 异常。
- 当前环境无法可靠自动操作原生战斗窗口，因此同回合图标、母体跨回合同步、两个分身独立、实际动作段数和母体死亡退场仍列为手动战斗测试，未声称通过。

## 2026-10-14 V0.2.1 篝火遮挡定向修复

- 根因：500×500 不透明肩部概念图被原版 renderShoulderImg 拉伸到 1920×1136；RestRoom 在画完 CampfireUI 后调用 AbstractRoom.render，再次绘制角色，覆盖选项。
- 修复：仅改 PriestCharacter，两个肩部槽使用已有透明 player.png，覆写篝火肩部绘制，保持比例并限制在左侧 600×760（乘 Settings.scale）；普通/隐藏阶段均适用，绘制颜色在 finally 中恢复。
- clean package 成功，原有 20/20 测试通过；自动安装后的 JAR 与构建副本一致。玩法类和资源逐项包内容校验未变。
- 游戏 JRE 启动：补丁编译、Priest 初始化、444 张总卡库及 THE_PRIEST 重建通过。Steam 原生依赖/初始化与控制台历史文件存在环境告警；未实际操作篝火，视觉和按钮交互仍待手动验收。
- 新 JAR SHA-256：DAF05A3E9D39373BECF029DFB308C7469D3268DF34685CC3827E31FB6705BBFA。
- 回滚备份：releases/priestprototype-v0.2.1-pre-campfire-fix.jar；SHA-256：39D5911DF7B867C4377E1BECBBC9C11E9D8605633625938E74DD0641B777D601。
- 完整原因、测试证据、限制与复核步骤见 [篝火修复报告](V021_CAMPFIRE_FIX_REPORT.md)。
