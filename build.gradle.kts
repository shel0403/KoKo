plugins {
    kotlin("jvm") version "2.4.0"
    id("com.vanniktech.maven.publish") version "0.36.0"
    `maven-publish`
    signing
}

group = "org.shelest"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}

kotlin {
    jvmToolchain(21)
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            pom {
                name.set("immutable-collections")
                description.set("Persistant immutable list, map, set, stack, queue for Kotlin")
                url.set("https://github.com/shel0403/KoKo")
                licenses {
                    license {
                        name.set("MIT")
                        url.set("https://opensource.org/license/mit")
                    }
                }

                developers {
                    developer {
                        id.set("Denis Shelest")
                        name.set("Denis Shelest")
                    }
                }

                scm {
                    url.set("https://github.com/shel0403/KoKo")
                    connection.set("scm:git:https://github.com/shel0403/KoKo.git")
                    developerConnection.set("scm:git:ssh://git@github.com:shel0403/KoKo.git")
                }
            }
        }
    }
}

mavenPublishing {
    publishToMavenCentral()
    signAllPublications()

    pom {
        name.set("functional-collections")
        description.set("Persistent functional List, Map, Set, Stack, Queue for Kotlin")
        url.set("https://github.com/shel0403/KoKo")
        licenses {
            license {
                name.set("MIT")
                url.set("https://opensource.org/license/mit")
            }
        }
        developers {
            developer {
                id.set("shel0403")
                name.set("shel0403")
            }
        }
        scm {
            url.set("https://github.com/shel0403/KoKo")
            connection.set("scm:git:git://github.com/shel0403/KoKo.git")
        }
    }
}
