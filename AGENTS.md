# Keroshi Blog

## 项目简介

Keroshi Blog 是一个支持 Markdown 写作、文章管理和公开发布的博客系统。
后端使用 Java 25、Spring Boot 和 Spring Data JPA，页面由 Thymeleaf 渲染，前端使用 Bootstrap 和 Vite。

## 许可证

MIT。

## 极简

新增功能时，采用能完整满足当前需求的最简单方案，只添加必要的内容。优先复用现有的服务、模板片段和前端模块。

## 项目结构

- `src/main/java/org/keroshi/keroshiblog/` 存放后端代码。控制器处理页面和 API 请求，服务处理业务逻辑，仓库负责数据访问。
- `src/main/resources/templates/` 存放 Thymeleaf 模板，`src/main/resources/i18n/` 存放消息资源。修改已有界面文案时，同步检查默认、简体中文和英文资源。
- `web/src/` 存放前端源码，入口为 `web/src/main.js`。Vite 将产物写入 `src/main/resources/static/dist/`，模板从 `/dist/` 加载。直接修改前端源码，构建后重新生成产物。
- `src/test/java/org/keroshi/keroshiblog/` 存放后端测试。默认本地配置使用文件型 H2 数据库和 `data/` 目录。新增需要数据库的集成测试时，参考现有文章测试使用内存 H2。

## 开发与验证

在仓库根目录执行以下命令：

```bash
(cd web && npm ci && npm run build)
./gradlew bootRun
```

应用默认监听 `http://localhost:8080`。修改前端源码后运行 `(cd web && npm run build)` 更新 Spring Boot 使用的静态资源。修改后端后运行 `./gradlew test`，需要单独验证时可用 `./gradlew test --tests 'org.keroshi.keroshiblog.controller.PublicArticleListTest'`。

## 代码风格

### 缩进

Java、JavaScript 和 HTML 使用 Tab 缩进。YAML 和 JSON 沿用文件已有的空格缩进。

### 空格规则

赋值运算符 `=` 和代码中的箭头 `->`、`=>` 两侧各留一个空格，例如 `article -> article.getTitle()`。

## Git 提交

- 使用英文。
- 提交信息遵循 Conventional Commits，首行格式为 `type(scope): description`，其中 `scope` 可省略。
- 收到明确的提交请求后再创建提交。
- 每次提交只包含一个目的明确的改动，提交前检查暂存区。
- 提交前端源码及相关依赖变更，构建产物和本地运行数据遵循 `.gitignore`。
