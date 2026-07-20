plugins {
    java
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

group = "com.cosmos"
version = "1.0.0-ALPHA"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    // PaperMC API
    compileOnly("io.papermc.paper:paper-api:1.21-R0.1-SNAPSHOT")

    // Lombok
    compileOnly("org.projectlombok:lombok:1.18.30")
    annotationProcessor("org.projectlombok:lombok:1.18.30")

    // SLF4J
    implementation("org.slf4j:slf4j-api:2.0.9")
    implementation("org.slf4j:slf4j-simple:2.0.9")

    // YAML parsing
    implementation("org.yaml:snakeyaml:2.2")

    // Database (optional)
    implementation("com.zaxxer:HikariCP:5.1.0")
    
    // JSON
    implementation("com.google.code.gson:gson:2.10.1")

    // Testing
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.mockito:mockito-core:5.5.1")
    testImplementation("org.mockito:mockito-junit-jupiter:5.5.1")
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

tasks {
    compileJava {
        options.encoding = "UTF-8"
        options.release = 21
    }

    shadowJar {
        archiveBaseName.set("CosmosDBD")
        archiveVersion.set("")
    }

    test {
        useJUnitPlatform()
    }
}
