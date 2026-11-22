plugins {
    application
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("io.github.jason-lang:jason-interpreter:3.3.0")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

// Tell Gradle where MarsEnv.java lives (change "." to "src/java" if MarsEnv.java is in src/java/)
sourceSets {
    main {
        java { 
            srcDirs(".")
        }
    }
}

application {
    mainClass = "jason.infra.local.RunLocalMAS"
}

tasks.named<JavaExec>("run") { 
    args("BlocksWorld.mas2j")
}
