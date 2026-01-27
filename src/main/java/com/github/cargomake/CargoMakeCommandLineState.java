package com.github.cargomake;

import com.intellij.execution.ExecutionException;
import com.intellij.execution.configurations.CommandLineState;
import com.intellij.execution.configurations.GeneralCommandLine;
import com.intellij.execution.process.ColoredProcessHandler;
import com.intellij.execution.process.ProcessHandler;
import com.intellij.execution.process.ProcessTerminatedListener;
import com.intellij.execution.runners.ExecutionEnvironment;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CargoMakeCommandLineState extends CommandLineState {

    private final CargoMakeConfiguration configuration;

    public CargoMakeCommandLineState(ExecutionEnvironment environment,
                                     CargoMakeConfiguration configuration) {
        super(environment);
        this.configuration = configuration;
    }

    @NotNull
    @Override
    protected ProcessHandler startProcess() throws ExecutionException {
        GeneralCommandLine commandLine = new GeneralCommandLine()
                .withExePath("cargo")
                .withParameters(buildParameters())
                .withWorkDirectory(getWorkDirectory())
                .withEnvironment(parseEnvironmentVariables())
                .withCharset(StandardCharsets.UTF_8);

        ColoredProcessHandler processHandler = new ColoredProcessHandler(commandLine);
        ProcessTerminatedListener.attach(processHandler);
        return processHandler;
    }

    private List<String> buildParameters() {
        List<String> params = new ArrayList<>();
        params.add("make");

        String profile = configuration.getProfile();
        if (profile != null && !profile.isBlank()) {
            params.add("--profile");
            params.add(profile.trim());
        }

        String makefilePath = configuration.getMakefilePath();
        if (makefilePath != null && !makefilePath.isBlank()) {
            params.add("--makefile");
            params.add(makefilePath.trim());
        }

        if (configuration.getAllowPrivate()) {
            params.add("--allow-private");
        }

        String task = configuration.getTask();
        if (task != null && !task.isBlank()) {
            params.add(task.trim());
        }

        String arguments = configuration.getArguments();
        if (arguments != null && !arguments.isBlank()) {
            for (String arg : arguments.trim().split("\\s+")) {
                params.add(arg);
            }
        }

        return params;
    }

    private File getWorkDirectory() {
        String workDir = configuration.getWorkingDirectory();
        if (workDir != null && !workDir.isBlank()) {
            return new File(workDir);
        }
        String basePath = getEnvironment().getProject().getBasePath();
        return new File(basePath != null ? basePath : ".");
    }

    private Map<String, String> parseEnvironmentVariables() {
        Map<String, String> envVars = new HashMap<>();
        String envString = configuration.getEnvironmentVariables();

        if (envString != null && !envString.isBlank()) {
            for (String pair : envString.split(";")) {
                String[] parts = pair.split("=", 2);
                if (parts.length == 2) {
                    envVars.put(parts[0].trim(), parts[1].trim());
                }
            }
        }

        return envVars;
    }
}
