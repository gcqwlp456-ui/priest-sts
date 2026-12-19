# Priest Prototype V0.2.2 卡池变更记录

本批为现有 V0.2.1 工程的增量更新。初始属性、初始牌组、遗物、临时生命、分身数值与此前 Bug 修复均未改动。

## 修改 6 张旧牌

| 卡牌 | Card ID | V0.2.2 实现 |
|---|---|---|
|布道|`priestprototype:Sermon`|1费：2临时生命 + 每名存活敌人2；升级为3+每敌3。|
|汲取|`priestprototype:Drain`|1费：2临时生命 + 目标每种有效减益3；升级为3+每种4，按种类不按层数。|
|圣痕|`priestprototype:Stigmata`|1费攻击：5基础伤害，固定2临时生命；目标有减益再得2。|
|窃取祷言|`priestprototype:StealPrayer`|1费：先得3临时生命，再按稳定顺序复制目标1个安全增益。|
|传染|`priestprototype:Contagion`|1费：先得3临时生命，再把目标全部安全减益复制给其他存活敌人。|
|回敬|`priestprototype:Retort`|1费：先得3临时生命，再复制自身1种安全减益；升级复制前2种不同减益。|

## 新增 8 张牌

| 卡牌 | Card ID | 稀有度/类型/费用 | 实现 |
|---|---|---|---|
|叩首|`priestprototype:Kowtow`|普通/攻击/1|7基础伤害，抽1。|
|圣锤|`priestprototype:HolyHammer`|普通/攻击/2|14基础伤害。|
|训诫|`priestprototype:Admonition`|普通/攻击/2|12基础伤害，施加2虚弱。|
|夺取|`priestprototype:Seize`|普通/技能/1|快照目标首个合法增益的类型与层数，随后移除并复制；没有合法增益时不可使用。|
|净化|`priestprototype:Purification`|普通/技能/0|选择并真实消耗一张其他手牌，成功后得4临时生命。|
|驱魔|`priestprototype:Exorcism`|罕见/攻击/1|9基础伤害，移除目标全部合法增益。|
|涤罪|`priestprototype:Absolution`|罕见/技能/1|快照并消耗当前手牌全部状态/诅咒；每张得4临时生命并抽1。|
|圣灰|`priestprototype:HolyAsh`|罕见/能力/1|每次真实 Exhaust 获得3临时生命。|

上述 8 张牌的升级均按设计表保留“待定”：代码允许升级卡名，但不擅自增加数值。

## 删除 2 张正常候选牌

- `priestprototype:MorningBell`（晨钟）
- `priestprototype:Devotion`（虔敬）

两者已从 `V02CardSpec` 正常卡池枚举移除。为降低旧存档缺失 Card ID 的风险，仍以 `SPECIAL` 稀有度兼容卡注册并保留旧效果；不会加入正常奖励池。

## 安全边界

夺取与驱魔复用同一正面白名单：力量、敏捷、金属化、人工制品、再生、荆棘、无实体。人工制品明确允许；无敌、分裂、复活、生命链接、仆从、阶段转换和其他未知 Power 均被跳过。

## 主要源码

- 卡池与效果：`src/main/java/priestprototype/cards/V02CardSpec.java`、`V02Card.java`
- 旧存档兼容：`src/main/java/priestprototype/cards/LegacyRemovedCard.java`
- 消耗动作：`src/main/java/priestprototype/actions/ExhaustChosenCardForTempHpAction.java`、`ExhaustStatusCurseAction.java`
- 圣灰：`src/main/java/priestprototype/powers/PriestPower.java`
- 状态白名单：`src/main/java/priestprototype/core/PowerCopyService.java`
- 双语文本：`src/main/resources/priestprototype/localization/{zhs,eng}`
