plugins {
    id("essentials.parent-build-logic")
}

group = "net.essentialsx"
version = "2.22.1-SNAPSHOT"

val gitCommit = GitUtil.shortCommit(project)
val gitDepth = GitUtil.commitsSinceLastTag(project)
val gitBranch = GitUtil.headBranchName(project)

extensions.extraProperties["GIT_COMMIT"] = gitCommit
extensions.extraProperties["GIT_DEPTH"] = gitDepth
extensions.extraProperties["GIT_BRANCH"] = gitBranch
extensions.extraProperties["FULL_VERSION"] = version.toString().replace("-SNAPSHOT", "-dev+$gitDepth-$gitCommit")
