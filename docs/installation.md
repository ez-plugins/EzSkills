---
layout: default
title: Installation
parent: Server Owners
nav_order: 1
---

# Installation

1. Install Java 25 and run Paper 26.4.1 or a compatible Paper or Folia fork.
2. Download `ezskills-plugin-<version>.jar` from the [releases page](https://github.com/ez-plugins/EzSkills/releases).
3. Place it in `plugins/` and restart the server.
4. Configure the files generated under `plugins/EzSkills/`.

Folia support is declared. Verify that optional integrations also support your server version. Spigot alone is unsupported.

## Build from source

```bash
mvn clean verify
```

The shaded JAR is in `ezskills-plugin/target/`. For plugin integration, see [Getting Started](getting_started).
