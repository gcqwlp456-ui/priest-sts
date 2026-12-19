# 《牧师》0.4.3 THP路径审计与测试报告

日期：2026-10-19（香港时间）。

## 结论

在0.4.2现有源码的工作副本完成增量实现，使用本机JDK8、Maven 3.9.16、游戏、ModTheSpire、BaseMod、StSLib依赖离线编译并打包成功。全套自动测试66项通过，0失败、0错误、0跳过。本轮新增15项，包含14项THP服务/来源回调场景和1项敏捷说明补丁的真实字节码注入检查。

未启动游戏进行实战验收，未把JAR安装到Steam，未发布Workshop。没有验证所有第三方Mod组合。

## 基线

- 原工程：`<project>`。读取的是包含0.4.2未提交修改的当前文件，而非仅Git HEAD。
- 实现与编译副本：本聊天 `work/priest-prototype`。
- 原表：最新附件《牧师卡牌设计_最终版(2).xlsx》，71张、哈希 `4999e2dab50eb94203363f66681e2b584c93b142dd24436daa0d862dc20e9987`。
- 上一版依据：原工程 `docs/BUFF_ADAPTATION_REPORT_042.md` 与对应实现；保留其规则，并明确覆盖旧敏捷结论。
- 对卡牌源码、卡牌本地化和遗物源码共27个文件逐文件核验，哈希全部与本轮开始前一致。原表逐字节不变，PowerStrings旧键内容也全部不变，仅追加敏捷说明键。
- 旧表统计公式到第71行，而卡牌到第72行；本轮未修复原表公式。不能依据旧统计值70判断卡池缺牌。

## 实际添加路径

搜索全部 `src/main/java`：共40个 `TemporaryHpService.gain` 调用点，见后附逐行清单。它们统一经过获得入口；未发现其他业务代码直接创建StSLib添加动作或直接写THP字段。

仅两种存量入口：

1. `gain → previewGain → new AddTemporaryHPAction`：正基础量合并一次敏捷/祝福后入队。
2. `setDirect → TempHPField.tempHp.set`：原样直接设置；支付方法通过它扣除。该方法及其后全部支付/通知代码与旧版逐字相同。

已用本机JDK字节码查看工具检查安装的StSLib添加动作。其update直接把amount加到THP字段，不包含敏捷/祝福回调。服务入口加一次不会被本机未额外打补丁的StSLib重复计算。

| 源码文件 | gain调用点数 |
|---|---:|
| `src/main/java/priestprototype/actions/CopySupportedPowerAction.java` | 1 |
| `src/main/java/priestprototype/actions/ExhaustChosenCardForTempHpAction.java` | 1 |
| `src/main/java/priestprototype/actions/ExhaustStatusCurseAction.java` | 1 |
| `src/main/java/priestprototype/cards/Echo.java` | 1 |
| `src/main/java/priestprototype/cards/HolyLight.java` | 1 |
| `src/main/java/priestprototype/cards/LegacyRemovedCard.java` | 2 |
| `src/main/java/priestprototype/cards/V02Card.java` | 19 |
| `src/main/java/priestprototype/patches/EnemyStrengthGainPatch.java` | 1 |
| `src/main/java/priestprototype/powers/AdaptedBuffPower.java` | 1 |
| `src/main/java/priestprototype/powers/PriestPower.java` | 9 |
| `src/main/java/priestprototype/relics/SacramentalChalice.java` | 2 |
| `src/main/java/priestprototype/relics/UniversalChalice.java` | 1 |

## 各路径的防重计审查

- V02Card中的布道、汲取、圣痕、圣咏、苦难之盾、净化、引渡先由原规则计算总量，一次调用加一次；预祷先算比例和整数取整。回声/分身相关延迟动作在真正调用入口时取状态。
- `ExhaustStatusCurseAction` 把消耗数量汇总成一次奖励。`ExhaustChosenCardForTempHpAction` 只有实际选中并消耗后才获得。消耗另触发圣灰时是独立能力事件。
- `CopySupportedPowerAction` 的兼容失败补偿、`LegacyRemovedCard` 与 `HolyLight` 等旧兼容入口也被覆盖，不能因为不在新卡池而漏审。
- `PriestPower`有9个调用点，分别覆盖卡牌使用/消耗、回合开始、分身事件及真实新增减益奖励。`BLESSING`自身不调用gain，不构成递归奖励。
- `AdaptedBuffPower`三个THP状态共用一个实际添加方法；只修改最终获得量，不改触发时点/层数/一次性锁。
- 圣餐杯两个回调各调用一次，基础2和6不改。众生圣杯的3+敌人数汇总后调用一次。
- `EnemyStrengthGainPatch`沿用原先实际新增力量的单次锁，奖励入口加一次敏捷，不改原事件判定。
- 读取当前牧师接收者的状态；敌方/分身和其他角色不新增本轮敏捷加成。

