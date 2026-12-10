package com.startcup.buildlogic

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.SetProperty
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.UntrackedTask
import org.gradle.process.ExecOperations
import java.io.ByteArrayOutputStream
import java.io.File
import javax.inject.Inject

@UntrackedTask(because = "The files to inspect come from git at execution time")
abstract class CommentCheckTask
    @Inject
    constructor(
        private val execOperations: ExecOperations,
    ) : DefaultTask() {
        @get:Internal
        abstract val repositoryRoot: DirectoryProperty

        @get:Internal
        abstract val excludedPaths: SetProperty<String>

        @TaskAction
        fun verify() {
            val root = repositoryRoot.get().asFile
            val excluded = excludedPaths.get()
            val violations =
                listRepositoryFiles(root)
                    .filterNot { it in excluded }
                    .flatMap { path -> violationsIn(root, path) }
            if (violations.isNotEmpty()) {
                throw GradleException(
                    "Comentários encontrados (${violations.size}):\n" + violations.joinToString("\n"),
                )
            }
            logger.lifecycle("Nenhum comentário encontrado.")
        }

        private fun listRepositoryFiles(root: File): List<String> {
            val output = ByteArrayOutputStream()
            execOperations.exec {
                workingDir = root
                commandLine("git", "ls-files", "-z", "--cached", "--others", "--exclude-standard")
                standardOutput = output
            }
            return output.toString(Charsets.UTF_8).split('\u0000').filter(String::isNotEmpty).distinct()
        }

        private fun violationsIn(
            root: File,
            path: String,
        ): List<String> {
            val scanner = CommentScanners.forPath(path) ?: return emptyList()
            val file = root.resolve(path)
            if (!file.isFile) return emptyList()
            return scanner.scan(file.readText()).map { finding ->
                "$path:${finding.line}:${finding.column}: comentário encontrado: ${finding.excerpt}"
            }
        }
    }
