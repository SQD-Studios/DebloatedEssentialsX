plugins {
    id("essentials.base-conventions")
    id("com.gradleup.shadow")
}

java {
    disableAutoTargetJvm()
}

dependencies {
    implementation(project(":providers:BaseProviders"))
}

essentials {
    injectBukkitApi.set(false)
    injectBstats.set(false)
}

tasks.shadowJar {
    dependencies {
        exclude(dependency("io.papermc.paper:paper-api:.*"))
    }
}