package com.startcup.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project

class CommentCheckPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.tasks.register("checkNoComments", CommentCheckTask::class.java) {
            group = "verification"
            description = "Fails when a versioned development file contains a comment."
            repositoryRoot.set(target.layout.projectDirectory)
        }
    }
}
