package com.github.cargomake;

import com.intellij.execution.configurations.ConfigurationTypeBase;
import com.intellij.icons.AllIcons;
import com.intellij.openapi.util.NotNullLazyValue;

final class CargoMakeConfigurationType extends ConfigurationTypeBase {

    static final String ID = "CargoMakeConfiguration";

    CargoMakeConfigurationType() {
        super(ID, "CargoMake", "CargoMake run configuration type",
                NotNullLazyValue.createValue(() -> AllIcons.Nodes.Console));
        addFactory(new CargoMakeConfigurationFactory(this));
    }

}
