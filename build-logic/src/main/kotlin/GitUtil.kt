import org.gradle.api.Project

object GitUtil {
    @JvmStatic
    fun shortCommit(project: Project): String {
        return gitOutput(project, "rev-parse", "--short=7", "HEAD") ?: "unknown"
    }

    @JvmStatic
    fun commitsSinceLastTag(project: Project): Int? {
        val description = gitOutput(project, "describe", "--tags", "--long", "--first-parent", "--always", "HEAD")
                ?: return null
        val distance = Regex("-(\\d+)-g[0-9a-f]+$", RegexOption.IGNORE_CASE)
                .find(description)?.groupValues?.get(1) ?: return null
        return distance.toIntOrNull()
    }

    @JvmStatic
    fun headBranchName(project: Project): String {
        System.getenv("GITHUB_HEAD_REF")?.takeIf { it.isNotEmpty() }
                ?.let { return it }
        System.getenv("GITHUB_REF")?.takeIf { it.isNotEmpty() }
                ?.let { return it.replaceFirst("refs/heads/", "") }

        return gitOutput(project, "symbolic-ref", "--short", "HEAD") ?: "detached-head"
    }

    private fun gitOutput(project: Project, vararg arguments: String): String? {
        val output = project.providers.exec {
            workingDir(project.rootDir)
            commandLine("git", *arguments)
            isIgnoreExitValue = true
        }.standardOutput.asText.get().trim()
        return output.takeIf { it.isNotEmpty() }
    }
}