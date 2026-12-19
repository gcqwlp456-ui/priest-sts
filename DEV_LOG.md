# Priest Prototype V0.1 开发日志

日期：2026-10-09。

视觉更新：2026-10-12。

## 环境与依赖

- `java -version`：OpenJDK/Temurin `1.8.0_504`。
- `mvn -version`：Apache Maven `3.9.16`，实际使用 Java `1.8.0_504`。
- 自动定位游戏：`<game>`。
- 自动定位 ModTheSpire：游戏根目录与创意工坊 `1605060445`。
- 自动定位 BaseMod：创意工坊 `1605833019\BaseMod.jar`。
- 自动定位 StSLib：创意工坊 `1609158507\StSLib.jar`。
- 克隆 Alchyr/BasicMod 作为工程骨架；包、资源命名空间、Mod ID 全部改为 `priestprototype`。

## 分阶段结果

### Phase 1

创建 Maven/Java 8 工程，注册独立角色颜色、牧师角色选择入口、70 HP/3 能量/5 抽牌/99 金币、10 张初始牌组与圣餐杯。生成初版 JAR。

### Phase 2

反编译检查 StSLib 2.12.0 的真实 API 和字节码，确认字段为 `TempHPField.tempHp`，伤害顺序为格挡后临时生命、再普通 HP，且战斗结束会清零。实现集中支付服务、精神鞭笞、苦修、圣光与圣餐杯补足规则。

### Phase 3

实现固定优先级状态白名单、暗影摹写、窥秘、异端福音、众生相。异端福音补丁比较 `ApplyPowerAction` 前后实际 Strength，并记录 Action 已结算状态。

### Phase 4

实现通用敌方 `MirrorMonster`、母体引用、20% 生命、70% 伤害降低、安全状态快照、最多两只、独立行动/死亡、同源之痛与最后的布道。

### Phase 5

12 张卡全部注册，8 张 Demo 卡进入正常牧师卡池并可用 BaseMod 控制台确定性获取；添加中英文文本、原创角色占位图、测试、README、设计/测试/问题文档。

### V0.1 视觉更新

在线检索并核对 Game-icons.net 图标许可，下载 Lorc 的 13 个 CC BY 3.0 PNG 源图；为 12 张卡分别生成独立 500×380/250×190 卡图，重制圣餐杯、轮廓图和 Mod badge。使用内置图像生成工具制作原创成年美少女牧师立绘，并由 `tools/GenerateVisualAssets.ps1` 生成角色选择图、按钮、战斗图、肩部图和尸体图。`PriestCard` 改为按卡牌 ID 加载独立美术。

### V0.1 立绘风格重绘

以 `priest-master-v2.png` 为身份与设计参考，按用户给定的成熟 2D 动漫暗黑幻想方向进行 `style-transfer` 重绘。完整保留青绿色长发、白青金礼服、圣杯、祈祷书饰物、配色和站姿；新版母图为 `priest-master-v3.png`，四角像素透明度实测为 0。重新派生角色战斗图、选择肖像、按钮、肩部图和尸体图。

### 用户设定图与攻击突进

接入用户定稿的“赤足圣女与金色圣杯”设定图，保留未经编辑的原图，并以 `background-extraction` 模式仅提取透明背景。角色选择肖像调整为完整保留杯顶装饰和双足。核对游戏 `AbstractPlayer.useCard` 与 `AbstractCreature` 字节码后，确认所有攻击牌都会调用 `useFastAttackAnimation()`；在 `PriestCharacter` 中覆盖其位移曲线，实现 0.46 秒、最远 140 像素的向前突进与自动回位。

### 受击退让

反编译核对 `AbstractPlayer.damage()` 和 `AbstractCreature.updateStaggerAnimation()`，确认敌方实际伤害会调用 `useStaggerAnimation()`。在 `PriestCharacter` 中覆盖该入口，增加 0.38 秒的向后退让、轻微下沉和自动归零；沿用原生触发边界，因此完全格挡和主动支付不会错误播放受击动作。

### 轻量常驻动画

在 `PriestCharacter.updateAnimations()` 中加入低振幅双正弦常驻运动：2.8 秒上下呼吸与 4.6 秒左右漂移。攻击/受击开始前保存当前常驻偏移，在动作开头 0.08 秒内衰减吸收；动作期间停止常驻写入，结束后 0.22 秒渐入恢复。同步调整受击入口，使常驻 `animY` 不会阻止原生 STAGGER 状态启动。

