package com.github.cargomake;

import com.intellij.execution.actions.ConfigurationContext;
import com.intellij.execution.actions.LazyRunConfigurationProducer;
import com.intellij.execution.configurations.ConfigurationFactory;
import com.intellij.openapi.util.Ref;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;

public class CargoMakeRunConfigurationProducer extends LazyRunConfigurationProducer<CargoMakeConfiguration> {

    @NotNull
    @Override
    public ConfigurationFactory getConfigurationFactory() {
        return CargoMakeConfigurationType.getInstance().getConfigurationFactories()[0];
    }

    @Override
    public boolean isConfigurationFromContext(
            @NotNull CargoMakeConfiguration configuration,
            @NotNull ConfigurationContext context) {
        PsiElement psiLocation = context.getPsiLocation();
        if (psiLocation == null) return false;

        PsiFile psiFile = psiLocation.getContainingFile();
        if (psiFile == null) return false;

        VirtualFile virtualFile = psiFile.getVirtualFile();
        if (virtualFile == null) return false;

        if ("Makefile.toml".equals(virtualFile.getName())) {
            VirtualFile parent = virtualFile.getParent();
            return parent != null && parent.getPath().equals(configuration.getWorkingDirectory());
        }

        return false;
    }

    @Override
    protected boolean setupConfigurationFromContext(
            @NotNull CargoMakeConfiguration configuration,
            @NotNull ConfigurationContext context,
            @NotNull Ref<PsiElement> sourceElement) {
        PsiElement psiLocation = context.getPsiLocation();
        if (psiLocation == null) return false;

        PsiFile psiFile = psiLocation.getContainingFile();
        if (psiFile == null) return false;

        VirtualFile virtualFile = psiFile.getVirtualFile();
        if (virtualFile == null) return false;

        if (!"Makefile.toml".equals(virtualFile.getName())) {
            return false;
        }

        VirtualFile parent = virtualFile.getParent();
        if (parent == null) return false;

        String projectDir = parent.getPath();

        configuration.setName("cargo make default");
        configuration.setTask("default");
        configuration.setWorkingDirectory(projectDir);

        return true;
    }
}
