plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

// "Jump to step N" (the Run configurations in .run/): if you fall behind, this saves your work to a branch of its
// own and puts the code of step N in place, the code right after the solution of that step.
val courseRepo = "https://github.com/BulatMukhutdinovEd/AndroidStateOfTheApp-Template.git"

tasks.register("jumpToStep") {
    group = "course"
    description = "Saves your work to a branch, then puts the code of step N in place (-Pstep=N)."
    val step = providers.gradleProperty("step")
    val source = providers.gradleProperty("courseRepo").orElse(courseRepo)
    val dir = rootDir
    doLast {
        fun git(vararg args: String, check: Boolean = true): String {
            val process = ProcessBuilder(listOf("git") + args).directory(dir).redirectErrorStream(true).start()
            val out = process.inputStream.bufferedReader().readText().trim()
            if (process.waitFor() != 0 && check) {
                throw GradleException("git ${args.joinToString(" ")} failed:\n$out")
            }
            return out
        }

        val n = step.orNull?.toIntOrNull() ?: throw GradleException("Which step? Run it with -Pstep=N.")
        val tag = "step-$n"
        // the steps are tags of the course repository: a fork does not get them with Sync fork
        git("fetch", "--quiet", "--force", source.get(), "refs/tags/step-*:refs/tags/step-*", check = false)
        if (git("tag", "--list", tag).isEmpty()) {
            throw GradleException("There is no $tag yet. Check the internet connection, or the number of the step.")
        }

        val branch = git("rev-parse", "--abbrev-ref", "HEAD").let { if (it == "HEAD") "main" else it }
        var saved = ""
        if (git("status", "--porcelain").isNotEmpty()) {
            val time = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmmss"))
            saved = "my-work-before-$tag-$time"
            val who = if (git("config", "user.email", check = false).isEmpty()) {
                arrayOf("-c", "user.name=Student", "-c", "user.email=student@example.com")
            } else {
                emptyArray()
            }
            git("switch", "--quiet", "--create", saved)
            git("add", "--all")
            git(*who, "commit", "--quiet", "--message", "My work before the jump to $tag")
            git("switch", "--quiet", branch)
        }

        // the files of the step; your branch and its history stay as they are
        git("restore", "--source=$tag", "--staged", "--worktree", "--", ".")
        git("reset", "--quiet")
        println("Done: the code of $tag is in place.")
        if (saved.isNotEmpty()) println("Your work before the jump is in the branch $saved.")
        println("If Android Studio shows Sync Now, click it.")
    }
}