### 战斗立绘尺寸标准化

读取原版四名角色 Spine `skeleton.json`：可见骨骼边界高度约为 212–288 像素；牧师此前战斗 PNG 的可见高度接近 750 像素。将仅供战斗使用的 `player.png` 从 500×760 调整为 300×380，人物完整轮廓约 360 像素高；角色选择肖像和按钮保持原尺寸。同步将攻击突进、受击退让和常驻漂移按新立绘比例下调。

缩放版实际进入双虱战斗并完成战斗后，在进入商店时发现 BaseMod 商店会强制请求一张普通攻击牌，而牧师原有攻击牌均为基础牌。为避免卡池返回空值导致商店崩溃，将仍位于初始牌组的“精神鞭笞”稀有度调整为普通；费用、效果与升级数值不变。

首次修复后实际继续存档，窗口进入黑屏，ModTheSpire 日志持续报告缺少罕见/稀有攻击牌。由此确认自定义颜色卡池需要覆盖三个稀有度的攻击类型；新增圣辉箭、忏悔重击、辉光裁决三张确定性纯伤害牌并重建。最终再次继续同一存档，商店房间和商店界面均正常打开，画面实际展示圣辉箭等牧师卡牌；缩小后的牧师完整站在左侧战斗位且未遮挡场景。

根据第二轮视觉反馈，将战斗人物可见高度从约 360 像素进一步收敛到约 280 像素，与原版角色 212–288 像素的声明边界直接对齐。保持 300×380 画布和脚底位置不变，把人物绘制区域改为 `(40,85,220,280)`：缩小主要从顶部发生，因此圣杯与头部整体下移而双脚仍贴近战斗地面。攻击、受击与常驻位移同步按比例下调。

检查原版角色选择按钮后确认其并非人物头像，而是浅色石质方砖与深色手绘职业符号；据此将牧师按钮重制为同类斜面方砖和圣杯线稿。首次按原始 120×120 制作后，经实机角色选择界面确认 BaseMod 自定义按钮按更小的原始纹理比例显示，最终用 180×180 输出补偿至与四个原版按钮相同的屏幕尺寸。检查原版四名角色倒地素材后确认均为 512×512 透明画布、横卧轮廓靠底部；使用内置图像生成工具基于用户定稿立绘制作独立的侧卧倒地姿态，并由资源脚本规范化到相同画布。角色死亡时新增 0.72 秒滑落和单次落地缓冲动画。

最终构建通过独立 ModTheSpire 启动后，实机进入角色选择界面确认 180×180 牧师石牌与原版按钮尺寸接近，选中高亮正常。随后创建一次专用牧师测试局，进入第一层教徒战斗并连续结束回合，使用敌人的真实攻击把玩家从 77 HP 降至 0；死亡画面显示新版侧卧角色与脱手圣杯，位置完整。日志完成 `publishPostDeath`、删除测试存档并干净关闭，没有 Priest 异常。该测试明确验证了真实死亡入口和最终倒地状态；由于未录制高帧率视频，0.72 秒曲线未做逐帧视觉测量。

将圣餐杯从圆形 Game-icons 徽章占位图替换为独立手绘遗物。先测量原版 Burning Blood、Bloody Chalice 与 Cauldron 的透明边界，再把新版 1222×1287 RGBA 母图裁切并缩放到 128×128 画布中的 50×72 主体；同时生成 256×256 大图和同剪影白色轮廓图，并在遗物类中覆盖 `loadLargeImg()`。首次 `clean package` 的编译、资源处理和 4/4 测试均完成，但游戏目录的 JAR 复制因权限被拒使 Maven 最终状态为失败；之后通过获批的直接复制安装相同产物。实机角色选择说明区和左上角遗物栏均显示正常，随后检测到玩家操作并立即停止窗口自动化。

## 真实命令与结果摘要

