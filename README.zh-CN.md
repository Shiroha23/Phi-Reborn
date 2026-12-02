# Phi Reborn

[English](README.md) | 简体中文

GDavid所作[Phi](https://www.curseforge.com/minecraft/mc-mods/phi)的Minecraft **1.21.1 NeoForge**移植版。Phi是Vazkii的[Psi](https://github.com/VazkiiMods/Psi)的附属模组。

需要NeoForge 21.1.207+和Psi **1.21.1-110**或更新版本（Psi 1.21.1-110修改了API，不支持更早的Psi）。模组ID为`phi`。

## 内容

| 内容 | 说明 |
|---|---|
| 86个法术组件 | 灵子波与Psi能量传输、暗影、标记、闪现、加速与弹性锚定、灵体、提前求值与重新求值、矢量分量存储、文本（常量、拆分、大小写、字符编码、数值解析）、更多数学与矢量运算符、错误传播，以及新的连接符（顺时针、逆时针、双向、输入输出、桥接）。 |
| 术式弹匣 | 可热插拔的CAD弹夹替代品：基础、大型、巨型、宽带、扩容、大容量存储、智能（循环施放结束时重新选中第一个槽位）和复合（最多同时施放3个术式）。 |
| 魔法处理单元 | 自动施放其中的术式，由Psi能量传输弹体充能，支持红石模式。可配合矢量存储单元、文本存储单元、文本显示器、CAD支架、术式存储器和数据线缆使用。 |
| 机器 | 术式展示器、灵能灌注激光器、Psi金属粉碎机、灵子蒸馏室。 |
| 物品 | 血液转换器（减少溢值伤害的电池）、灵体召唤护符、灵能粉末（矿石生成于末地）、灵能化下界合金板。 |

### 与原版的区别

- Psi现在用数据包定义组件组，且一个组件只能属于一个组，因此原版放进Psi自带组的Phi组件现在归入Phi自己的组（移动、方块操作、杂项启动式、实体入门）。
- 术式弹匣和血液转换器的数值与Psi自带部件一样，由Psi的`cad_component`数据定义。
- 新增简体中文翻译。

## 构建

需要JDK 21。

```
./gradlew build
./gradlew runGameTestServer   # GameTest（无界面）
./gradlew runVisualTest       # 启动客户端，把Phi的方块和界面截图到run/screenshots后退出
```

jar输出到`build/libs`。测试代码位于`src/gametest`，不会打进jar。

## 许可证

[LGPL-3.0-or-later](LICENSE)，与原版Phi相同。LGPL-3.0是在GPL-3.0基础上附加的条款，GPL-3.0全文见[COPYING](COPYING)。