## 自动验证覆盖与边界

| 验证 | 结果与边界 |
|---|---|
| 原有51项回归 | 全部通过；覆盖卡池结构、数值规则、复制/减益、护甲/蜷缩、镜像、Boss遗物替换等已有断言 |
| 敏捷数学 | 正/零/负敏捷、祝福叠加、最终截0、零基础不触发、极值整数不变负 |
| 实际服务与动作入队 | 验证单一原生动作、一次加成、接收者/来源、调用时快照、重复预览不排队 |
| 来源回调 | 实际圣餐杯两个回调、HolyLight兼容卡、圣灰两次触发、金属化/多层护甲/蜷缩回调接入同一服务 |
| 事件粒度 | 一次汇总与多次独立事件产生不同且明确的加成次数 |
| 范围 | 其他角色、敌方目标、脆弱不影响直接THP；不改原支付代码 |
| 字节码补丁 | 已安装ModTheSpire patcher可注入真实DexterityPower.updateDescription并导出；原0.4.2补丁测试也通过 |
| 打包检查 | 版本0.4.3、新补丁类存在、测试类未进入JAR、本地化JSON通过校验 |

14项服务测试通过独立类加载器禁用游戏界面静态启动，绕过图形构造，并在测试环境禁用存在旧栈映射问题的中文卡面排版方法。测试不重写任何战斗方法或获得公式，但动作队列用记录器替代，未执行图形更新、完整StSLib存量写入或完整游戏回合。因此这些结果不是游戏内实战通过证明。测试所用Unsafe仅出现在测试源码，不打包进Mod。

当前卡面显示基础值；中文/英文敏捷提示增加范围说明。实际游戏内提示排版、临时敏捷过期、首回合事件顺序、众生圣杯人数场景、支付后存量、第三方兼容等仍按规格G01–G15验收。

## 逐行调用清单

以下位置相对构建源码根目录，便于复核；同一行只有一个实际调用。可用搜索 `TemporaryHpService.gain|AddTemporaryHPAction|TempHPField.tempHp.set` 复查。行号来自本次交付代码。