```text
java -version
  成功：1.8.0_504
mvn -version
  成功：Maven 3.9.16，Java 1.8.0_504
git clone https://github.com/Alchyr/BasicMod.git priest-prototype
  成功
mvn -DskipTests compile
  失败：默认 Maven 用户缓存位于受限的中文用户名路径
mvn "-Dmaven.repo.local=.m2" "-DskipTests" compile
  成功
mvn "-Dmaven.repo.local=.m2" test
  首次编译失败：误用 com.megacrit...ReflectionHacks；修正为 basemod.ReflectionHacks
  第二次依赖下载不足；联网重试后进入 Surefire
  第三次失败：forked JVM 无法访问中文沙箱临时路径
  配置 Surefire forkCount=0 后成功：4 tests, 0 failures
mvn "-Dmaven.repo.local=.m2" package
  成功；生成 target/priestprototype.jar 并复制到游戏 mods
.\jre\bin\java.exe -jar .\ModTheSpire.jar --mods basemod,stslib,priestprototype --skip-launcher --skip-intro
  沙箱内：Mod 初始化成功，Steam 原生 DLL 失败
  沙箱外：Steam API、全部 Mod、本地化、卡牌、遗物、THE_PRIEST 角色重建成功，保持运行至主动终止
```

没有修改 `desktop-1.0.jar`、没有删除其他 Mod、没有读取凭据或存档、没有上传创意工坊或推送远程仓库。

## 关键技术选择

- 不自行重写临时生命伤害补丁；复用并核验 StSLib，主动支付只封装字段修改。
- 不实例化任意敌人 Power 类；采用明确白名单和确定优先级。
- 不克隆任意 `AbstractMonster` 子类；使用单一可控敌方镜像，避免 Boss/召唤/阶段状态和胜利流程风险。
- 所有比例都集中在 `RuleMath`，便于不启动游戏的确定性回归测试。
- BaseMod 和 StSLib 只作为系统依赖，不打包进成品。

## 2026-10-13 V0.2 待测版

- 完整读取 `PRIEST_V02_CODEX_PROMPT.md` 和工作簿全部 7 个工作表，将它们作为唯一新规格。
- Git 基线为 `4af35de`，工作树干净；创建 `v0.2-candidate` 分支。
- 基线 `mvn clean test`：37 源文件、4/4 测试通过。
- 实施新版圣餐杯、5打3防+回响+烙印、25%/50% 分身和 5 单位上限。
- 以 `V02CardSpec` + `V02Card` 注册 70 个唯一卡牌 ID，效果依赖集中的临时生命、Power 白名单和分身服务，不用空效果或普通攻击代替。
- 最终 `mvn clean test`：46 主源文件、6/6 测试通过。
- `mvn package`：成功生成并安装 JAR；构建与安装副本 SHA-256 一致。
- 实际用游戏自带 JRE 启动 ModTheSpire；V0.2.0、74 张注册卡、遗物和 `THE_PRIEST` 加载成功，进程稳定进入主菜单阶段后主动结束。
- 未操作玩家存档，未修改游戏本体，未推送远程或发布创意工坊。

## 2026-10-14 V0.2.1 减益定向修复

- 确认工作树起始为干净的 `v0.2-candidate`，未覆盖现有修改。
- 反编译核对 `FrailPower` 和 `AbstractCreature.addBlock(int)`：原版脆弱的 `modifyBlock(0.75)` 不进入敌人格挡路径。
- 将减益计数从复制白名单拆分，新增 `DebuffCountService`；脆弱加入允许复制状态。
- 新增敌方脆弱格挡补丁，只修正新获得的正数格挡，不触碰已有格挡或玩家逻辑。
- 同甘共苦/荆冠改为使用单次 `ApplyPowerAction` 完成后的真实新增差值。
- 备份修复前 JAR：`releases/priestprototype-v0.2.0-pre-debuff-fix.jar`，SHA-256 `ECF1620073EDC0411112F4BD928125FBCA5C5A589872FC23FE5E8828B57E6E22`。
- 受限沙箱的默认 Maven 缓存首次无法联网；改用项目 `.m2` 后执行 `mvn "-Dmaven.repo.local=.m2" test`，50 个主源文件按 Java 8 编译，16/16 测试通过。
- `mvn "-Dmaven.repo.local=.m2" clean package` 成功，JAR 自动安装到游戏 `mods`；最终构建/安装副本 SHA-256 一致：`169AC74B12DAA2213ACB50709B67243C8F007357B7DFDD45A47684317AA52329`。
- 使用游戏自带 JRE 实际启动 ModTheSpire：V0.2.1 被识别，补丁注入/编译、Priest 初始化、本地化、444 张总卡库和 `THE_PRIEST` 重建成功。主菜单阶段后主动关闭，未继续操作存档。

