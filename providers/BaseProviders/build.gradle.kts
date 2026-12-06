plugins {
    id("essentials.base-conventions")
}

essentials {
    injectBukkitApi.set(false)
    injectBstats.set(false)
}

dependencies {
    api("io.papermc.paper:paper-api:26.3.build.+")
}
