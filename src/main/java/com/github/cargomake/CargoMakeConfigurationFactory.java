package com.github.cargomake;

import com.intellij.execution.configurations.ConfigurationFactory;
import com.intellij.execution.configurations.ConfigurationType;
import com.intellij.execution.configurations.RunConfiguration;
import com.intellij.openapi.components.BaseState;
import com.intellij.openapi.project.Project;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CargoMakeConfigurationFactory extends ConfigurationFactory {

    protected CargoMakeConfigurationFactory(ConfigurationType type) {
        super(type);
    }

    @Override
    public @NotNull String getId() {
        return CargoMakeConfigurationType.ID;
    }

    @NotNull
    @Override
    public RunConfiguration createTemplateConfiguration(
            @NotNull Project project) {
        return new CargoMakeConfiguration(project, this, "CargoMake");
    }

    @Nullable
    @Override
    public Class<? extends BaseState> getOptionsClass() {
        return CargoMakeConfigurationOptions.class;
    }

}
