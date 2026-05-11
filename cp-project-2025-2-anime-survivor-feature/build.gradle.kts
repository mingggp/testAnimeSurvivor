plugins {
    java
    application
    id("org.javamodularity.moduleplugin") version "1.8.15"
    id("org.openjfx.javafxplugin") version "0.0.13"
    id("org.beryx.jlink") version "2.25.0"
}

group = "progmeth_2025_1"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

val junitVersion = "5.10.0"

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

application {
    mainModule.set("application")
    mainClass.set("application.Main")
}

javafx {
    version = "24.0.2"
    modules = listOf("javafx.controls", "javafx.fxml", "javafx.media")
}

dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter-api:${junitVersion}")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:${junitVersion}")

    // JavaFX Windows natives bundled for fat JAR
    implementation("org.openjfx:javafx-base:24.0.2:win")
    implementation("org.openjfx:javafx-graphics:24.0.2:win")
    implementation("org.openjfx:javafx-controls:24.0.2:win")
    implementation("org.openjfx:javafx-fxml:24.0.2:win")
    implementation("org.openjfx:javafx-media:24.0.2:win")
}

tasks.withType<Test> {
    useJUnitPlatform()
}

// Fat JAR: bundles all dependencies including JavaFX into one jar
tasks.jar {
    archiveBaseName.set("AnimeSurvivor")
    archiveVersion.set("")
    manifest {
        attributes["Main-Class"] = "application.Launcher"
    }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(configurations.runtimeClasspath.get().map {
        if (it.isDirectory) it else zipTree(it)
    })
    exclude("**/module-info.class")
}

jlink {
    imageZip.set(layout.buildDirectory.file("/distributions/app-${javafx.platform.classifier}.zip"))
    options.set(listOf("--strip-debug", "--compress", "2", "--no-header-files", "--no-man-pages"))
    launcher {
        name = "app"
    }
}
