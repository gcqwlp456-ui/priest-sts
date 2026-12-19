# Priest Prototype V0.2.1 减益机制修复报告

日期：2026-10-14

## 原因

`苦难之盾` 调用的 `PowerCopyService.debuffKinds` 是由“允许复制的减益快照”数量间接实现的。V0.2 白名单没有 `FrailPower`，所以玩家身上即使有脆弱，计数仍为 0。这是把“是否适合复制”与“是否是有效减益”混为一条规则造成的。

原版 `FrailPower.modifyBlock` 只在玩家的卡牌格挡计算中生效，敌人通过 `AbstractCreature.addBlock(int)` 获得格挡时不会调用它。因此仅把原版脆弱 Power 挂到敌人身上，只会有图标和持续时间，没有真实格挡削减。

## 修复

- 新增 `DebuffCountService`，以当前 Power 的 `DEBUFF` 类型为主计数，按 ID 去重，不区分自我或敌方施加。
- 脆弱、虚弱、易伤可同时分别计数；同一减益 1 层和 3 层均只算一种。
- 排除层数为 0 的失效状态以及 No Draw、Draw Reduction、Entangle、Confusion、Hex 等牌组/内部状态。
- 钉刑、苦难之盾、殉道、共罪及其他“按减益种类/层数”的卡共用该工具；赎罪也从同一份有效减益 ID 集合移除并计数。
- 在允许复制白名单中增加脆弱，使回敬、传染、镜像祷言、共感、易位、同甘共苦、赎罪和共罪按各自规则处理它。
- 敌人使用原版 `FrailPower` 保持视觉与衰减语义，补丁只修正敌人新获得格挡的数值。
- 同甘共苦改为根据单次 `ApplyPowerAction` 完成后的实际层数差复制，防止人工制品抵消和连续叠层造成假触发/重复触发。

## 已执行验证

`mvn "-Dmaven.repo.local=.m2" test`：16/16 通过，Java 8 目标编译成功，JSON 校验成功。`clean package` 同样成功，新 JAR 已安装到游戏 `mods`。

使用 `<game>\jre\bin\java.exe -jar ModTheSpire.jar --skip-launcher --skip-intro --mods basemod,stslib,priestprototype` 实际启动：ModTheSpire 识别 V0.2.1，补丁注入和编译成功，Priest 初始化、卡库和角色重建成功。最终构建与安装副本 SHA-256 均为 `169AC74B12DAA2213ACB50709B67243C8F007357B7DFDD45A47684317AA52329`。

自动用例验证了：

- 脆弱 1 层与 3 层都是 1 种。
- 脆弱+虚弱+易伤是 3 种，对苦难之盾分别对应 4/8/12 临时生命的计数基础。
- 无减益时为 0 种；状态来源不影响计数。
- 脆弱已进入复制快照。
- 敌人无脆弱获得 10 格挡仍为 10；有脆弱时为 7；11 格挡为 8。

## 游戏内复测步骤

1. 用 BaseMod 控制台把 `priestprototype:SufferingShield`、`Retort`、`MirrorPrayer`、`SharedMisery` 加入手牌。
2. 让玩家分别持有 1/3 层脆弱，确认苦难之盾都只获得 4 临时生命。
3. 叠加虚弱和易伤，确认获得 8/12 临时生命。
4. 用回敬或镜像祷言把脆弱复制给会获得格挡的敌人；先记录已有格挡，再触发一次新增 10 格挡。
5. 确认旧格挡不变、新增值为 7；脆弱衰减消失后新增 10 恢复为 10。
6. 逐张确认传染、共感、易位、赎罪、殉道、共罪的脆弱复制/交换/移除/计数。

上述游戏内步骤尚未由本轮自动化完成，不声称已通过。