## 2026-10-14 V0.2.1 分身意图定向修复

- 反编译核对 `AbstractMonster.init/createIntent/applyPowers/rollMove` 与 `SpawnMonsterAction`：出生流程不创建意图，而 `rollMove` 会消耗全局 `aiRng`。
- 将分身从固定单次攻击改为读取母体已有 `EnemyMoveInfo` 的安全快照；没有调用母体 AI，也没有增加随机数读取。
- 分身初始化时立即 `createIntent`；母体完成后续 `createIntent` 时再同步关联分身。
- 多段攻击保留段数，原有 25% 生命、50%/75% 攻击和 5 单位上限保持不变；特殊 Boss 意图统一未知等待。
- 修复前 JAR 备份为 `releases/priestprototype-v0.2.1-pre-intent-fix.jar`，SHA-256 `169AC74B12DAA2213ACB50709B67243C8F007357B7DFDD45A47684317AA52329`。
- 阶段测试与最终 `clean package` 成功：52 个主源文件按 Java 8 编译，20/20 测试通过；新 JAR 自动安装。
- 构建/安装 JAR SHA-256 一致：`39D5911DF7B867C4377E1BECBBC9C11E9D8605633625938E74DD0641B777D601`。
- 使用游戏 JRE 独立启动：ModTheSpire 识别 V0.2.1，新补丁编译、Priest 初始化、444 张卡与 `THE_PRIEST` 重建均成功；在主菜单阶段主动关闭。没有把本次结果冒充为战斗内意图验收。

## 2026-10-14 V0.2.1 篝火遮挡定向修复

- 根因：500×500 不透明肩部概念图被原版 renderShoulderImg 拉伸到 1920×1136；RestRoom 在画完 CampfireUI 后调用 AbstractRoom.render，再次绘制角色，覆盖选项。
- 修复：仅改 PriestCharacter，两个肩部槽使用已有透明 player.png，覆写篝火肩部绘制，保持比例并限制在左侧 600×760（乘 Settings.scale）；普通/隐藏阶段均适用，绘制颜色在 finally 中恢复。
- clean package 成功，原有 20/20 测试通过；自动安装后的 JAR 与构建副本一致。玩法类和资源逐项包内容校验未变。
- 游戏 JRE 启动：补丁编译、Priest 初始化、444 张总卡库及 THE_PRIEST 重建通过。Steam 原生依赖/初始化与控制台历史文件存在环境告警；未实际操作篝火，视觉和按钮交互仍待手动验收。
- 新 JAR SHA-256：DAF05A3E9D39373BECF029DFB308C7469D3268DF34685CC3827E31FB6705BBFA。
- 回滚备份：releases/priestprototype-v0.2.1-pre-campfire-fix.jar；SHA-256：39D5911DF7B867C4377E1BECBBC9C11E9D8605633625938E74DD0641B777D601。
- 完整原因、测试证据、限制与复核步骤见 [篝火修复报告](docs/V021_CAMPFIRE_FIX_REPORT.md)。

## 2026-10-14 V0.2.2 卡池增量更新

- 完整读取 `PRIEST_V022_CODEX_CHANGE_REQUEST.md` 与工作簿全部工作表，确认目标是 6 修改、8 新增、2 移除，正常候选池 76 张。
- 起始工作树仅含已完成的篝火遮挡修复；先以 `a02aeed fix: prevent campfire portrait overlap` 建立回滚基线，未覆盖用户修改。
- 第一阶段修改布道、汲取、圣痕、窃取祷言、传染、回敬；`mvn "-Dmaven.repo.local=.m2" test` 通过 23/23。
- 第二阶段加入叩首、圣锤、训诫、驱魔及安全正面 Power 移除接口；测试通过 24/24。
- 第三阶段加入夺取、净化、涤罪、圣灰。净化使用原版手牌选择和真实 Exhaust；涤罪在使用时快照；圣灰监听 `onExhaust`。
- 晨钟、虔敬从正常候选枚举删除，以 `SPECIAL` 兼容卡保留旧 ID/旧效果；旧稳定 JAR 备份为 `releases/priestprototype-v0.2.1-pre-v022.jar`，SHA-256 `DAF05A3E9D39373BECF029DFB308C7469D3268DF34685CC3827E31FB6705BBFA`。
- 阶段完整测试：56 个主源文件按 Java 8 编译，26/26 测试通过。Maven 首行的 `Access is denied.` 来自受限的默认缓存探测，显式项目 `.m2` 后构建成功，不是源码错误。
- 最终 `mvn "-Dmaven.repo.local=.m2" clean package` 成功：56 个主源文件、26/26 测试通过；JAR 自动安装到游戏 `mods`。
- 构建与安装副本 SHA-256 一致：`019796CBF793D54D84465768FAEBA20B74A6FEDC7B5DAD7DF1AFB325965031B0`。
- 使用游戏 JRE 独立启动后识别 `priestprototype 0.2.2`，补丁、本地化、452 张总卡库、圣餐杯和 `THE_PRIEST` 注册完成；现有牧师存档被判定有效。主菜单阶段主动终止，未把结果冒充战斗内验收。

