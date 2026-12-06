import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import org.gradle.api.tasks.testing.Test

plugins {
    id("essentials.shadow-module")
}

dependencies {
    compileOnly("net.strokkur.commands:annotations-paper:2.3.0")
    annotationProcessor("net.strokkur.commands:processor-paper:2.3.0")

    compileOnly("net.essentialsx.deps:VaultAPI:1.7") {
        exclude(group = "org.bukkit", module = "bukkit")
    }
    compileOnly("net.luckperms:api:5.3")

    implementation("org.spongepowered:configurate-yaml:4.2.0")
    implementation("org.checkerframework:checker-qual:3.49.0")
    implementation("nu.studer:java-ordered-properties:1.0.4")

    // Providers
    api(project(":providers:BaseProviders")) {
        exclude(module = "paper-api")
    }
    api(project(":providers:PaperProvider")) {
        targetConfiguration = "shadow"
        exclude(module = "paper-api")
    }
    api(project(":providers:NMSReflectionProvider")) {
        exclude(module = "paper-api")
    }
}

tasks.named<Test>("test") {
    testLogging.showStandardStreams = true
}

tasks.register<VersionDataTask>("versionData") {
    destination.set(rootProject.layout.projectDirectory.dir("generated").file("version-data.json"))
}

tasks.named<ShadowJar>("shadowJar") {
    dependencies {
        include(dependency("org.bstats:bstats-bukkit"))
        include(dependency("org.bstats:bstats-base"))
        include(dependency("org.spongepowered:configurate-yaml"))
        include(dependency("org.spongepowered:configurate-core"))
        include(dependency("org.yaml:snakeyaml"))
        include(dependency("io.leangen.geantyref:geantyref"))
        include(dependency("org.checkerframework:checker-qual"))
        include(dependency("nu.studer:java-ordered-properties"))
        include(dependency("net.kyori:examination-api"))
        include(dependency("net.kyori:examination-string"))
        include(dependency("net.kyori:option"))
        include(project(":providers:BaseProviders"))
        include(project(mapOf("path" to ":providers:PaperProvider", "configuration" to "shadow")))
        include(project(":providers:NMSReflectionProvider"))
    }
    relocate("org.bstats", "com.earth2me.essentials.libs.bstats")
    relocate("org.spongepowered.configurate", "com.earth2me.essentials.libs.configurate")
    relocate("org.yaml.snakeyaml", "com.earth2me.essentials.libs.snakeyaml")
    relocate("io.leangen.geantyref", "com.earth2me.essentials.libs.geantyref")
    relocate("org.checkerframework", "com.earth2me.essentials.libs.checkerframework")

    minimize {
        include(dependency("org.checkerframework:checker-qual"))
    }
}
