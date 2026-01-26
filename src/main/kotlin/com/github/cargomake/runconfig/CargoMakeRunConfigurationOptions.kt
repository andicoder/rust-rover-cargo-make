package com.github.cargomake.runconfig

import com.intellij.execution.configurations.RunConfigurationOptions
import com.intellij.openapi.components.StoredProperty

class CargoMakeRunConfigurationOptions : RunConfigurationOptions() {
    private val myTask: StoredProperty<String?> = string("").provideDelegate(this, "task")
    private val myArguments: StoredProperty<String?> = string("").provideDelegate(this, "arguments")
    private val myProfile: StoredProperty<String?> = string("").provideDelegate(this, "profile")
    private val myMakefilePath: StoredProperty<String?> = string("").provideDelegate(this, "makefilePath")
    private val myWorkingDirectory: StoredProperty<String?> = string("").provideDelegate(this, "workingDirectory")
    private val myEnvironmentVariables: StoredProperty<String?> = string("").provideDelegate(this, "environmentVariables")
    private val myAllowPrivate: StoredProperty<Boolean> = property(false).provideDelegate(this, "allowPrivate")

    var task: String
        get() = myTask.getValue(this) ?: ""
        set(value) = myTask.setValue(this, value)

    var arguments: String
        get() = myArguments.getValue(this) ?: ""
        set(value) = myArguments.setValue(this, value)

    var profile: String
        get() = myProfile.getValue(this) ?: ""
        set(value) = myProfile.setValue(this, value)

    var makefilePath: String
        get() = myMakefilePath.getValue(this) ?: ""
        set(value) = myMakefilePath.setValue(this, value)

    var workingDirectory: String
        get() = myWorkingDirectory.getValue(this) ?: ""
        set(value) = myWorkingDirectory.setValue(this, value)

    var environmentVariables: String
        get() = myEnvironmentVariables.getValue(this) ?: ""
        set(value) = myEnvironmentVariables.setValue(this, value)

    var allowPrivate: Boolean
        get() = myAllowPrivate.getValue(this)
        set(value) = myAllowPrivate.setValue(this, value)
}
