package com.github.cargomake;

import org.jetbrains.annotations.Nullable;

public record CargoMakeTask(String name, String description, boolean isPrivate) {

    public CargoMakeTask(String name, @Nullable String description, boolean isPrivate) {
        this.name = name;
        this.description = description;
        this.isPrivate = isPrivate;
    }

    @Override
    @Nullable
    public String description() {
        return description;
    }
}
