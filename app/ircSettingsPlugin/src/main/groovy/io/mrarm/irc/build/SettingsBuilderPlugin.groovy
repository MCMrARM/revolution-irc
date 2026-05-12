package io.mrarm.irc.build

import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import org.gradle.api.DefaultTask
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction

public class SettingsBuilderPlugin implements Plugin<Project> {

    @Override
    void apply(Project project) {
        project.plugins.withId("com.android.application") {
            def androidComponents = project.extensions.getByType(ApplicationAndroidComponentsExtension)

            androidComponents.onVariants(androidComponents.selector().all()) { variant ->
                def genTask = project.tasks.register("generateSettings${variant.name.capitalize()}", GenerateSettingsTask) {
                    settingsFile.set(project.file("settings.yml"))
                    outputDir.set(project.layout.buildDirectory.dir("generated/source/settings/${variant.name}"))
                }
                variant.sources.java.addGeneratedSourceDirectory(genTask, { it.outputDir })
            }
        }
    }

}

abstract class GenerateSettingsTask extends DefaultTask {
    @InputFile
    abstract RegularFileProperty getSettingsFile()

    @OutputDirectory
    abstract DirectoryProperty getOutputDir()

    @TaskAction
    void generate() {
        SettingsBuilder.generateJavaFiles(settingsFile.get().asFile, outputDir.get().asFile)
    }
}