| 文件与行 | 原始调用 |
|---|---|
| `src/main/java/priestprototype/actions/CopySupportedPowerAction.java:32` | `TemporaryHpService.gain(player, player, fallbackTempHp);` |
| `src/main/java/priestprototype/actions/ExhaustChosenCardForTempHpAction.java:48` | `if (exhausted > 0) TemporaryHpService.gain(player, player, tempHp);` |
| `src/main/java/priestprototype/actions/ExhaustStatusCurseAction.java:46` | `TemporaryHpService.gain(player, player, V022Rules.exhaustReward(exhausted, tempHpPerCard));` |
| `src/main/java/priestprototype/cards/Echo.java:34` | `TemporaryHpService.gain(p, p, magicNumber);` |
| `src/main/java/priestprototype/cards/HolyLight.java:15` | `@Override public void use(AbstractPlayer p, AbstractMonster m) { TemporaryHpService.gain(p, p, magicNumber); }` |
| `src/main/java/priestprototype/cards/LegacyRemovedCard.java:92` | `TemporaryHpService.gain(player, player, magicNumber);` |
| `src/main/java/priestprototype/cards/LegacyRemovedCard.java:120` | `TemporaryHpService.gain(player, player, magicNumber);` |
| `src/main/java/priestprototype/cards/V02Card.java:142` | `TemporaryHpService.gain(p, p, V022Rules.sermonGain(magicNumber, secondaryNumber,` |
| `src/main/java/priestprototype/cards/V02Card.java:145` | `TemporaryHpService.gain(p, p, V022Rules.drainGain(magicNumber, secondaryNumber,` |
| `src/main/java/priestprototype/cards/V02Card.java:149` | `TemporaryHpService.gain(p, p, V022Rules.stigmataGain(magicNumber, secondaryNumber,` |
| `src/main/java/priestprototype/cards/V02Card.java:152` | `case SILENT_PRAYER: addToBot(new DrawCardAction(p, 1)); TemporaryHpService.gain(p, p, magicNumber); break;` |
| `src/main/java/priestprototype/cards/V02Card.java:153` | `case DYING_PRAYER: TemporaryHpService.gain(p, p, p.currentHealth * 2 < p.maxHealth ? secondaryNumber : magicNumber); break;` |
| `src/main/java/priestprototype/cards/V02Card.java:158` | `TemporaryHpService.gain(p, p, magicNumber); break;` |
| `src/main/java/priestprototype/cards/V02Card.java:162` | `TemporaryHpService.gain(p, p, gain); break;` |
| `src/main/java/priestprototype/cards/V02Card.java:166` | `TemporaryHpService.gain(p, p, planned * magicNumber / 100);` |
| `src/main/java/priestprototype/cards/V02Card.java:170` | `case DOUBLE_CONSECRATION: TemporaryHpService.gain(p, p, TemporaryHpService.get(p)); break;` |
| `src/main/java/priestprototype/cards/V02Card.java:187` | `if (magicNumber > 0) TemporaryHpService.gain(p, p, magicNumber);` |
| `src/main/java/priestprototype/cards/V02Card.java:205` | `addToBot(new InstantAction(new Runnable(){ public void run(){ TemporaryHpService.gain(p,p,CreateMirrorAction.countLivingEnemies()*magicNumber); }}));` |
| `src/main/java/priestprototype/cards/V02Card.java:208` | `TemporaryHpService.gain(p,p,magicNumber);` |
| `src/main/java/priestprototype/cards/V02Card.java:217` | `TemporaryHpService.gain(p,p,magicNumber);` |
| `src/main/java/priestprototype/cards/V02Card.java:222` | `TemporaryHpService.gain(p,p,magicNumber);` |
| `src/main/java/priestprototype/cards/V02Card.java:230` | `case ACCEPT_VOW: copyOne(PowerCopyService.debuffs(m),p,p); TemporaryHpService.gain(p,p,magicNumber); break;` |
| `src/main/java/priestprototype/cards/V02Card.java:247` | `addToBot(new ApplyPowerAction(p,p,new VulnerablePower(p,1,true),1)); TemporaryHpService.gain(p,p,magicNumber); break;` |
| `src/main/java/priestprototype/cards/V02Card.java:254` | `case SUFFERING_SHIELD: TemporaryHpService.gain(p,p,magicNumber*PowerCopyService.debuffKinds(p)); break;` |
| `src/main/java/priestprototype/cards/V02Card.java:258` | `TemporaryHpService.gain(p,p,magicNumber*cleanse.size()); break;` |
| `src/main/java/priestprototype/cards/V02Card.java:307` | `TemporaryHpService.gain(p,p,kinds * gainPerKind);` |
| `src/main/java/priestprototype/patches/EnemyStrengthGainPatch.java:45` | `TemporaryHpService.gain(AbstractDungeon.player, AbstractDungeon.player, delta);` |
| `src/main/java/priestprototype/powers/AdaptedBuffPower.java:114` | `TemporaryHpService.gain(owner, owner, amount);` |
| `src/main/java/priestprototype/powers/PriestPower.java:91` | `TemporaryHpService.gain(owner, owner, amount);` |
| `src/main/java/priestprototype/powers/PriestPower.java:95` | `TemporaryHpService.gain(owner, owner, amount);` |
| `src/main/java/priestprototype/powers/PriestPower.java:102` | `TemporaryHpService.gain(owner, owner, amount);` |
| `src/main/java/priestprototype/powers/PriestPower.java:108` | `TemporaryHpService.gain(owner, owner, amount * CreateMirrorAction.countLivingEnemies());` |
| `src/main/java/priestprototype/powers/PriestPower.java:110` | `TemporaryHpService.gain(owner, owner, amount);` |
| `src/main/java/priestprototype/powers/PriestPower.java:128` | `TemporaryHpService.gain(owner, owner, amount);` |
| `src/main/java/priestprototype/powers/PriestPower.java:161` | `if (power != null) TemporaryHpService.gain(power.owner, power.owner, power.amount);` |
| `src/main/java/priestprototype/powers/PriestPower.java:166` | `if (power != null) TemporaryHpService.gain(power.owner, power.owner, power.secondaryAmount);` |
| `src/main/java/priestprototype/powers/PriestPower.java:174` | `TemporaryHpService.gain(thornCrown.owner, thornCrown.owner, 3 * thornCrown.amount);` |
| `src/main/java/priestprototype/relics/SacramentalChalice.java:26` | `TemporaryHpService.gain(AbstractDungeon.player, AbstractDungeon.player, TURN_START_TEMP_HP);` |
| `src/main/java/priestprototype/relics/SacramentalChalice.java:30` | `TemporaryHpService.gain(AbstractDungeon.player, AbstractDungeon.player, BATTLE_START_TEMP_HP);` |
| `src/main/java/priestprototype/relics/UniversalChalice.java:29` | `TemporaryHpService.gain(AbstractDungeon.player, AbstractDungeon.player,` |
| `src/main/java/priestprototype/core/TemporaryHpService.java:28` | `AbstractDungeon.actionManager.addToBottom(new AddTemporaryHPAction(target, source, resolved));` |
| `src/main/java/priestprototype/core/TemporaryHpService.java:52` | `TempHPField.tempHp.set(target, Math.max(0, amount));` |

JAR SHA-256：`60985fe9050dfa8567832e03f50515a79afc835630c3b623f424b045bb75a2ec`。

## 交付记录

完整实现保存在本聊天工作副本并包含在开发包full-source中。原工程同步状态见包内SYNC_STATUS.md（如尚未同步则明确记录未同步）；JAR未安装到Steam。
