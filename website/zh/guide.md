# 快速开始

## 环境

- JDK 21+
- Maven 3.9+

```bash
mvn clean package
java -jar pinkos-boot/target/pinkos-boot-*.jar
```

检查服务：

```bash
curl http://localhost:8080/api/v1/health
```

CLI 版本：

```bash
java -jar pinkos-cli/target/pinkos-cli-*-all.jar --version
```

Provider 密钥只能通过环境变量提供，例如 `PINKOS_PROVIDER_API_KEY`。
