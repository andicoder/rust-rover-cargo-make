package com.github.cargomake.runconfig

import com.intellij.execution.configurations.CommandLineState
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.ColoredProcessHandler
import com.intellij.execution.process.ProcessHandler
import com.intellij.execution.process.ProcessTerminatedListener
import com.intellij.execution.runners.ExecutionEnvironment
import java.io.File

class CargoMakeCommandLineState(
    environment: ExecutionEnvironment,
    private val configuration: CargoMakeRunConfiguration
) : CommandLineState(environment) {

    override fun startProcess(): ProcessHandler {
        val commandLine = GeneralCommandLine()
            .withExePath("cargo")
            .withParameters(buildParameters())
            .withWorkDirectory(getWorkDirectory())
            .withEnvironment(parseEnvironmentVariables())
            .withCharset(Charsets.UTF_8)

        val processHandler = ColoredProcessHandler(commandLine)
        ProcessTerminatedListener.attach(processHandler)
        return processHandler
    }

    private fun buildParameters(): List<String> {
        val params = mutableListOf("make")

        // Add profile if specified
        if (configuration.profile.isNotBlank()) {
            params.add("--profile")
            params.add(configuration.profile.trim())
        }

        // Add makefile path if specified
        if (configuration.makefilePath.isNotBlank()) {
            params.add("--makefile")
            params.add(configuration.makefilePath.trim())
        }

        // Add allow-private flag if enabled
        if (configuration.allowPrivate) {
            params.add("--allow-private")
        }

        // Add the task name
        if (configuration.task.isNotBlank()) {
            params.add(configuration.task.trim())
        }

        // Add additional arguments
        if (configuration.arguments.isNotBlank()) {
            params.addAll(configuration.arguments.trim().split("\\s+".toRegex()))
        }

        return params
    }

    private fun getWorkDirectory(): File {
        val workDir = configuration.workingDirectory
        return if (workDir.isNotBlank()) {
            File(workDir)
        } else {
            File(environment.project.basePath ?: ".")
        }
    }

    private fun parseEnvironmentVariables(): Map<String, String> {
        val envVars = mutableMapOf<String, String>()
        val envString = configuration.environmentVariables

        if (envString.isNotBlank()) {
            envString.split(";").forEach { pair ->
                val parts = pair.split("=", limit = 2)
                if (parts.size == 2) {
                    envVars[parts[0].trim()] = parts[1].trim()
                }
            }
        }

        return envVars
    }
}
