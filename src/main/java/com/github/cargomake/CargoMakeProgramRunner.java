package com.github.cargomake;

import com.intellij.execution.ExecutionException;
import com.intellij.execution.configurations.RunProfile;
import com.intellij.execution.configurations.RunProfileState;
import com.intellij.execution.configurations.RunnerSettings;
import com.intellij.execution.executors.DefaultDebugExecutor;
import com.intellij.execution.process.ProcessAdapter;
import com.intellij.execution.process.ProcessEvent;
import com.intellij.execution.process.ProcessHandler;
import com.intellij.execution.runners.ExecutionEnvironment;
import com.intellij.execution.runners.GenericProgramRunner;
import com.intellij.execution.ui.RunContentDescriptor;
import com.intellij.notification.Notification;
import com.intellij.notification.NotificationType;
import com.intellij.notification.Notifications;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.io.File;

public class CargoMakeProgramRunner extends GenericProgramRunner<RunnerSettings> {

    @NotNull
    @Override
    public String getRunnerId() {
        return "CargoMakeProgramRunner";
    }

    @Override
    public boolean canRun(@NotNull String executorId, @NotNull RunProfile profile) {
        if (!(profile instanceof CargoMakeConfiguration)) {
            return false;
        }

        if (!DefaultDebugExecutor.EXECUTOR_ID.equals(executorId)) {
            return false;
        }

        CargoMakeConfiguration config = (CargoMakeConfiguration) profile;
        String debugBinaryPath = config.getDebugBinaryPath();

        // Require binary path to be specified (it doesn't need to exist yet)
        return debugBinaryPath != null && !debugBinaryPath.isBlank();
    }

    @Nullable
    @Override
    protected RunContentDescriptor doExecute(
            @NotNull RunProfileState state,
            @NotNull ExecutionEnvironment environment) throws ExecutionException {

        CargoMakeConfiguration config = (CargoMakeConfiguration) environment.getRunProfile();
        String debugBinaryPath = config.getDebugBinaryPath();

        if (debugBinaryPath == null || debugBinaryPath.isBlank()) {
            throw new ExecutionException("Debug binary path must be specified for debugging");
        }

        Project project = environment.getProject();

        // Step 1: Build the binary using cargo-make
        CargoMakeCommandLineState commandLineState = (CargoMakeCommandLineState) state;
        ProcessHandler buildProcess = commandLineState.startProcess();

        // Wait for build to complete
        buildProcess.addProcessListener(new ProcessAdapter() {
            @Override
            public void processTerminated(@NotNull ProcessEvent event) {
                int exitCode = event.getExitCode();

                if (exitCode != 0) {
                    // Build failed, show error
                    Notifications.Bus.notify(
                        new Notification(
                            "Cargo Make",
                            "Build Failed",
                            "cargo-make build failed with exit code " + exitCode,
                            NotificationType.ERROR
                        ),
                        project
                    );
                    return;
                }

                // Step 2: Verify binary exists after build
                File binaryFile = new File(debugBinaryPath);
                if (!binaryFile.exists()) {
                    Notifications.Bus.notify(
                        new Notification(
                            "Cargo Make",
                            "Binary Not Found",
                            "Binary not found after build: " + debugBinaryPath,
                            NotificationType.ERROR
                        ),
                        project
                    );
                    return;
                }

                // Step 3: Attach debugger to the binary
                ApplicationManager.getApplication().invokeLater(() -> {
                    try {
                        attachDebugger(project, binaryFile, config);
                    } catch (ExecutionException e) {
                        Notifications.Bus.notify(
                            new Notification(
                                "Cargo Make",
                                "Debugger Failed",
                                "Failed to attach debugger: " + e.getMessage(),
                                NotificationType.ERROR
                            ),
                            project
                        );
                    }
                });
            }
        });

        buildProcess.startNotify();

        // Return descriptor for the build process
        return new RunContentDescriptor(
            commandLineState.getConsoleBuilder().getConsole(),
            buildProcess,
            new JPanel(),
            "Building with cargo-make"
        );
    }

    private void attachDebugger(
            @NotNull Project project,
            @NotNull File binaryFile,
            @NotNull CargoMakeConfiguration config) throws ExecutionException {

        // RESEARCH NEEDED: How to attach RustRover's debugger
        // Possible approaches:
        // 1. Use XDebuggerManager to create debug session
        // 2. Look for Rust-specific debug session factory
        // 3. Use LLDB integration APIs if available

        // Pseudo-code structure:
        // XDebuggerManager debuggerManager = XDebuggerManager.getInstance(project);

        // Need to determine:
        // - How to create native/LLDB debug session
        // - How to pass binary path, arguments, working directory
        // - How to handle environment variables from config

        throw new ExecutionException("Debugger integration not yet implemented - requires RustRover API research");
    }
}
