# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

IntelliJ Platform plugin (Java) that integrates cargo-make task execution into JetBrains IDEs. Targets RustRover 2024.3 (builds 243–251.*). Java 21, Gradle build system with IntelliJ Platform Gradle Plugin 2.2.1.

## Build Commands

```bash
./gradlew buildPlugin         # Build plugin ZIP (output: build/distributions/)
./gradlew compileJava         # Compile Java sources
./gradlew test                # Run all tests
./gradlew test --tests MakefileParserTest                    # Run single test class
./gradlew test --tests MakefileParserTest.testParseTasksFromContent  # Run single test method
./gradlew runIde              # Launch RustRover sandbox with plugin loaded
./gradlew verifyPlugin        # Verify plugin compatibility against target IDEs
./gradlew clean               # Clean build output
```

## Architecture

The plugin follows the standard IntelliJ Run Configuration pattern:

```
CargoMakeConfigurationType          Registers "Cargo Make" in Run Configurations
  └─ CargoMakeConfigurationFactory  Creates configuration instances
       └─ CargoMakeConfiguration    Holds task settings (backed by CargoMakeConfigurationOptions)
            ├─ CargoMakeSettingsEditor       UI form: task dropdown, args, profile, paths, env vars
            ├─ CargoMakeCommandLineState     Builds and executes: cargo make [flags] TASK [args]
            └─ CargoMakeProgramRunner        Integrates with IntelliJ debug executor

CargoMakeRunConfigurationProducer   Auto-creates run configs when right-clicking Makefile.toml
MakefileParser                      Regex-based parser extracting tasks from Makefile.toml
CargoMakeTask                       Record: name, description, isPrivate
```

**MakefileParser** uses regex (not a TOML library) to extract `[tasks.<name>]` headers, `description = "..."`, and `private = true` from Makefile.toml files. Tasks starting with `_` are also treated as private.

**CargoMakeCommandLineState** builds the CLI command: `cargo make [--profile P] [--makefile PATH] [--allow-private] TASK [ARGS]`. Environment variables use semicolon-separated format: `VAR1=val1;VAR2=val2`.

**CargoMakeSettingsEditor** dynamically re-parses the task list when the makefile path or working directory changes, and filters private tasks based on a checkbox.

## Plugin Registration

All extensions are registered in `src/main/resources/META-INF/plugin.xml`: configurationType, runConfigurationProducer, and programRunner.

## Testing

JUnit 4. Tests are in `src/test/java/com/github/cargomake/`. The `MakefileParser` is the primary unit tested via `parseTasksFromContent()` which accepts string input.