## 2026-10-14 Open Testing 71 张卡迁移

- 完整读取 Open Testing Prompt、71 张工作簿四个工作表、`cards_71.json`、76→71 迁移说明和 45 项测试清单。
- 基线仓库为干净的 `faf6d3c`；JDK `1.8.0_504`，Maven `3.9.16` 且实际使用 Java 8。迁移前 `clean test` 为 26/26 通过。
- 正常候选池移出静修、供奉、铸像、集会、易位、夺取；新增祷击；实施 13 张既有卡的稀有度/类型/效果调整。
- 六张本次退池卡与晨钟、虔敬统一以 `SPECIAL` 兼容类保留旧 ID，不进入正常奖励池。
- 将脆弱从普通复制白名单移除，但保留通用减益计数、事件监听和敌人格挡削减，防止苦难之盾/荆冠回归。
- 补齐圣咏升级；其余 60 张“待定”升级继续只升级名称。
- 新增卡池总数、稀有度、类型、费用、退池/新增、祷击分段和脆弱复制边界测试。第一轮 `mvn "-Dmaven.repo.local=.m2" clean test` 成功，28/28 通过。
- 已将安装中的 V0.2.2 JAR 备份为 `releases/priestprototype-v0.2.2-pre-open-test.jar`，SHA-256 `019796CBF793D54D84465768FAEBA20B74A6FEDC7B5DAD7DF1AFB325965031B0`。
- 最终 `clean package` 成功，56 个主源文件与 7 个测试源文件按 Java 8 编译，28/28 测试通过，JAR 自动安装到游戏 `mods`。
- 游戏 JRE 独立启动识别 `priestprototype 0.3.0`；补丁编译、本地化、453 张总卡库、圣餐杯、`THE_PRIEST` 重建和现有牧师存档有效性检查均成功。主菜单初始化后主动停止，未执行逐卡战斗或篝火操作。
- 最终构建和安装 JAR 的 SHA-256 一致：`AFC7E129CBE461C10493E0A2BF9DEDFEC66BB9DAFC746597F5AC80C4909AA809`。

## 2026-10-15 镜像圣杯视觉与命中框重构

- 根因审计确认旧分身固定使用牧师 `player.png`、160×230 Hitbox 与母体右侧固定偏移，没有读取 Boss/敌人的真实 Hitbox。
- 新增 `MirrorLayout`：基于房间内实际 Hitbox 和血条/意图安全边距，在敌方半屏 18 个候选槽中确定性选位；多分身把既有圣杯作为障碍，保证独立点击区域。
- `MirrorMonster` 改为独立 184×184 圣杯绘制与固定 132×158 Hitbox；保留母体关系、状态、25% HP、50%/75% 伤害、5 单位上限、同源之痛、血亲和意图同步规则。
- 中文名称模板为“`母体名称`的镜像”，英文为 “Mirror of `mother name`”；增殖仍追溯原始母体名称。
- 生成原创透明圣杯 Sprite；用户反馈后将正式版重绘为黑铁/黑曜石杯体、紫黑魔焰和冷青轮廓光，第一版亮色源图保留供回滚。
- 新增布局测试：屏幕安全区、620×650 大型 Boss 避让、4 个镜像圣杯互不重叠。`clean test` 与 `clean package` 均为 31/31 通过。
- 旧 0.3.0 JAR 备份为 `releases/priestprototype-v0.3.0-pre-mirror-chalice.jar`，SHA-256 `AFC7E129CBE461C10493E0A2BF9DEDFEC66BB9DAFC746597F5AC80C4909AA809`。
- 游戏 JRE 独立启动识别 `priestprototype 0.3.1`；补丁编译、本地化、453 张总卡库、圣餐杯与 `THE_PRIEST` 初始化成功。当前环境无法操作原生游戏窗口，因此大型 Boss、多圣杯逐个点击和战斗动画保持人工待测。
- 最终构建与游戏 `mods` 安装副本 SHA-256 一致：`DED9147E73BFEE2D9714962275316EF01ED723B8D0502D1773978CA1A097F994`；暗黑 Sprite SHA-256 为 `C350621FB9F0FE31DFF23333ECBC53A7E4556988884F560C5E1F2133262A82E8`。

