# Quick Start

## Requirements

- JDK 21+
- Maven 3.9+

```bash
mvn clean package
java -jar pinkos-boot/target/pinkos-boot-*.jar
```

Check the service:

```bash
curl http://localhost:8080/api/v1/health
```

Print the CLI version:

```bash
java -jar pinkos-cli/target/pinkos-cli-*-all.jar --version
```

Provider secrets must be supplied through environment variables such as `PINKOS_PROVIDER_API_KEY`.
