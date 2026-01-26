package com.github.cargomake.runconfig

import com.intellij.execution.configurations.ConfigurationFactory
import com.intellij.execution.configurations.ConfigurationType
import com.intellij.execution.configurations.RunConfiguration
import com.intellij.openapi.components.BaseState
import com.intellij.openapi.project.Project

class CargoMakeConfigurationFactory(type: ConfigurationType) : ConfigurationFactory(type) {
    override fun getId(): String = "CargoMakeConfigurationFactory"

    override fun createTemplateConfiguration(project: Project): RunConfiguration {
        return CargoMakeRunConfiguration(project, this, "Cargo Make")
    }

    override fun getOptionsClass(): Class<out BaseState> = CargoMakeRunConfigurationOptions::class.java
}