## 2026-10-15 0.4.0 最终 71 张权威设计

- 先完整读取工作簿 6 张工作表及 Prompt、JSON、CSV、升级矩阵、迁移和验收文件；10 个开发包文件哈希与 `SHA256SUMS.txt` 全部一致。
- Git 基线 `21fe4da`、工作树干净；备份 0.3.1 JAR 为 `releases/priestprototype-v0.3.1-pre-final-card-design.jar`。
- 实施预祷，退池止息并保留 `SPECIAL` ID，更新布道/汲取/引渡/弑亲，完成 71 张全部升级、回响 4→6、圣餐杯每战 +6。
- 复核时发现缄默之誓仍是旧的“只停止攻击”语义，修正为整回合不行动；镜像圣杯其余数值不变。
- `mvn "-Dmaven.repo.local=.m2" clean test`：58 个主源文件、9 个测试源文件，35/35 通过。首次受限环境 `clean package` 在生成 JAR 后因游戏目录覆盖权限返回失败；获批后重新执行完整 `mvn package`，JSON 验证、35/35 测试、打包和自动安装均 `BUILD SUCCESS`。
- 实际启动 ModTheSpire：识别 0.4.0，加载 454 张总卡库，角色选择页显示牧师和圣餐杯 +6/+2 说明，新测试档初始牌日志为 5 打击+3 防御+回响+烙印。
- 用户在开局事件后按 Esc 停止电脑操作；立即终止 UI 自动化，未将战斗、篝火或整局标记为通过。
- 0.4.0 最终 JAR SHA-256：`FC0E064CA3E8AF444B9C8AC5BB81E6C38D0A9C28D3F5CC3E8524EF7C39A6510F`；`target`、`releases` 与游戏 `mods` 三份文件一致。

## 2026-10-15 0.4.1 Boss 遗物替换崩溃修复

- 用户完成第一幕并选择众生圣杯时游戏崩溃。实际日志栈为 `ConcurrentModificationException`，发生于 `OverlayMenu.update` 遍历玩家遗物栏期间。
- 根因是 `UniversalChalice.onEquip()` 同步调用 `AbstractPlayer.loseRelic()`；该方法移除并重新组织遗物列表，破坏了原版 UI 当前迭代器。
- 新增 `RelicReplacementService`：`onEquip()` 仅登记替换请求，BaseMod `PostUpdateSubscriber` 在当前 UI 更新结束后安全移除圣餐杯；同时可修复意外同时持有两件圣杯的存档。
- `clean test` 与完整 `package` 均成功，36/36 自动测试通过。
- 实际加载原崩溃存档成功触发安全替换日志并进入第二幕，未再次崩溃；没有调整遗物数值或其他玩法规则。
- 0.4.1 构建、交付和游戏安装副本 SHA-256 一致：`9C7F4CB9BD7FE58F8D46095EA3204E19D30549C627D79FAEBA22B6AFBDED244C`。

## 2026-10-19 0.4.2 / 0.4.3 更新包合入

