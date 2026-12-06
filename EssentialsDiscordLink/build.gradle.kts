plugins {
    id("essentials.module-conventions")
}

dependencies {
    compileOnly(project(":EssentialsX"))
    compileOnly(project(":EssentialsXDiscord"))
    compileOnly("net.strokkur.commands:annotations-paper:2.3.0")
    annotationProcessor("net.strokkur.commands:processor-paper:2.3.0")
}
