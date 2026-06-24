plugins {
    java
    id("org.springframework.boot") version "4.0.6"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.example"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    // Spring MVC (DispatcherServlet)。RestController と、HTTP クライアントの RestClient を含む。
    // RestClient は spring-web (starter-web の推移的依存) に同梱されているため追加依存は不要。
    implementation("org.springframework.boot:spring-boot-starter-web")
    // WebClient は spring-webflux (リアクティブスタック) に含まれる。
    // 本アプリは MVC アプリ (Tomcat) のままで、WebClient は「HTTP クライアントとしてのみ」利用する。
    // spring-web と spring-webflux が両方クラスパスにある場合、Spring Boot は SERVLET アプリとして起動する。
    implementation("org.springframework.boot:spring-boot-starter-webflux")
    implementation("org.springframework.boot:spring-boot-starter-validation")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    // Spring Boot 4 ではテストスライスが機能別モジュールに分離された。
    // @WebMvcTest / @AutoConfigureMockMvc は spring-boot-webmvc-test が提供する。
    testImplementation("org.springframework.boot:spring-boot-webmvc-test")
}

tasks.withType<Test> {
    useJUnitPlatform()
    if (project.hasProperty("verboseTest")) {
        testLogging {
            events("passed", "skipped", "failed")
        }
    }
}

tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
    archiveFileName = "${rootProject.name}-${version}.jar"
}
