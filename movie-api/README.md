# J09_1 - 虚拟机部署版本

## 📋 说明

此文件夹包含可以直接复制到虚拟机的项目文件。

## ✅ 已包含的文件

- `pom.xml` - Maven 项目配置文件
- `src/` - 完整的源代码文件夹
  - `src/main/java/` - Java 源代码
  - `src/main/resources/` - 配置文件（application.properties）
  - `src/test/java/` - 测试代码目录（空）

## ❌ 已排除的文件/文件夹

以下文件夹已被排除，不会复制到虚拟机：

- `target/` - Maven 编译输出（会在 Linux 上重新编译）
- `.idea/` - IntelliJ IDEA 配置
- `.vscode/` - VS Code 配置
- `.git/` - Git 仓库（避免嵌套仓库问题）

## 🚀 使用方法

1. 将此文件夹（J09_1）复制到虚拟机
2. 在虚拟机中进入项目目录
3. 运行 `mvn clean install` 编译项目
4. 运行 `mvn spring-boot:run` 启动应用

## ✅ 代码检查

- ✅ 无硬编码 Windows 路径
- ✅ 所有代码使用相对路径或跨平台 API
- ✅ 所有依赖已在 pom.xml 中定义

## 📝 项目信息

- **项目名称**: Movie Rating API
- **Spring Boot 版本**: 3.2.0
- **Java 版本**: 17
- **数据库**: H2 (内存数据库)

