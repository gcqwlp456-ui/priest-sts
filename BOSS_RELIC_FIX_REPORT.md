# Priest Prototype 0.4.1 Boss 遗物替换修复报告

## 用户可见问题

完成第一幕后选择 Boss 遗物「众生圣杯」，初始遗物「圣餐杯」没有稳定替换，随后游戏崩溃退出。

## 实际原因

`UniversalChalice.onEquip()` 在遗物取得回调中立即调用 `AbstractDungeon.player.loseRelic()`。此时原版 `OverlayMenu.update()` 正在遍历玩家遗物列表；`loseRelic()` 会移除遗物并调用 `reorganizeRelics()` 重建列表，因此原版迭代器检测到列表被并发修改并抛出 `ConcurrentModificationException`。

## 修复

- `onEquip()` 不再直接修改遗物列表，只登记一个待处理替换。
- `PriestPrototype.receivePostUpdate()` 在原版当前帧 UI 更新结束后调用 `RelicReplacementService`。
- 仅在玩家同时拥有众生圣杯和圣餐杯时移除圣餐杯。
- 重复登记不会重复移除；若崩溃恢复存档意外同时保存了两件圣杯，也会自动修复。
- 众生圣杯数值、圣餐杯数值、镜像伤害倍率及其他卡牌机制均未改变。

## 验证

- Java 8 / Maven：36 项测试全部通过。
- 完整 Maven 打包和安装：成功。
- 实际游戏：加载用户原崩溃存档后，日志确认圣餐杯被安全替换为众生圣杯，并顺利生成第二幕；未再次出现并发修改异常。
- 最终 JAR SHA-256：`9C7F4CB9BD7FE58F8D46095EA3204E19D30549C627D79FAEBA22B6AFBDED244C`。

## 修改文件

- `src/main/java/priestprototype/relics/UniversalChalice.java`
- `src/main/java/priestprototype/core/RelicReplacementService.java`
- `src/main/java/priestprototype/PriestPrototype.java`
- `src/test/java/priestprototype/core/RelicReplacementServiceTest.java`