- 完整读取 `updates/outputs` 中 0.4.3 实现指令、敏捷与 THP 规格、THP 路径报告、0.4.2 Buff/Debuff 报告、变更清单和未改写工作簿。
- 更新包 6 个外层文件哈希全部匹配；当前未提交源码逐项匹配 0.4.2 与 0.4.3 manifest 的 after 哈希，无半合并或冲突。
- 0.4.2 增加仪式、多层护甲、蜷缩、怪物再生、金属化的牧师适配，并开放脆弱复制/转移/反射等路径。
- 0.4.3 将敏捷与祝福集中到 `TemporaryHpService.previewGain`，每个正基础获得事件只应用一次；卡牌、遗物基础数值不改。
- `mvn -o -f pom-build.xml "-Dmaven.repo.local=.m2" clean package` 成功，66/66 自动测试通过。40 个 THP gain 调用统一进入服务，JAR 不含测试类。
- 安装 0.4.3 后独立启动 ModTheSpire，补丁编译、本地化、454 张卡、两件遗物、牧师角色与既有存档均初始化成功；未执行 G01–G15 战斗内验收。

## 2026-10-20 0.4.4 最新 71 张卡池迁移

- 用户确认继续更改卡池后，以 `updates/outputs/牧师卡牌设计_最终版_原表未改.xlsx` 的 71 行卡牌总表作为权威来源；此前 0.4.3 阶段“不修改卡牌”的边界由本次明确授权取代。
- 移入祷读、虔诚、圣启、增福、连环祷、疾祷、寻诫、千言、重温。对应九张旧牌保留原 ID 并注册为 `SPECIAL`，兼容旧存档但不进入奖励池。
- 完成圣痕、预祷、祷击、圣怒、窃取祷言、审讯的数值或升级差异；新增抽牌堆顶三选一、增益翻倍、第五张牌触发以及弃牌堆置顶动作。
- 新增只读审计工具 `tools/audit_card_pool.py`。实跑结果：71/71，中文名、稀有度、类型、费用和顺序逐行匹配；分布 19/33/19、23/33/15、9/41/16/5。
- 第一轮编译发现 `ChooseOneAction` 实际位于 `actions.watcher`，核对游戏 JAR 后修正包名；随后离线 `clean package` 成功，68/68 自动测试通过。
- 构建、release 与游戏安装副本 SHA-256 均为 `5CC98C1527CEC9AE9071A916029C23BF8BA335D2B16DEF9E24E7E02EEE4F085E`；0.4.3 已备份为 `releases/priestprototype-v0.4.3-pre-cardpool-migration.jar`。
- 独立启动 ModTheSpire，0.4.4 补丁、本地化、463 张全局卡库、遗物、牧师角色与既有存档初始化成功；未执行本轮卡牌的逐张战斗内验收。

## 2026-10-22 0.4.5 净化临时生命修复

- 用户报告净化打出并选牌后无法恢复临时生命。对照原版 `ExhaustAction` 字节码确认：选择界面会把选中牌暂时移出手牌；自定义动作额外检查 `player.hand.contains(card)`，导致合法选择永远不计入成功消耗。
- 删除错误成员检查，改为以 `selectedCards` 为权威并调用原版 `moveToExhaustPile`；临时生命仍统一通过 `TemporaryHpService.gain` 结算。
- 新增选择解析器与两项无图形环境回归测试。最初两版测试夹具因初始化原版图形静态字段失败，随后缩小到纯选择解析单元；最终全套 70/70 通过。
- 离线 `clean package` 成功：66 个主源文件、15 个测试源文件，JSON 校验与 70/70 自动测试全部通过。
- 0.4.4 安装版已备份为 `releases/priestprototype-v0.4.4-pre-purification-fix.jar`；0.4.5 交付版为 `releases/priestprototype-v0.4.5-purification-fix.jar`。
- 构建、release 与游戏安装副本 SHA-256 均为 `648DDD9F5B05AB70D63CA64508C2BBCDBB365E8455251B65DE8D4E89BF021A8B`。
- 独立启动 ModTheSpire 成功识别并加载 0.4.5，卡库、遗物、牧师角色和既有存档初始化完成；未进入战斗手动打出净化，故该交互仍保留为待测。

## 2026-10-24 0.4.6 牧师专属药水

