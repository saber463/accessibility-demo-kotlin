# Git 首次提交与推送说明

## 1. 本次仓库目标
把本地项目 `F:\java\2` 连接到：
- `https://github.com/saber463/accessibility-demo-kotlin`

## 2. 已完成准备
- 已确认 Git 可用
- 已补充 `.gitignore`
- 已写入仓库接入说明文档

## 3. 建议执行顺序
```bash
git init -b main
git remote add origin https://github.com/saber463/accessibility-demo-kotlin.git
git add .
git commit -m "chore: initialize repository and project docs"
git push -u origin main
```

## 4. 若远程仓库已存在 README 或初始提交
建议改为：
```bash
git init -b main
git remote add origin https://github.com/saber463/accessibility-demo-kotlin.git
git fetch origin
git pull --rebase origin main --allow-unrelated-histories
git add .
git commit -m "chore: import local project"
git push -u origin main
```

## 5. 常见问题
### 5.1 远程已存在内容导致 push 被拒绝
先执行：
```bash
git fetch origin
git pull --rebase origin main --allow-unrelated-histories
```

### 5.2 认证失败
请先配置 GitHub 登录态或 PAT。

### 5.3 不想提交并行 RN 工程
如果你只想提交 Android 主工程，可在提交前把 `rn-ui-rework/` 加进 `.gitignore`。
