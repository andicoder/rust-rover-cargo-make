package com.github.cargomake.runconfig

import com.github.cargomake.parser.CargoMakeTask
import com.github.cargomake.parser.MakefileParser
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.options.SettingsEditor
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.ComboBox
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.ui.CollectionComboBoxModel
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBTextField
import com.intellij.ui.dsl.builder.*
import java.awt.event.ItemEvent
import java.io.File
import javax.swing.JComponent

class CargoMakeSettingsEditor(private val project: Project) : SettingsEditor<CargoMakeRunConfiguration>() {
    private val parser = MakefileParser()
    private var tasks = mutableListOf<CargoMakeTask>()

    private val taskComboBox = ComboBox<String>().apply {
        isEditable = true
    }
    private val argumentsField = JBTextField()
    private val profileField = JBTextField()
    private val makefilePathField = TextFieldWithBrowseButton()
    private val workingDirectoryField = TextFieldWithBrowseButton()
    private val environmentVariablesField = JBTextField()
    private val allowPrivateCheckbox = JBCheckBox("Allow private tasks")

    init {
        @Suppress("DEPRECATION")
        makefilePathField.addBrowseFolderListener(
            "Select Makefile.toml",
            "Select the Makefile.toml file",
            project,
            FileChooserDescriptorFactory.createSingleFileDescriptor("toml")
        )

        @Suppress("DEPRECATION")
        workingDirectoryField.addBrowseFolderListener(
            "Select Working Directory",
            "Select the working directory for the cargo-make task",
            project,
            FileChooserDescriptorFactory.createSingleFolderDescriptor()
        )

        // Reload tasks when makefile path changes
        makefilePathField.textField.document.addDocumentListener(object : javax.swing.event.DocumentListener {
            override fun insertUpdate(e: javax.swing.event.DocumentEvent?) = reloadTasks()
            override fun removeUpdate(e: javax.swing.event.DocumentEvent?) = reloadTasks()
            override fun changedUpdate(e: javax.swing.event.DocumentEvent?) = reloadTasks()
        })

        // Reload tasks when working directory changes (to find default Makefile.toml)
        workingDirectoryField.textField.document.addDocumentListener(object : javax.swing.event.DocumentListener {
            override fun insertUpdate(e: javax.swing.event.DocumentEvent?) = reloadTasksIfNoMakefile()
            override fun removeUpdate(e: javax.swing.event.DocumentEvent?) = reloadTasksIfNoMakefile()
            override fun changedUpdate(e: javax.swing.event.DocumentEvent?) = reloadTasksIfNoMakefile()
        })

        // Reload tasks when allow private changes
        allowPrivateCheckbox.addItemListener { e ->
            if (e.stateChange == ItemEvent.SELECTED || e.stateChange == ItemEvent.DESELECTED) {
                updateTaskComboBox()
            }
        }
    }

    private fun reloadTasksIfNoMakefile() {
        if (makefilePathField.text.isBlank()) {
            reloadTasks()
        }
    }

    private fun reloadTasks() {
        val makefilePath = resolveMakefilePath()
        tasks.clear()
        if (makefilePath != null) {
            tasks.addAll(parser.parseTasks(makefilePath))
        }
        updateTaskComboBox()
    }

    private fun resolveMakefilePath(): String? {
        val explicitPath = makefilePathField.text
        if (explicitPath.isNotBlank()) {
            return explicitPath
        }

        val workDir = workingDirectoryField.text.ifBlank { project.basePath }
        if (workDir != null) {
            val defaultMakefile = File(workDir, "Makefile.toml")
            if (defaultMakefile.exists()) {
                return defaultMakefile.absolutePath
            }
        }
        return null
    }

    private fun updateTaskComboBox() {
        val currentSelection = taskComboBox.editor.item?.toString() ?: ""
        val showPrivate = allowPrivateCheckbox.isSelected

        val taskNames = tasks
            .filter { showPrivate || !it.isPrivate }
            .map { it.name }

        taskComboBox.model = CollectionComboBoxModel(taskNames)

        // Restore selection
        if (currentSelection.isNotBlank()) {
            taskComboBox.editor.item = currentSelection
        }
    }

    override fun resetEditorFrom(configuration: CargoMakeRunConfiguration) {
        makefilePathField.text = configuration.makefilePath
        workingDirectoryField.text = configuration.workingDirectory.ifEmpty { project.basePath ?: "" }
        allowPrivateCheckbox.isSelected = configuration.allowPrivate

        reloadTasks()

        taskComboBox.editor.item = configuration.task
        argumentsField.text = configuration.arguments
        profileField.text = configuration.profile
        environmentVariablesField.text = configuration.environmentVariables
    }

    override fun applyEditorTo(configuration: CargoMakeRunConfiguration) {
        configuration.task = taskComboBox.editor.item?.toString() ?: ""
        configuration.arguments = argumentsField.text
        configuration.profile = profileField.text
        configuration.makefilePath = makefilePathField.text
        configuration.workingDirectory = workingDirectoryField.text
        configuration.environmentVariables = environmentVariablesField.text
        configuration.allowPrivate = allowPrivateCheckbox.isSelected
    }

    override fun createEditor(): JComponent {
        return panel {
            row("Task:") {
                cell(taskComboBox)
                    .columns(COLUMNS_LARGE)
                    .comment("Task name to run (parsed from Makefile.toml)")
            }
            row("Arguments:") {
                cell(argumentsField)
                    .columns(COLUMNS_LARGE)
                    .comment("Additional arguments passed to the task")
            }
            row("Profile:") {
                cell(profileField)
                    .columns(COLUMNS_MEDIUM)
                    .comment("Profile to use (e.g., development, production)")
            }
            row("Makefile:") {
                cell(makefilePathField)
                    .columns(COLUMNS_LARGE)
                    .comment("Path to Makefile.toml (optional, uses default if empty)")
            }
            row("Working directory:") {
                cell(workingDirectoryField)
                    .columns(COLUMNS_LARGE)
            }
            row("Environment variables:") {
                cell(environmentVariablesField)
                    .columns(COLUMNS_LARGE)
                    .comment("Format: VAR1=value1;VAR2=value2")
            }
            row {
                cell(allowPrivateCheckbox)
                    .comment("Allow running private tasks (prefixed with underscore)")
            }
        }
    }
}
