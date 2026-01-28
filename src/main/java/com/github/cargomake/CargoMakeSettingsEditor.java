package com.github.cargomake;

import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory;
import com.intellij.openapi.options.SettingsEditor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.ComboBox;
import com.intellij.openapi.ui.TextFieldWithBrowseButton;
import com.intellij.ui.CollectionComboBoxModel;
import com.intellij.ui.components.JBCheckBox;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBTextField;
import com.intellij.util.ui.FormBuilder;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.event.ItemEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CargoMakeSettingsEditor extends SettingsEditor<CargoMakeConfiguration> {

    private final Project project;
    private final MakefileParser parser = new MakefileParser();
    private final List<CargoMakeTask> tasks = new ArrayList<>();

    private final ComboBox<String> taskComboBox;
    private final JBTextField argumentsField = new JBTextField();
    private final JBTextField profileField = new JBTextField();
    private final TextFieldWithBrowseButton makefilePathField = new TextFieldWithBrowseButton();
    private final TextFieldWithBrowseButton workingDirectoryField = new TextFieldWithBrowseButton();
    private final JBTextField environmentVariablesField = new JBTextField();
    private final JBCheckBox allowPrivateCheckbox = new JBCheckBox("Allow private tasks");
    private final TextFieldWithBrowseButton debugBinaryPathField = new TextFieldWithBrowseButton();
    private final JPanel myPanel;

    @SuppressWarnings("deprecation")
    public CargoMakeSettingsEditor(Project project) {
        this.project = project;

        taskComboBox = new ComboBox<>();
        taskComboBox.setEditable(true);

        makefilePathField.addBrowseFolderListener(
                "Select Makefile.toml",
                "Select the Makefile.toml file",
                project,
                FileChooserDescriptorFactory.createSingleFileDescriptor("toml")
        );

        workingDirectoryField.addBrowseFolderListener(
                "Select Working Directory",
                "Select the working directory for the cargo-make task",
                project,
                FileChooserDescriptorFactory.createSingleFolderDescriptor()
        );

        debugBinaryPathField.addBrowseFolderListener(
                "Select Debug Binary",
                "Select the binary executable to debug (usually in target/debug/ or target/release/)",
                project,
                FileChooserDescriptorFactory.createSingleFileDescriptor()
        );

        DocumentListener makefileDocListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { reloadTasks(); }
            @Override
            public void removeUpdate(DocumentEvent e) { reloadTasks(); }
            @Override
            public void changedUpdate(DocumentEvent e) { reloadTasks(); }
        };
        makefilePathField.getTextField().getDocument().addDocumentListener(makefileDocListener);

        DocumentListener workDirDocListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { reloadTasksIfNoMakefile(); }
            @Override
            public void removeUpdate(DocumentEvent e) { reloadTasksIfNoMakefile(); }
            @Override
            public void changedUpdate(DocumentEvent e) { reloadTasksIfNoMakefile(); }
        };
        workingDirectoryField.getTextField().getDocument().addDocumentListener(workDirDocListener);

        allowPrivateCheckbox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED || e.getStateChange() == ItemEvent.DESELECTED) {
                updateTaskComboBox();
            }
        });

        myPanel = FormBuilder.createFormBuilder()
                .addLabeledComponent("Task:", taskComboBox)
                .addComponentToRightColumn(new JBLabel("Task name to run (parsed from Makefile.toml)"))
                .addLabeledComponent("Arguments:", argumentsField)
                .addComponentToRightColumn(new JBLabel("Additional arguments passed to the task"))
                .addLabeledComponent("Profile:", profileField)
                .addComponentToRightColumn(new JBLabel("Profile to use (e.g., development, production)"))
                .addLabeledComponent("Makefile:", makefilePathField)
                .addComponentToRightColumn(new JBLabel("Path to Makefile.toml (optional, uses default if empty)"))
                .addLabeledComponent("Working directory:", workingDirectoryField)
                .addLabeledComponent("Environment variables:", environmentVariablesField)
                .addComponentToRightColumn(new JBLabel("Format: VAR1=value1;VAR2=value2"))
                .addComponent(allowPrivateCheckbox)
                .addComponentToRightColumn(new JBLabel("Allow running private tasks (prefixed with underscore)"))
                .addLabeledComponent("Debug binary:", debugBinaryPathField)
                .addComponentToRightColumn(new JBLabel("Path to binary for debugging (leave empty to disable debugging)"))
                .getPanel();
    }

    private void reloadTasksIfNoMakefile() {
        if (makefilePathField.getText().isBlank()) {
            reloadTasks();
        }
    }

    private void reloadTasks() {
        String makefilePath = resolveMakefilePath();
        tasks.clear();
        if (makefilePath != null) {
            tasks.addAll(parser.parseTasks(makefilePath));
        }
        updateTaskComboBox();
    }

    private String resolveMakefilePath() {
        String explicitPath = makefilePathField.getText();
        if (!explicitPath.isBlank()) {
            return explicitPath;
        }

        String workDir = workingDirectoryField.getText();
        if (workDir.isBlank()) {
            workDir = project.getBasePath();
        }
        if (workDir != null) {
            File defaultMakefile = new File(workDir, "Makefile.toml");
            if (defaultMakefile.exists()) {
                return defaultMakefile.getAbsolutePath();
            }
        }
        return null;
    }

    private void updateTaskComboBox() {
        Object currentItem = taskComboBox.getEditor().getItem();
        String currentSelection = currentItem != null ? currentItem.toString() : "";
        boolean showPrivate = allowPrivateCheckbox.isSelected();

        List<String> taskNames = tasks.stream()
                .filter(t -> showPrivate || !t.isPrivate())
                .map(CargoMakeTask::name)
                .collect(Collectors.toList());

        taskComboBox.setModel(new CollectionComboBoxModel<>(taskNames));

        if (!currentSelection.isBlank()) {
            taskComboBox.getEditor().setItem(currentSelection);
        }
    }

    @Override
    protected void resetEditorFrom(CargoMakeConfiguration configuration) {
        makefilePathField.setText(configuration.getMakefilePath());

        String workDir = configuration.getWorkingDirectory();
        if (workDir.isEmpty()) {
            String basePath = project.getBasePath();
            workingDirectoryField.setText(basePath != null ? basePath : "");
        } else {
            workingDirectoryField.setText(workDir);
        }
        allowPrivateCheckbox.setSelected(configuration.getAllowPrivate());

        reloadTasks();

        taskComboBox.getEditor().setItem(configuration.getTask());
        argumentsField.setText(configuration.getArguments());
        profileField.setText(configuration.getProfile());
        environmentVariablesField.setText(configuration.getEnvironmentVariables());
        debugBinaryPathField.setText(configuration.getDebugBinaryPath());
    }

    @Override
    protected void applyEditorTo(@NotNull CargoMakeConfiguration configuration) {
        Object taskItem = taskComboBox.getEditor().getItem();
        configuration.setTask(taskItem != null ? taskItem.toString() : "");
        configuration.setArguments(argumentsField.getText());
        configuration.setProfile(profileField.getText());
        configuration.setMakefilePath(makefilePathField.getText());
        configuration.setWorkingDirectory(workingDirectoryField.getText());
        configuration.setEnvironmentVariables(environmentVariablesField.getText());
        configuration.setAllowPrivate(allowPrivateCheckbox.isSelected());
        configuration.setDebugBinaryPath(debugBinaryPathField.getText());
    }

    @NotNull
    @Override
    protected JComponent createEditor() {
        return myPanel;
    }
}
