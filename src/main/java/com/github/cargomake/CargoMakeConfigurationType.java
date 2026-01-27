package com.github.cargomake;

import com.intellij.execution.configurations.ConfigurationFactory;
import com.intellij.execution.configurations.ConfigurationType;
import com.intellij.execution.configurations.ConfigurationTypeUtil;
import com.intellij.icons.AllIcons;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;

public class CargoMakeConfigurationType implements ConfigurationType {

    static final String ID = "CargoMakeConfiguration";

    @NotNull
    @Override
    public String getDisplayName() {
        return "Cargo Make";
    }

    @NotNull
    @Override
    public String getConfigurationTypeDescription() {
        return "Run cargo-make tasks";
    }

    @NotNull
    @Override
    public Icon getIcon() {
        return AllIcons.Actions.Execute;
    }

    @NotNull
    @Override
    public String getId() {
        return ID;
    }

    @NotNull
    @Override
    public ConfigurationFactory[] getConfigurationFactories() {
        return new ConfigurationFactory[]{new CargoMakeConfigurationFactory(this)};
    }

    public static CargoMakeConfigurationType getInstance() {
        return ConfigurationTypeUtil.findConfigurationType(CargoMakeConfigurationType.class);
    }
}
