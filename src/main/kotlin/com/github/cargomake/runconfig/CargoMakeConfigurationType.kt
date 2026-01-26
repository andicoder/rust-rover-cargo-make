package com.github.cargomake.runconfig

import com.intellij.execution.configurations.ConfigurationFactory
import com.intellij.execution.configurations.ConfigurationType
import com.intellij.execution.configurations.ConfigurationTypeUtil
import com.intellij.icons.AllIcons
import javax.swing.Icon

class CargoMakeConfigurationType : ConfigurationType {
    override fun getDisplayName(): String = "Cargo Make"

    override fun getConfigurationTypeDescription(): String = "Run cargo-make tasks"

    override fun getIcon(): Icon = AllIcons.Actions.Execute

    override fun getId(): String = "CargoMakeConfiguration"

    override fun getConfigurationFactories(): Array<ConfigurationFactory> {
        return arrayOf(CargoMakeConfigurationFactory(this))
    }

    companion object {
        val INSTANCE: CargoMakeConfigurationType
            get() = ConfigurationTypeUtil.findConfigurationType(CargoMakeConfigurationType::class.java)
    }
}
