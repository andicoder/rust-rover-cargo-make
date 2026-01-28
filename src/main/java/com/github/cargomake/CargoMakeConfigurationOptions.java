package com.github.cargomake;

import com.intellij.execution.configurations.RunConfigurationOptions;
import com.intellij.openapi.components.StoredProperty;

public class CargoMakeConfigurationOptions extends RunConfigurationOptions {

    private final StoredProperty<String> myTask =
            string("").provideDelegate(this, "task");

    private final StoredProperty<String> myArguments =
            string("").provideDelegate(this, "arguments");

    private final StoredProperty<String> myProfile =
            string("").provideDelegate(this, "profile");

    private final StoredProperty<String> myMakefilePath =
            string("").provideDelegate(this, "makefilePath");

    private final StoredProperty<String> myWorkingDirectory =
            string("").provideDelegate(this, "workingDirectory");

    private final StoredProperty<String> myEnvironmentVariables =
            string("").provideDelegate(this, "environmentVariables");

    private final StoredProperty<Boolean> myAllowPrivate =
            property(false).provideDelegate(this, "allowPrivate");

    private final StoredProperty<String> myDebugBinaryPath =
            string("").provideDelegate(this, "debugBinaryPath");

    public String getTask() {
        String value = myTask.getValue(this);
        return value != null ? value : "";
    }

    public void setTask(String task) {
        myTask.setValue(this, task);
    }

    public String getArguments() {
        String value = myArguments.getValue(this);
        return value != null ? value : "";
    }

    public void setArguments(String arguments) {
        myArguments.setValue(this, arguments);
    }

    public String getProfile() {
        String value = myProfile.getValue(this);
        return value != null ? value : "";
    }

    public void setProfile(String profile) {
        myProfile.setValue(this, profile);
    }

    public String getMakefilePath() {
        String value = myMakefilePath.getValue(this);
        return value != null ? value : "";
    }

    public void setMakefilePath(String makefilePath) {
        myMakefilePath.setValue(this, makefilePath);
    }

    public String getWorkingDirectory() {
        String value = myWorkingDirectory.getValue(this);
        return value != null ? value : "";
    }

    public void setWorkingDirectory(String workingDirectory) {
        myWorkingDirectory.setValue(this, workingDirectory);
    }

    public String getEnvironmentVariables() {
        String value = myEnvironmentVariables.getValue(this);
        return value != null ? value : "";
    }

    public void setEnvironmentVariables(String environmentVariables) {
        myEnvironmentVariables.setValue(this, environmentVariables);
    }

    public boolean getAllowPrivate() {
        return myAllowPrivate.getValue(this);
    }

    public void setAllowPrivate(boolean allowPrivate) {
        myAllowPrivate.setValue(this, allowPrivate);
    }

    public String getDebugBinaryPath() {
        String value = myDebugBinaryPath.getValue(this);
        return value != null ? value : "";
    }

    public void setDebugBinaryPath(String debugBinaryPath) {
        myDebugBinaryPath.setValue(this, debugBinaryPath);
    }
}
