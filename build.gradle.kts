plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
    kotlin("plugin.compose")
}

val isOrnithe = sc.current.project.endsWith("-ornithe")

fun dep(name: String): String = polyfrost.prop("deps.$name")

val hotwire: Configuration = configurations.create("hotwire") { isTransitive = false }

polyfrost {
    oneconfig()
    modJson {
        property("polycompose_version", dep("polycompose"))
        if (!isOrnithe) {
            onlyOn("fabric") {
                depends("notenoughcrashes", ">=${dep("nec").substringBefore('+')}")
            }
        }
    }
    if (!isOrnithe) {
        publishing {
            modrinth { requires("notenoughcrashes") }
            curseforge { requires("not-enough-crashes") }
        }
    }
}

dependencies {
    // OneConfig brings an older version
    modImplementation("org.polyfrost:polycompose-${sc.current.project}:${dep("polycompose")}")

    val datafixerupper = "com.mojang:datafixerupper:${dep("datafixerupper")}"
    if (isOrnithe) {
        include(implementation(datafixerupper) { isTransitive = false })
    } else {
        modImplementation("maven.modrinth:notenoughcrashes:${dep("nec")}-fabric")
        hotwire("maven.modrinth:irenehotwire:${dep("hotwire")}")
        compileOnly(files(provider {
            zipTree(hotwire.singleFile).matching { include("META-INF/jars/hotwire-core.jar") }.singleFile
        }))
    }

    val mixinsquared = "com.github.bawnorton.mixinsquared:mixinsquared-common:${dep("mixinsquared")}"
    implementation(mixinsquared)
    annotationProcessor(mixinsquared)
    val mclo = "gs.mclo:api:${dep("mclo")}"
    implementation(mclo)
    include(mclo)
}
