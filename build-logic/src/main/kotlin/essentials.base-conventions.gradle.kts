import org.apache.tools.ant.filters.ReplaceTokens

plugins {
    id("java")
    id("net.kyori.indra")
    id("net.kyori.indra.publishing")
}

val baseExtension = extensions.create<EssentialsBaseExtension>("essentials", project)

val paperVersion = "26.3.build.+"
val paperTestVersion = "26.3.build.252-stable"
val junit5Version = "5.12.2"
val junitPlatformVersion = "1.12.2"
val mockitoVersion = "5.18.0"

val mockitoAgent = configurations.create("mockitoAgent")

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:${junit5Version}")
    testImplementation("org.junit.platform:junit-platform-launcher:${junitPlatformVersion}")
    testImplementation("org.mockito:mockito-core:${mockitoVersion}")
    mockitoAgent("org.mockito:mockito-core:${mockitoVersion}") { isTransitive = false }
    testImplementation("org.mockbukkit.mockbukkit:mockbukkit-v26.3:4.130.1") {
        exclude(module = "paper-api")
        exclude(module = "spigot-api")
    }

    constraints {
        implementation("org.yaml:snakeyaml:1.28") {
            because("Bukkit API ships old versions, Configurate requires modern versions")
        }
    }
}


abstract class MockitoAgentProvider : CommandLineArgumentProvider {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val agentJar: ConfigurableFileCollection

    override fun asArguments(): Iterable<String> =
        listOf("-javaagent:${agentJar.asPath}")
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("PASSED", "SKIPPED", "FAILED")
    }

    val testTmp = rootProject.layout.projectDirectory.dir("test-tmp").asFile
    doFirst {
        testTmp.mkdirs()
    }
    systemProperty("java.io.tmpdir", testTmp.absolutePath)

    jvmArgumentProviders.add(objects.newInstance<MockitoAgentProvider>().apply {
        agentJar.from(mockitoAgent)
    })
}

afterEvaluate {
    if (baseExtension.injectBukkitApi.get()) {
        dependencies {
            api("io.papermc.paper:paper-api:${paperVersion}")
            testImplementation("io.papermc.paper:paper-api:${paperTestVersion}")
        }

        configurations {
            testCompileClasspath {
                resolutionStrategy {
                    dependencySubstitution {
                        substitute(module("io.papermc.paper:paper-api"))
                            .using(module("io.papermc.paper:paper-api:$paperTestVersion"))
                    }
                }
            }
            testRuntimeClasspath {
                resolutionStrategy {
                    dependencySubstitution {
                        substitute(module("io.papermc.paper:paper-api"))
                            .using(module("io.papermc.paper:paper-api:$paperTestVersion"))
                    }
                }
            }
        }

        java {
            disableAutoTargetJvm()
        }
    }
    if (baseExtension.injectBstats.get()) {
        dependencies {
            implementation("org.bstats:bstats-bukkit:2.2.1")
        }
    }
}

tasks {
    // Version Injection
    processResources {
        // Always process resources if version string or git branch changes
        val fullVersion = rootProject.ext["FULL_VERSION"] as String
        val gitBranch = rootProject.ext["GIT_BRANCH"] as String
        inputs.property("fullVersion", fullVersion)
        inputs.property("gitBranch", gitBranch)
        filter<ReplaceTokens>(
            "beginToken" to "\${",
            "endToken" to "}",
            "tokens" to mapOf(
                "full.version" to fullVersion,
                "git.branch" to gitBranch
            )
        )
    }
    compileJava {
        options.compilerArgs.add("-Xlint:-deprecation")
    }
    javadoc {
        title = "${project.name} API (v${rootProject.ext["FULL_VERSION"]})"
        val options = options as? StandardJavadocDocletOptions ?: return@javadoc
        options.links(
            "https://hub.spigotmc.org/javadocs/spigot/"
        )
        options.addBooleanOption("Xdoclint:none", true)
    }
    withType<Jar> {
        archiveVersion.set(rootProject.ext["FULL_VERSION"] as String)
        manifest {
            attributes("paperweight-mappings-namespace" to "mojang")
        }
    }
    withType<Sign> {
        onlyIf { project.hasProperty("forceSign") }
    }
}

// Dependency caching
configurations.all {
    resolutionStrategy.cacheChangingModulesFor(5, "minutes")
}

// Select Paper in-dev adventure versions (for snapshot/pre-releases) when available
configurations.configureEach {
    resolutionStrategy.capabilitiesResolution.all {
        if (candidates.size >= 2) {
            val unstable = candidates.find { c -> c.id.displayName.startsWith("io.papermc") }
            val stable = candidates.find { c -> c.id.displayName.startsWith("net.kyori") }
            if (unstable != null && stable != null) {
                select(unstable)
            }
        }
    }
}

indra {
    github("SQD-Studios", "DebloatedEssentialsX")
    gpl3OnlyLicense()

    javaVersions {
        target(25)
        minimumToolchain(25)
        // Don't enforce running tests on Java 8; we only care about the release for compiling, not running tests
        strictVersions(false)
    }
}

// undo https://github.com/KyoriPowered/indra/blob/master/indra-common/src/main/kotlin/net/kyori/indra/IndraPlugin.kt#L57
extensions.getByType<BasePluginExtension>().archivesName.set(project.name)
