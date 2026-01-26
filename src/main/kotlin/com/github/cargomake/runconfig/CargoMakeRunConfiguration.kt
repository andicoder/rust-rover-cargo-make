package com.github.cargomake.runconfig

import com.intellij.execution.Executor
import com.intellij.execution.configurations.*
import com.intellij.execution.runners.ExecutionEnvironment
import com.intellij.openapi.options.SettingsEditor
import com.intellij.openapi.project.Project

class CargoMakeRunConfiguration(
    project: Project,
    factory: ConfigurationFactory,
    name: String
) : RunConfigurationBase<CargoMakeRunConfigurationOptions>(project, factory, name) {

    override fun getOptions(): CargoMakeRunConfigurationOptions {
        return super.getOptions() as CargoMakeRunConfigurationOptions
    }

    var task: String
        get() = options.task
        set(value) {
            options.task = value
        }

    var arguments: String
        get() = options.arguments
        set(value) {
            options.arguments = value
        }

    var profile: String
        get() = options.profile
        set(value) {
            options.profile = value
        }

    var makefilePath: String
        get() = options.makefilePath
        set(value) {
            options.makefilePath = value
        }

    var workingDirectory: String
        get() = options.workingDirectory
        set(value) {
            options.workingDirectory = value
        }

    var environmentVariables: String
        get() = options.environmentVariables
        set(value) {
            options.environmentVariables = value
        }

    var allowPrivate: Boolean
        get() = options.allowPrivate
        set(value) {
            options.allowPrivate = value
        }

    override fun getConfigurationEditor(): SettingsEditor<out RunConfiguration> {
        return CargoMakeSettingsEditor(project)
    }

    override fun getState(executor: Executor, environment: ExecutionEnvironment): RunProfileState {
        return CargoMakeCommandLineState(environment, this)
    }

    override fun checkConfiguration() {
        if (task.isBlank()) {
            throw RuntimeConfigurationError("Task name is not specified")
        }
    }
}
