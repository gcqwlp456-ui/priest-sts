# Priest | Slay the Spire Character Mod

**A custom character built around Temporary HP, status manipulation, and enemy mirrors.**

**《杀戮尖塔》原创角色模组——牧师**

[Steam Workshop / 创意工坊](https://steamcommunity.com/sharedfiles/filedetails/?id=3827622880) · [下载 v1.0.0 / Download JAR](https://github.com/gcqwlp456-ui/priest-sts/releases/download/v1.0.0/priestprototype.jar)

| Game / 游戏 | Languages / 语言 | Cards / 卡牌 |
|---|---|---|
| Slay the Spire · 12-18-2022 | 简体中文 / English | 71 collectible + 4 starter / 71 张奖励牌与 4 种初始牌 |

---

## English

### About

**Priest** is a custom playable character for *Slay the Spire*. The character includes a 71-card collectible reward pool, separate starter cards, two character relics, two character-exclusive potions, and a combat system centered on Temporary HP.

Instead of relying mainly on traditional Block, the Priest uses Temporary HP as both a defensive reserve and a cost for powerful effects. The character rewards careful reading of enemy intentions, deliberate manipulation of buffs and debuffs, and thoughtful decisions about when to preserve or spend resources.

### Core mechanics

#### Temporary HP

Damage is resolved in the order **Block → Temporary HP → normal HP**. Temporary HP persists between turns and can also be paid to enable card effects, draw cards, gain energy, heal, or deal damage. Paying Temporary HP is not treated as taking attack damage.

Dexterity modifies supported Temporary HP gains for the Priest, while Blessing provides an additional positive modifier. This makes Dexterity relevant to both conventional Block and the character's primary defensive resource.

#### Buff and debuff manipulation

The Priest can copy selected enemy buffs, spread supported debuffs, and turn negative statuses into resources or damage. Unsafe boss powers, phase transitions, resurrection mechanics, summons, and similar special behaviors are excluded from copying.

Enemies can receive Frail. While Frail is active, newly gained enemy Block is reduced by 25%, rounded down; existing Block is not retroactively changed.

#### Mirror Chalices

The Priest can create hostile mirror entities linked to existing enemies. Mirrors are independent enemy targets with their own HP, statuses, hitboxes, turns, and death handling. They participate in enemy-count effects and can create additional tactical opportunities and risks.

Mirrors use a dedicated chalice sprite and a safe intent-synchronization layer for supported attack, multi-hit, defense, buff, debuff, and common mixed intentions. They do not clone a monster's complete AI or dangerous boss-specific behavior.

### Content

- **71 collectible cards**: 19 Common, 33 Uncommon, and 19 Rare. Starter cards and retired save-compatibility IDs are registered separately and are not part of this reward pool.
- Individual upgrade behavior for every collectible card.
- Temporary HP acquisition, persistence, payment, and damage absorption.
- Buff and debuff copying, spreading, counting, and removal.
- Hostile Mirror Chalices with source relationships and synchronized supported intentions.
- Two character relics:
  - **Sacramental Chalice**, the starting relic.
  - **Chalice of All Beings**, a boss relic that replaces the starter safely and strengthens mirror damage.
- Two Priest-exclusive potions:
  - **Holy Oil (Common):** Gain 12 base Temporary HP, modified by Dexterity and Blessing, then remove all your debuffs.
  - **Mirrorheart Potion (Rare):** Copy all current transferable player debuffs to each living enemy, then copy eligible buffs from each living enemy to the player. Original powers remain and special mechanics are excluded.
- Simplified Chinese and English localization for the playable character, cards, powers, relics, potions, and related UI text.

### Release notes

- The full project builds successfully and its automated test suite passes, but automated tests are not a substitute for every in-game interaction.
- Both potions have been verified in the in-game potion compendium. Their complete combat interaction matrix, including third-party status mods, remains part of open testing.
- Unsupported or dangerous monster intentions use a safe non-attacking fallback instead of copying the original AI.
- All 75 cards have standard and high-resolution art. This release includes black and gold frames, energy orbs, distinct power icons and a new character selection background.

### Requirements

- *Slay the Spire* for Steam, tested against game build `12-18-2022`.
- The JAR targets Java 8. Building from source uses JDK 25 and Maven with `mvn -f pom-build.xml package`.
- [ModTheSpire](https://steamcommunity.com/sharedfiles/filedetails/?id=1605060445)
- [BaseMod](https://steamcommunity.com/sharedfiles/filedetails/?id=1605833019)
- [StSLib](https://steamcommunity.com/sharedfiles/filedetails/?id=1609158507)

### Installation

#### Manual installation

1. Install ModTheSpire, BaseMod, and StSLib.
2. Copy the released Priest JAR into the game's `mods` directory.
3. Enable BaseMod, StSLib, and Priest in ModTheSpire.
4. Launch the game and select **The Priest** on the character-selection screen.

On Windows, if Steam's **Play With Mods** option cannot connect, launch ModTheSpire directly from the game directory:

```powershell
.\jre\bin\java.exe -jar .\ModTheSpire.jar
```

### Feedback and bug reports

Feedback on card balance, combat pacing, status interactions, mirror behavior, and unexpected bugs is welcome.



When reporting a bug, include the relevant card, relic, potion, or enemy; the actual and expected behavior; and reproducible steps when possible.

### Development, licenses, and credits

Priest is an independently designed fan-made character project developed with AI-assisted programming tools. Its character concept, card mechanics, card-pool structure, and gameplay direction were created for this project.

The project was built from [Alchyr's BasicMod](https://github.com/Alchyr/BasicMod) and uses the Slay the Spire modding ecosystem, including ModTheSpire, BaseMod, and StSLib. BasicMod is distributed under the MIT License; its original copyright and license notice remain in [LICENSE](LICENSE).

Some source icons are by **Lorc** from [Game-icons.net](https://game-icons.net/) and are used under [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/). The complete attribution and list of modified icons are retained in [assets/sources/game-icons/LICENSE.md](assets/sources/game-icons/LICENSE.md).

*Slay the Spire* and its original assets belong to their respective rights holders. Priest is an unofficial fan-made modification and is not affiliated with or endorsed by Mega Crit.

---

## 简体中文

### 项目介绍

**牧师（Priest）** 是为《杀戮尖塔》制作的原创可游玩角色 Mod。角色拥有 71 张可获取卡牌组成的奖励卡池、独立的初始牌、两件职业遗物、两瓶职业专属药水，以及围绕临时生命展开的战斗系统。

不同于主要依靠传统格挡进行防御的角色，牧师将临时生命同时作为防御储备与强力效果的支付资源。玩家需要观察敌人意图，操纵双方的增益与减益，并决定何时保存或消耗手中的资源。

### 核心机制

#### 临时生命

伤害按照 **格挡 → 临时生命 → 普通生命** 的顺序结算。临时生命能够跨回合保留，也可以用于支付卡牌效果、抽牌、获得能量、治疗或造成伤害。主动支付临时生命不视为受到攻击伤害。

敏捷会修正牧师通过受支持路径获得的临时生命，祝福则提供额外的正向修正。因此敏捷同时与传统格挡和牧师的主要防御资源产生联系。

#### 增益与减益操纵

牧师可以复制敌人的部分增益、传播受支持的减益，并将负面状态转化为资源或伤害。Boss 无敌、阶段转换、复活、召唤和其他危险的特殊机制不会进入复制范围。

敌人可以受到具有实际效果的脆弱。脆弱生效期间，敌人新获得的格挡减少 25%，向下取整；已经获得的格挡不会被追溯修改。

#### 镜像圣杯

牧师可以制造与已有敌人关联的敌方镜像单位。镜像是独立的敌方目标，拥有自己的生命、状态、命中框、行动与死亡流程，也会参与按敌人数量计算的效果。

镜像统一使用圣杯立绘，并通过安全的意图同步层支持攻击、多段攻击、防御、强化、减益和常见复合意图。镜像不会完整克隆母体 AI，也不会执行危险的 Boss 专属行为。

### 游戏内容

- **71 张可获取卡牌**：19 张普通、33 张罕见、19 张稀有。初始牌与用于旧存档兼容的退池 ID 单独注册，不计入该奖励卡池。
- 每张可获取卡牌均有独立升级效果。
- 临时生命的获得、跨回合保留、主动支付和伤害吸收。
- 增益与减益的复制、传播、计数和移除。
- 具有母体关联和安全意图同步的敌方镜像圣杯。
- 两件职业遗物：
  - **圣餐杯**：初始遗物。
  - **众生圣杯**：安全替换初始遗物并强化镜像伤害的 Boss 遗物。
- 两瓶牧师专属药水：
  - **圣油（普通）**：获得 12 点基础临时生命，受敏捷与祝福修正，随后移除自身的全部减益。
  - **镜心药剂（稀有）**：将玩家当前所有可传播减益复制给每个存活敌人，再将每个存活敌人的可复制增益复制给玩家。原有状态保留，特殊机制除外。
- 角色、卡牌、能力、遗物、药水和相关 UI 文本均提供简体中文与英文资源。

### 版本说明

- 项目可以完整构建，现有自动化测试已经通过；但自动化测试不能替代所有游戏内交互验证。
- 两瓶药水已经在游戏内药水图鉴中完成显示验证；包括第三方状态 Mod 在内的完整战斗组合仍属于开放测试范围。
- 不支持或危险的怪物意图会使用安全的非攻击等待行为，不会直接复制原始 AI。
- 75 张卡均有独立普通与高清插画，配套黑金卡框、能量球、能力图标与新版选角背景。

### 运行要求

- Steam 正版《杀戮尖塔》，已测试游戏版本 `12-18-2022`。
- 成品 JAR 兼容 Java 8。源码构建使用 JDK 25 和 Maven，执行 `mvn -f pom-build.xml package`。
- [ModTheSpire](https://steamcommunity.com/sharedfiles/filedetails/?id=1605060445)
- [BaseMod](https://steamcommunity.com/sharedfiles/filedetails/?id=1605833019)
- [StSLib](https://steamcommunity.com/sharedfiles/filedetails/?id=1609158507)

### 安装方法

#### 手动安装

1. 安装 ModTheSpire、BaseMod 和 StSLib。
2. 将发布的牧师 JAR 文件复制到游戏的 `mods` 文件夹。
3. 在 ModTheSpire 中启用 BaseMod、StSLib 和牧师。
4. 启动游戏，在角色选择界面选择**牧师**。

Windows 环境下，如果 Steam 的“使用 Mod 启动”无法连接，可以从游戏根目录直接启动 ModTheSpire：

```powershell
.\jre\bin\java.exe -jar .\ModTheSpire.jar
```

### 问题反馈

欢迎反馈卡牌平衡、出牌节奏、状态结算、镜像行为和其他异常问题。



提交 Bug 时，请尽量提供相关卡牌、遗物、药水或敌人，实际表现与预期表现，以及能够稳定复现问题的步骤。

### 开发说明、许可证与鸣谢

牧师是一项独立设计的粉丝原创角色项目，开发过程中使用了 AI 辅助编程工具。角色概念、卡牌机制、卡池结构和主要玩法方向均围绕本项目进行设计。

本项目以 [Alchyr 的 BasicMod](https://github.com/Alchyr/BasicMod) 为基础，并使用 ModTheSpire、BaseMod 和 StSLib 等《杀戮尖塔》Mod 工具。BasicMod 采用 MIT 许可证，原始版权与许可声明保留在 [LICENSE](LICENSE) 中。

部分源图标由 **Lorc** 创作，来自 [Game-icons.net](https://game-icons.net/)，并依据 [CC BY 3.0](https://creativecommons.org/licenses/by/3.0/) 使用。完整署名和修改后的图标清单保留在 [assets/sources/game-icons/LICENSE.md](assets/sources/game-icons/LICENSE.md) 中。

《杀戮尖塔》及其原始素材的权利归相应权利人所有。牧师是非官方粉丝创作 Mod，与 Mega Crit 不存在官方合作或授权关系。

---

**Priest v1.0.0 — The battlefield is your resource.**

**牧师 v1.0.0 —— 让战场本身成为资源。**
