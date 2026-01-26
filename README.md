# Cargo Make Plugin for RustRover

A [RustRover](https://www.jetbrains.com/rust/) plugin that provides a custom run configuration for executing [cargo-make](https://github.com/sagiegurari/cargo-make) tasks.

## Features

- Run any cargo-make task defined in Makefile.toml
- Auto-parse tasks from Makefile.toml with dropdown selection
- Configure task arguments
- Set profiles (development, production, etc.)
- Specify custom Makefile.toml location
- Define environment variables
- Support for private tasks

## Prerequisites

- JDK 17 or higher
- [RustRover](https://www.jetbrains.com/rust/) 2024.3 or compatible version
- [cargo-make](https://github.com/sagiegurari/cargo-make) installed

### Installing cargo-make

```bash
cargo install cargo-make
```

## Building

### Build the plugin

```bash
./gradlew build
```

### Build distributable ZIP

```bash
./gradlew buildPlugin
```

The plugin ZIP will be created at `build/distributions/cargo-make-plugin-1.0-SNAPSHOT.zip`.

### Run in development sandbox

```bash
./gradlew runIde
```

This launches RustRover with the plugin installed for testing.

## Installation

1. Open RustRover
2. Go to **Settings** → **Plugins** → **⚙️** → **Install Plugin from Disk...**
3. Select `build/distributions/cargo-make-plugin-1.0-SNAPSHOT.zip`
4. Restart RustRover

## Usage

1. Go to **Run** → **Edit Configurations...**
2. Click **+** and select **Cargo Make**
3. Configure the run configuration:
   - **Task**: The task name to run (e.g., `build`, `test`, `dev-watch`)
   - **Arguments**: Additional arguments passed to the task
   - **Profile**: Profile to use (e.g., `development`, `production`)
   - **Makefile**: Path to Makefile.toml (optional)
   - **Working directory**: Project root directory
   - **Environment variables**: Format `VAR1=value1;VAR2=value2`
   - **Allow private tasks**: Enable to run tasks prefixed with underscore
4. Click **Run** or **Debug**

## Example Makefile.toml

```toml
[tasks.build]
command = "cargo"
args = ["build"]

[tasks.test]
command = "cargo"
args = ["test"]

[tasks.dev-watch]
command = "cargo"
args = ["watch", "-x", "run"]
dependencies = ["build"]

[tasks.clean]
command = "cargo"
args = ["clean"]

[tasks._private-task]
# Private tasks start with underscore
script = ["echo 'This is a private task'"]
```

## Project Structure

```
src/main/kotlin/com/github/cargomake/
├── parser/
│   └── MakefileParser.kt               # Parses Makefile.toml to extract tasks
└── runconfig/
    ├── CargoMakeConfigurationType.kt       # Defines the run configuration type
    ├── CargoMakeConfigurationFactory.kt    # Creates run configuration instances
    ├── CargoMakeRunConfiguration.kt        # Main run configuration class
    ├── CargoMakeRunConfigurationOptions.kt # Persisted configuration options
    ├── CargoMakeSettingsEditor.kt          # UI for editing configuration
    ├── CargoMakeCommandLineState.kt        # Executes cargo-make commands
    └── CargoMakeRunConfigurationProducer.kt # Auto-creates configurations from context
```

## License

MIT