- 审计 `updates/outputs` 中的药水报告、源码 ZIP、变更清单和校验值；当前工作树 13 个增量文件全部匹配 ZIP 内 after 哈希。
- 新增圣油与镜心药剂、独立 `PriestPotionService`、中英文文本、64×64 透明标记及无图形回归场景；既有 71 张卡和玩法数值未改。
- 圣油先快照敏捷/祝福并加入临时生命动作，再以原生 `RemoveSpecificPowerAction` 清除减益；镜心在任何动作入队前快照玩家、敌人列表和各敌人状态，避免递归及并发变化。
- 首轮 0.4.5 基线离线 `clean package` 成功：69 个主源文件、17 个测试源文件，71/71 顶层测试及药水内部 9/9 场景全部通过。
- 版本提升为 0.4.6 后再次离线 `clean package` 成功，交付并安装 `releases/priestprototype-v0.4.6-priest-potions.jar`；三份 JAR SHA-256 均为 `2F15185ADE1963E063454A69C091E545F050E3B34F5665064FAE72F018BB25AE`。
- 独立启动 ModTheSpire 成功加载 0.4.6。游戏内药水研究所实际显示圣油（普通）与镜心药剂（稀有）的中文名称、说明和图标，日志确认两个自定义 ID 被构造；没有进入或修改现有存档。
- 尚未在战斗中饮用药水，真实动作执行、人工制品和第三方 Mod 联调仍保留为手动验收项。

## 2026-10-30 旧版卡牌图鉴与本地化清理

- 以实际注册逻辑反查双语 `CardStrings.json`：现行卡池应为 71 张可获取牌加 4 张基础牌；原文件各有 106 项，包含 31 项已淘汰文本。
- `receiveEditCards` 改为仅注册 `inRewardPool=true` 的 71 张现行卡，并移除 9 张兼容旧牌的独立注册；删除 14 个不再使用的旧卡类。
- 中英文卡牌 JSON 各清理至精确的 75 项；保留现行 `SoulSeize`、`PenanceV02`、`HolyLightV02` 等名称相近但仍有效的卡牌。
- 新增“注册卡 ID 与两份本地化键完全一致”回归测试；旧测试中对已淘汰 `HolyLight` 类的引用改为现行 `DyingPrayer` 测试卡。
- 首次 `mvn clean test package` 在旧测试编译阶段发现 `HolyLight` 引用并失败；修复后又发现本地化资源过滤与测试正则不一致，逐项修正。最终干净构建成功：55 个主源文件、17 个测试源文件、72/72 测试通过。
- 生成 `target/priestprototype.jar` 并自动安装到游戏 `mods`；两份 SHA-256 均为 `AF733D93863273202557CD562A8455C2E151C29799A0D2E60D5D8864B190560C`。上一版仍保留在 `releases/priestprototype-v0.4.6-priest-potions.jar`。
- 使用游戏自带 JRE 和 ModTheSpire 实际启动成功；日志确认全局卡库由原 463 张降至 445 张（原版 370 + 牧师 75）。进入卡牌图鉴的 `The Priest` 页，从顶部拖动至最底部，确认 15 行 × 5 张共 75 张，旧版被替换卡牌未再出现。测试后正常关闭游戏，日志记录 `Clean shutdown successful`；仅有与本 Mod 无关的 BaseMod 控制台历史文件缺失提示。

## 2026-11-30 金发牧师立绘

- 以用户新图提取朝右的透明站姿，并生成对应的横卧倒地姿态。资源脚本的 `-CharacterPortraitsOnly` 模式仅输出战斗及篝火共用图、选角肖像和倒地图。
- 站姿使用 300×380 透明画布，约 270 像素高，脚底与旧版对齐。倒地图沿用 512×512 透明画布和原落地点。
- `mvn -B -o -f pom-build.xml "-Dmaven.compiler.release=8" clean package` 成功，72 项测试通过。三份新贴图与包内资源逐个校验一致，JAR 安装到本地游戏。
- 用游戏自带 JRE 启动，在既有战斗中确认新站姿面向右侧怪物；直接退出，存档文件时间戳无变化。选角与倒地贴图已检查并验证打包，尚未在对应游戏画面复验。

## 2026-11-30 镜像圣杯重绘

- 敌方镜像圣杯采用新牧师手持杯的深杯身、短柄和圆底，搭配黑铜与紫雾。512×512 透明纹理在原有绘制比例下的可见尺寸约为 83×167 像素。
- `mvn -B -o -f pom-build.xml "-Dmaven.compiler.release=8" clean package` 成功，72 项测试通过。核对包内贴图与源文件一致后安装到本地游戏。
- 用独立游戏副本进入三教徒战斗。通过 BaseMod 控制台添加并打出回响，新圣杯随即显示独立血条和强化意图。以祷击点选杯身并成功命中，血量由 13 降至 4。
