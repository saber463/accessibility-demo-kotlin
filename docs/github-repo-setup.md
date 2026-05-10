# GitHub 仓库接入说明

## 1. 目标仓库
- GitHub 地址：`https://github.com/saber463/accessibility-demo-kotlin`
- 建议远程名：`origin`
- 建议默认分支：`main`

## 2. 当前本地项目情况
- 本地路径：`F:\java\2`
- 当前项目类型：Android 原生 Kotlin / Gradle 工程
- 当前已并行新增：`rn-ui-rework` React Native 0.72 UI 重构子目录
- 本地原先不是 Git 仓库，本次已补齐初始化准备

## 3. 本次完善内容
1. 补充根目录 `.gitignore`
2. 初始化 Git 仓库
3. 绑定远程仓库地址
4. 保留后续首个提交与推送说明

## 4. 建议提交策略
### 主线提交
- 当前 Android Kotlin 工程继续作为主线

### 并行提交
- `rn-ui-rework/` 作为底部三栏 UI 重构实验目录提交到同一仓库
- `docs/ui-rework/` 作为 UI 改版文档归档目录提交到同一仓库

## 5. 暂不建议提交的内容
1. `app/build_v11*`
2. `backup/`
3. `rn-ui-rework/node_modules/`
4. `docs/DCS.zip`

## 6. 后续建议
1. 先完成首个 commit
2. 再执行 `git push -u origin main`
3. 若远程仓库已有内容，先执行 `git fetch origin` 与 `git pull --rebase origin main`
