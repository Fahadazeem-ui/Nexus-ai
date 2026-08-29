plugins { java }

repositories { mavenCentral(); maven { url = uri("https://repo.papermc.io/repository/maven-public/") } }

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

java { toolchain { languageVersion.set(JavaLanguageVersion.of(21)) } }
