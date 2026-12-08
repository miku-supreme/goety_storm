# Wither Storm（goety_storm）

《Goety Supreme》的子模组，Minecraft 1.20.1 / Forge 47.4.0。

- **mod id**：`goety_storm`
- **版本**：`0.1.1`
- **许可证**：MIT

## 源码位置

本仓库只包含凋灵风暴子模组的源码：

```
src/witherstorm/
├── java/         子模组 Java 源码
└── resources/    资源（贴图、音效、模型、lang）
```

## 构建说明

凋灵风暴是《Goety Supreme》主工程的第二个 sourceSet（`sourceSets.witherstorm`），
它的 `compileClasspath` 依赖主模组 `sourceSets.main.output`，因此**不能在本仓库里单独构建**。

完整构建流程：

1. 克隆主仓库：<https://github.com/miku-supreme/goety_supreme>
2. 把本仓库的 `src/witherstorm/` 放回主仓库的 `mod/src/witherstorm/`
3. 在主仓库执行 `gradle witherstormJar`（产出 `goety_storm-0.1.1.jar`）

## 为什么单独开仓库

- 主仓库保持「主模组纯净源码」；
- 凋灵风暴是独立发布物，单独迭代、单独打标签；
- `src/dungeonloading` 已停止开发，不随任何仓库发布。

## 目录说明

| 路径 | 内容 |
|---|---|
| `src/witherstorm/java/cn/blockforge/generated/goetystorm/` | 实体、AI、渲染、法术、事件 |
| `src/witherstorm/resources/assets/goety_storm/` | 贴图、模型、音效、语言文件 |
| `src/witherstorm/resources/data/goety_storm/` | 配方、战利品表、标签 |
