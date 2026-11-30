project.description =  "Spring Boot starter for spring-modulith-module-archunit library."

plugins {
    id("java-library")
}

dependencies {
    api(project(":spring-modulith-module-archunit"))

    implementation("org.springframework.boot:spring-boot-autoconfigure")

    testImplementation("org.springframework.modulith:spring-modulith-core")
    testImplementation("org.springframework.boot:spring-boot-test")
    testImplementation("org.assertj:assertj-core")
}