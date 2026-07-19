# PinkOS Development Guide

## Product boundary

PinkOS is a Kotlin/JVM enterprise Agent OS runtime, not a workflow orchestrator. One process runs multiple configuration-defined agents sharing providers, channels, tools, memory, sandboxing, persistence, and APIs.

## Non-negotiable architecture

- Use JDK 21 and Spring Boot 3.x. Never lower the Java version.
- Keep execution synchronous and blocking; use Java 21 virtual threads where concurrency is needed. Do not introduce reactive or asynchronous frameworks.
- Implement the ReAct loop in `pinkos-core`. Spring AI may provide provider/protocol adaptation and tool schema generation only; automatic tool execution must remain disabled.
- Resolve providers through an explicit `Map<String, ChatModel>` (or equivalent explicit named mapping), never by ambiguous type scanning.
- Route every file, shell, and HTTP tool action through the `Sandbox` interface and `WhitelistSandbox` path/command/domain checks.
- Persist every core-stage tool invocation and LLM call to SQLite tables `tool_invocations` and `llm_calls`, including failures.
- Read secrets only from environment variables. Never commit API keys, tokens, passwords, or resolved secrets.
- Keep agent definitions under `.PinkOS/agents/<name>/AGENT.md`; the body is context, not a tool.
- Preserve the nine Maven modules: `pinkos-core`, `pinkos-provider`, `pinkos-memory`, `pinkos-tool`, `pinkos-channel-cli`, `pinkos-web`, `pinkos-storage`, `pinkos-cli`, and `pinkos-boot`.
- Prefer narrow interfaces between modules and keep the deployable result as one executable boot JAR.

## Build and verification

```bash
mvn clean package
java -jar pinkos-boot/target/pinkos-boot-*.jar
java -jar pinkos-cli/target/pinkos-cli-*-all.jar --version
```

For website changes:

```bash
cd website
npm ci
npm run docs:build
```

Every behavior change requires focused tests. Run the complete Maven build before declaring backend work complete and the VitePress production build before declaring documentation-site work complete.

## Documentation

Keep `README.md`, `docs/`, and the bilingual `website/` pages aligned. The site is published at `/pinkos/`; all site assets must use base-safe paths. Use `pink.peppaking.com` as the custom domain and `Abtiotm/pinkos` as the repository identity.
