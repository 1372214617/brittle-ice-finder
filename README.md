<div align="center">

<img src="docs/brittle_ice.png" alt="脆冰图标" width="64" height="64" />

# 脆冰查找 (Brittle Ice Finder)

**Minecraft 1.21.11 · Fabric 客户端模组**

快速定位周围范围内**可能生成脆冰的位置**（与蓝冰水平毗邻的纯水源或纯水流）

</div>

---

## 功能简介

本仓库提供**两个版本**，均用于快速高亮查找范围内可能生成脆冰的位置，包含两个可独立开关的条目：

| 选项名称 | 判定规则 | 高亮目标 | 默认颜色 | 默认状态 |
| :--- | :--- | :--- | :--- | :--- |
| **`脆冰(水)`** | 当前格为**纯水方块**（`minecraft:water`，含水源与水流，不含含水方块），且水平四向（东/南/西/北）至少有 1 格为蓝冰（`minecraft:blue_ice`） | **水方块** | 浅冰蓝 `rgb(0, 220, 255)` | 关闭 |
| **`脆冰(蓝冰)`** | 当前格为**蓝冰**（`minecraft:blue_ice`），且水平四向（东/南/西/北）至少有 1 格为纯水方块（`minecraft:water`） | **蓝冰方块** | 深蓝 `rgb(60, 120, 255)` | 关闭 |

- **实时刷新**：放置或破坏蓝冰、倒水或收水时，相邻格子的高亮线框即时更新。
- **按区块扫描**：沿用高级透视的区块范围算法（显示 `1 / 3 / 6 / 9 / 12 / 15`，对应 `1×1` ~ `15×15` 区块）。

---

## 版本对比（选哪一个？）

> ⚠️ **注意：两个版本请二选一安装，不要同时放进 `mods` 文件夹！**

| 对比项 | 独立锁定版（推荐）<br/>`brittle-ice-finder` | 高级透视附属版<br/>`xray-brittle-ice` |
| :--- | :--- | :--- |
| **是否需要前置** | ❌ **无需高级透视**（仅需 Fabric API） | ✅ 需要前置 **Advanced XRay (Fabric 21.11.0+)** |
| **功能锁死** | 🔒 **三层锁死仅可查找脆冰**（代码/配置/界面均不可添加或修改其他方块） | 复用高级透视界面（作为其方块列表中的两个扩展条目） |
| **适用场景** | 只需要干净、合规、专用的脆冰查找工具 | 平时已经在用高级透视，希望直接整合在原菜单里 |
| **源码目录** | [`standalone/`](standalone/) | [`xray-addon/`](xray-addon/) |

---

## 下载与安装

前往右侧 **[Releases（发布页）](../../releases)** 下载对应版本的 `.jar` 文件：

### 方案 A：独立锁定版（推荐）
1. 确保已安装 **Minecraft 1.21.11**、**Fabric Loader (`>=0.16.9`)** 与 **Fabric API**。
2. 下载 `brittle-ice-finder-1.0.0+1.21.11.jar`，放入 `.minecraft/mods`（或对应版本隔离的 `mods`）文件夹。
3. 启动游戏即可使用（无需安装高级透视）。

### 方案 B：高级透视附属版
1. 确保已安装 **Minecraft 1.21.11**、**Fabric Loader**、**Fabric API** 及 **[Advanced XRay (Fabric 21.11.0+)](https://github.com/AdvancedXRay/xray-fabric)**。
2. 下载 `xray-brittle-ice-1.0.0+1.21.11.jar`，放入 `mods` 文件夹。
3. 启动游戏后，打开高级透视菜单即可看到自动添加的 `脆冰(水)` 与 `脆冰(蓝冰)`（在“添加方块”搜索框里也能随时搜到）。

---

## 使用说明（独立锁定版）

- **默认快捷键**（可在“选项 → 控制 → 按键绑定 → **脆冰查找**”中自由修改）：
  - **`\`**（反斜杠）：开启 / 关闭脆冰查找（开启后**屏幕右下角**会显示“脆冰查找已激活”小提示）。
  - **`G`**：打开脆冰查找菜单。
- **菜单操作**：
  - **左键点击条目**：启用 / 禁用 `脆冰(水)` 或 `脆冰(蓝冰)`。
  - **`Shift + 左键` 点击条目**：调整该条目的高亮颜色与透明度（目标与名称已锁定，不可增删或改名）。
  - **点击“距离”按钮**：左键增大扫描范围，`Shift + 左键` 减小扫描范围。
- **配置文件**：保存在 `config/brittle-ice-finder.json`，仅记录距离与两个脆冰条目的开关及颜色。

---

## 从源码构建

环境要求：**JDK 21**。

### 构建独立锁定版
```bash
cd standalone
./gradlew build
# 成品位于 standalone/build/libs/brittle-ice-finder-1.0.0+1.21.11.jar
```

### 构建高级透视附属版
1. 将前置模组 `advanced-xray-fabric-21.11.0.jar` 放入 `xray-addon/libs/` 目录。
2. 运行构建：
```bash
cd xray-addon
./gradlew build
# 成品位于 xray-addon/build/libs/xray-brittle-ice-1.0.0+1.21.11.jar
```

---

## 开源协议与致谢

- 本项目基于 [MIT License](LICENSE) 开源。
- 独立版的区块扫描与 1.21.11 VBO 线框渲染核心参考并改编自开源项目 [Advanced XRay (Fabric)](https://github.com/AdvancedXRay/xray-fabric)（MIT License）。
