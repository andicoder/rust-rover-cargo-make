package com.github.cargomake;

import com.intellij.execution.Executor;
import com.intellij.execution.configurations.*;
import com.intellij.execution.runners.ExecutionEnvironment;
import com.intellij.openapi.options.SettingsEditor;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;

public class CargoMakeConfiguration extends RunConfigurationBase<CargoMakeConfigurationOptions> {

    protected CargoMakeConfiguration(Project project,
                                     ConfigurationFactory factory,
                                     String name) {
        super(project, factory, name);
    }

    @NotNull
    @Override
    protected CargoMakeConfigurationOptions getOptions() {
        return (CargoMakeConfigurationOptions) super.getOptions();
    }

    public String getTask() {
        return getOptions().getTask();
    }

    public void setTask(String task) {
        getOptions().setTask(task);
    }

    public String getArguments() {
        return getOptions().getArguments();
    }

    public void setArguments(String arguments) {
        getOptions().setArguments(arguments);
    }

    public String getProfile() {
        return getOptions().getProfile();
    }

    public void setProfile(String profile) {
        getOptions().setProfile(profile);
    }

    public String getMakefilePath() {
        return getOptions().getMakefilePath();
    }

    public void setMakefilePath(String makefilePath) {
        getOptions().setMakefilePath(makefilePath);
    }

    public String getWorkingDirectory() {
        return getOptions().getWorkingDirectory();
    }

    public void setWorkingDirectory(String workingDirectory) {
        getOptions().setWorkingDirectory(workingDirectory);
    }

    public String getEnvironmentVariables() {
        return getOptions().getEnvironmentVariables();
    }

    public void setEnvironmentVariables(String environmentVariables) {
        getOptions().setEnvironmentVariables(environmentVariables);
    }

    public boolean getAllowPrivate() {
        return getOptions().getAllowPrivate();
    }

    public void setAllowPrivate(boolean allowPrivate) {
        getOptions().setAllowPrivate(allowPrivate);
    }

    public String getDebugBinaryPath() {
        return getOptions().getDebugBinaryPath();
    }

    public void setDebugBinaryPath(String debugBinaryPath) {
        getOptions().setDebugBinaryPath(debugBinaryPath);
    }

    @NotNull
    @Override
    public SettingsEditor<? extends RunConfiguration> getConfigurationEditor() {
        return new CargoMakeSettingsEditor(getProject());
    }

    @Nullable
    @Override
    public RunProfileState getState(@NotNull Executor executor,
                                    @NotNull ExecutionEnvironment environment) {
        return new CargoMakeCommandLineState(environment, this);
    }

    @Override
    public void checkConfiguration() throws RuntimeConfigurationException {
        if (getTask().isBlank()) {
            throw new RuntimeConfigurationError("Task name is not specified");
        }

        String debugBinaryPath = getDebugBinaryPath();
        if (!debugBinaryPath.isBlank()) {
            File binaryFile = new File(debugBinaryPath);
            if (!binaryFile.exists()) {
                throw new RuntimeConfigurationWarning(
                    "Debug binary does not exist: " + debugBinaryPath +
                    ". It will be built when you run the task."
                );
            }
            if (!binaryFile.canExecute()) {
                throw new RuntimeConfigurationWarning(
                    "Debug binary is not executable: " + debugBinaryPath
                );
            }
        }
    }
}
