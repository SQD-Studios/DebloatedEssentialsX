plugins {
    id("essentials.base-conventions")
}

dependencies {
    implementation(project(":providers:BaseProviders"))
}

essentials {
    injectBukkitApi.set(false)
    injectBstats.set(false)
}
