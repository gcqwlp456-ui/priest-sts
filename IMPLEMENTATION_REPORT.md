# Priest Prototype 0.4.4 最新 71 张实施报告

## 0.4.4 增量迁移

- 已把更新包工作簿中的 9 张新牌和 6 项共享牌效果/升级差异落到代码与中英文本；正常奖励池仍精确为 71 张。
- 九张对应旧牌保留 `SPECIAL` ID 兼容旧存档；初始牌组、两件圣杯遗物、临时生命、镜像圣杯、Debuff、篝火 UI 与 Boss 遗物修复保持。
- 祷读、圣启、增福、连环祷、疾祷、寻诫、千言、重温均有实际动作/能力实现，不使用占位攻击代替。
- 最新自动测试、打包、加载与哈希结果见 `TEST_REPORT_OPEN_TEST.md`；逐张战斗验收仍单独标记，未以编译成功冒充。

## 完成范围

- 在现有工程增量实现最终 71 张设计，没有重建项目。
- 正常卡池保持 71 张：普通 19、罕见 33、稀有 19；攻击 23、技能 33、能力 15；基础费用分布 0/1/2/3 为 9/41/16/5。
- 九张本轮替换旧牌退出奖励池并保留 `SPECIAL` 旧 ID；九张新牌使用独立稳定 ID。
- 71 张基础元数据与更新包权威表逐行一致，本轮涉及的基础与升级效果均落到实际代码。
- 回响升级 4→6；初始牌组仍为 5 打击、3 防御、回响、烙印。
- 圣餐杯新增每战开始 +6，并保留每回合 +2；众生圣杯与 50%/75% 分身倍率保持。
- 保留镜像圣杯、意图同步、敌方脆弱、通用 Debuff 计数和篝火 UI 修复；缄默之誓继续完全停止分身行动。
- 中英文卡牌、Power 与遗物文案同步最终数值；所有 JSON 通过构建验证。

## 182 项验收口径

- 142 项逐卡基础/升级：71 个唯一注册 ID、中文名称集合、稀有度/类型/费用分布和全部效果分支已完成静态对照；真实战斗逐张验收仍为 0/142，不能以编译替代。
- 40 项核心机制：已有自动化覆盖卡池分布、Debuff 种类/层数、敌方脆弱、预祷单段/多段/非攻击、镜像生命/伤害/意图/布局、起始遗物常量和资源数学；其余涉及 UI、战斗时序、整局流程的项目列入手动计划。
- 自动化测试最终数量、构建结果、实际加载结果和哈希在最终打包后写入 `TEST_REPORT_OPEN_TEST.md`。

## 主要修改文件

- `src/main/java/priestprototype/cards/V02Card.java`
- `src/main/java/priestprototype/cards/V02CardSpec.java`
- `src/main/java/priestprototype/cards/LegacyRemovedCard.java`
- `src/main/java/priestprototype/cards/Echo.java`
- `src/main/java/priestprototype/core/MonsterIntentService.java`
- `src/main/java/priestprototype/core/PowerCopyService.java`
- `src/main/java/priestprototype/core/RuleMath.java`
- `src/main/java/priestprototype/powers/PriestPower.java`
- `src/main/java/priestprototype/relics/SacramentalChalice.java`
- `src/main/java/priestprototype/monsters/MirrorMonster.java`
- 中英文 `CardStrings.json`、`PowerStrings.json`、`RelicStrings.json`

## 明确未宣称完成的验证

- 尚未在真实战斗中逐张打出 71×2 个版本。
- 尚未完成含精英、篝火和 Boss 的整局回归。
- 日文没有人工翻译，使用英文回退。
- 特殊 Boss 意图和非标准分辨率下的多圣杯点击仍需人工确认。
