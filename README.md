# PinkOS

<p align="center">
  <img src="docs/images/logo.svg" alt="PinkOS" width="360">
</p>

<p align="center"><strong>The private, auditable Agent OS for the JVM.</strong></p>

PinkOS is an open-source Agent OS built with Kotlin, JDK 21, and Spring Boot 3.x. It runs multiple business agents on one unified foundation so they can share channel access, explicit model routing, a self-implemented ReAct engine, memory, tools, sandbox policy, SQLite audit data, and REST APIs.

> PinkOS is an Agent runtime foundation, not a visual workflow orchestrator. Define an Agent with configuration and context; let PinkOS operate it reliably.

![PinkOS architecture](docs/images/architecture.svg)

## Why PinkOS

Enterprise teams can build an Agent demo quickly, but production requires a controlled runtime: private deployment, predictable tool execution, durable context, explicit provider selection, audit trails, and integration with existing JVM operations. PinkOS fills that missing Kotlin/JVM layer without binding data or workloads to a cloud vendor.

- **Unified** — multiple business Agents share one runtime and infrastructure layer.
- **Private** — deploy to your own server, VM, container, or Kubernetes environment.
- **Controllable** — PinkOS owns the ReAct loop and tool dispatch; Spring AI automatic execution stays disabled.
- **Auditable** — LLM calls and tool invocations are persisted to SQLite from day one.
- **Extensible** — built-in tools, MCP servers, and native Kotlin tools share one abstraction.
- **JVM-native** — fits existing Spring, observability, security-review, and operations practices.

## Core capabilities

1. **Provider routing** — explicit provider-name mapping hides vendor protocol differences and avoids ambiguous bean discovery.
2. **ReAct loop** — synchronous Reason → Act → Observe execution with bounded iterations and complete message accumulation.
3. **Memory** — session history plus durable long-term memory, exposed through one `MemoryService` facade.
4. **Tools and sandbox** — a common tool contract plus file, shell, and HTTP allowlist enforcement foundations.
5. **Web service** — the initial Spring MVC surface provides health and runtime information endpoints.

## Modules

| Module | Responsibility |
| --- | --- |
| `pinkos-core` | Domain contracts, profiles, context, ReAct loop, orchestration |
| `pinkos-provider` | LLM provider abstraction and explicit routing |
| `pinkos-memory` | Session and long-term memory facade |
| `pinkos-tool` | Tool registry, built-ins, MCP adapters, sandbox |
| `pinkos-channel-cli` | Interactive terminal channel |
| `pinkos-web` | Spring MVC REST API |
| `pinkos-storage` | SQLite persistence and audit records |
| `pinkos-cli` | Command-line entry and workspace management |
| `pinkos-boot` | Executable Spring Boot application |

## Requirements

- JDK 21+
- Maven 3.9+
- Node.js 20+ only when building the documentation website

## Build

```bash
mvn clean package
```

Run the server:

```bash
java -jar pinkos-boot/target/pinkos-boot-*.jar
```

Print the CLI version:

```bash
java -jar pinkos-cli/target/pinkos-cli-*-all.jar --version
```

Sensitive provider credentials are supplied only through environment variables, for example:

```bash
export PINKOS_PROVIDER_API_KEY="..."
```

## Documentation

- Design documents: [`docs/`](docs/)
- Website source: [`website/`](website/)
- Production site: `https://pink.peppaking.com/pinkos/`

The documentation is bilingual and published under the `/pinkos/` base path. GitHub Pages must be configured with **Settings → Pages → Source: GitHub Actions**.

## Roadmap

- **Stage 1:** robust single-node runtime and multi-Agent management.
- **Stage 2:** stateless replicas and externalized state for availability and scale.
- **Stage 3:** cross-node Agent discovery, delegation, and reliable collaboration through open protocols.

## Security

PinkOS applies least privilege at tool boundaries. File paths, shell commands, and HTTP domains are checked by `WhitelistSandbox`; credentials remain in environment variables; tool and model activity is persisted for audit. The allowlist implementation is the core-stage boundary and is designed to be replaced by container or microVM isolation without changing callers.

Please report vulnerabilities privately to project maintainers rather than opening a public issue with exploit details.

## License

Licensed under the [Apache License 2.0](LICENSE).
