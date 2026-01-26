package com.github.cargomake.runconfig

import com.intellij.execution.actions.ConfigurationContext
import com.intellij.execution.actions.LazyRunConfigurationProducer
import com.intellij.execution.configurations.ConfigurationFactory
import com.intellij.openapi.util.Ref
import com.intellij.psi.PsiElement

class CargoMakeRunConfigurationProducer : LazyRunConfigurationProducer<CargoMakeRunConfiguration>() {

    override fun getConfigurationFactory(): ConfigurationFactory {
        return CargoMakeConfigurationType.INSTANCE.configurationFactories[0]
    }

    override fun isConfigurationFromContext(
        configuration: CargoMakeRunConfiguration,
        context: ConfigurationContext
    ): Boolean {
        val psiFile = context.psiLocation?.containingFile ?: return false
        val virtualFile = psiFile.virtualFile ?: return false

        // Match if we're in a Makefile.toml file
        if (virtualFile.name == "Makefile.toml") {
            return configuration.workingDirectory == virtualFile.parent?.path
        }

        return false
    }

    override fun setupConfigurationFromContext(
        configuration: CargoMakeRunConfiguration,
        context: ConfigurationContext,
        sourceElement: Ref<PsiElement>
    ): Boolean {
        val psiFile = context.psiLocation?.containingFile ?: return false
        val virtualFile = psiFile.virtualFile ?: return false

        // Only auto-create for Makefile.toml files
        if (virtualFile.name != "Makefile.toml") {
            return false
        }

        val projectDir = virtualFile.parent?.path ?: return false

        configuration.name = "cargo make default"
        configuration.task = "default"
        configuration.workingDirectory = projectDir

        return true
    }
}
