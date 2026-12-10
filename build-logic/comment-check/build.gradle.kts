plugins {
    `kotlin-dsl`
}

gradlePlugin {
    plugins {
        register("commentCheck") {
            id = "startcup.comment-check"
            implementationClass = "com.startcup.buildlogic.CommentCheckPlugin"
        }
    }
}

dependencies {
    testImplementation(libs.junit)
}
