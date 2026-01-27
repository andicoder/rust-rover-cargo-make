package com.github.cargomake;

import com.intellij.execution.configurations.RunProfile;
import com.intellij.execution.configurations.RunnerSettings;
import com.intellij.execution.executors.DefaultDebugExecutor;
import com.intellij.execution.runners.GenericProgramRunner;
import org.jetbrains.annotations.NotNull;

public class CargoMakeProgramRunner extends GenericProgramRunner<RunnerSettings> {

    @NotNull
    @Override
    public String getRunnerId() {
        return "CargoMakeProgramRunner";
    }

    @Override
    public boolean canRun(@NotNull String executorId, @NotNull RunProfile profile) {
        return profile instanceof CargoMakeConfiguration
                && DefaultDebugExecutor.EXECUTOR_ID.equals(executorId);
    }
}
