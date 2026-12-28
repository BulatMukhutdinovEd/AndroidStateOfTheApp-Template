plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.androidx.room3) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.firebase.crashlytics) apply false
}

// "LN: Step M" (the Run configurations in .run/, a folder for each lecture): if you fall behind, this saves your work
// to a branch of its own and puts the code of step M of lecture N in place, the code right after its solution.
// "LN: Start" does the same with the start of lecture N: its new code, with the solutions of the lectures before it.
// Your own theme from Material Theme Builder (lecture 5) stays: where the step has these files, yours are kept.
val courseRepo = "https://github.com/BulatMukhutdinovEd/AndroidStateOfTheApp-Template.git"
val yourOwnFiles = listOf(
    "week1/app/src/main/kotlin/Color.kt",
    "week1/app/src/main/kotlin/Theme.kt",
    "week1/app/src/main/kotlin/Type.kt",
    "week1/app/src/main/res/values/font_certs.xml",
)

tasks.register("jumpToStep") {
    group = "course"
    description = "Saves your work to a branch, then puts the start of lecture N in place (-Plecture=N), or step M of it (-Plecture=N -Pstep=M)."
    val step = providers.gradleProperty("step")
    val lecture = providers.gradleProperty("lecture")
    val source = providers.gradleProperty("courseRepo").orElse(courseRepo)
    val dir = rootDir
    val keep = yourOwnFiles
    doLast {
        fun git(vararg args: String, check: Boolean = true): String {
            val process = ProcessBuilder(listOf("git") + args).directory(dir).redirectErrorStream(true).start()
            val out = process.inputStream.bufferedReader().readText().trim()
            if (process.waitFor() != 0 && check) {
                throw GradleException("git ${args.joinToString(" ")} failed:\n$out")
            }
            return out
        }

        val n = lecture.orNull?.toIntOrNull()
            ?: throw GradleException("Which lecture? Run it with -Plecture=N.")
        val tag = step.orNull?.toIntOrNull()?.let { "lecture-$n-step-$it" } ?: "lecture-$n"
        // the lectures and their steps are tags of the course repository: a fork does not get them with Sync fork
        git(
            "fetch", "--quiet", "--force", source.get(),
            "refs/tags/lecture-*:refs/tags/lecture-*",
            check = false,
        )
        if (git("tag", "--list", tag).isEmpty()) {
            throw GradleException("There is no $tag yet. Check the internet connection, or the number.")
        }

        // your theme: the files you have and the step has too
        val kept = keep.filter { dir.resolve(it).isFile && git("cat-file", "-e", "$tag:$it", check = false).isEmpty() }
            .associateWith { dir.resolve(it).readBytes() }

        // the file of your own project in Firebase (lecture 13): lecture 12 needs the file of the course, for its push
        // messages, so yours waits in the folder .git, and a jump to lecture 13 puts it back
        val firebase = dir.resolve("week3/app/google-services.json")
        val yourFirebase = dir.resolve(git("rev-parse", "--git-path", "your-google-services.json"))
        if (!firebase.isFile) {
            yourFirebase.delete()
        } else if (git("hash-object", firebase.path) != git("rev-parse", "lecture-12:week3/app/google-services.json")) {
            firebase.copyTo(yourFirebase, overwrite = true)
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
        kept.forEach { (path, bytes) -> dir.resolve(path).writeBytes(bytes) }
        val stays = kept.keys.map { it.substringAfterLast('/') }.toMutableList()
        if (n >= 13 && yourFirebase.isFile) {
            yourFirebase.copyTo(firebase, overwrite = true)
            stays += firebase.name
        }

        // from lecture 7 on, the line for your key of Google Books; a line that is there stays, with your key
        val properties = dir.resolve("local.properties")
        val text = if (properties.isFile) properties.readText() else ""
        if (n >= 7 && !Regex("(?m)^googleBooksKey\\s*=").containsMatchIn(text)) {
            val gap = if (text.isEmpty() || text.endsWith("\n")) "" else "\n"
            properties.appendText("${gap}googleBooksKey=\n")
        }
        // from lecture 11 on, the line for your token of PostHog; a line that is there stays, with your token
        val textNow = if (properties.isFile) properties.readText() else ""
        if (n >= 11 && !Regex("(?m)^posthogKey\\s*=").containsMatchIn(textNow)) {
            val gap = if (textNow.isEmpty() || textNow.endsWith("\n")) "" else "\n"
            properties.appendText("${gap}posthogKey=\n")
        }
        println("Done: the code of $tag is in place.")
        if (stays.isNotEmpty()) {
            println("Your own files stay: ${stays.joinToString()}.")
            println("To take the ones of the course, delete them and jump again.")
        }
        if (saved.isNotEmpty()) println("Your work before the jump is in the branch $saved.")
        println("If Android Studio shows Sync Now, click it.")
    }
}

// "L11: Sample users" and "L12: Experiment users": the events of made-up users for the funnel of lecture 11
// and for the A/B test of lecture 12.
apply(from = "gradle/sample-users.gradle.kts")
apply(from = "gradle/experiment-users.gradle.kts")
