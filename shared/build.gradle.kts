
plugins {
    id("com.livefast.eattrash.kotlinMultiplatform")
    id("com.livefast.eattrash.composeMultiplatform")
    id("com.livefast.eattrash.di")
    id("com.livefast.eattrash.androidTest")
    id("com.livefast.eattrash.spotless")
    alias(libs.plugins.kotlinx.kover)
}

kotlin {
    sourceSets {
        commonMain {
            dependencies {
                implementation(libs.compose.material)
                implementation(libs.compose.ui)
                implementation(libs.androidx.navigation.compose)

                api(projects.core.api)
                api(projects.core.appearance)
                api(projects.core.architecture)
                api(projects.core.di.utils)
                api(projects.core.commonui.components)
                api(projects.core.commonui.lemmyui)
                api(projects.core.navigation)
                api(projects.core.notifications)
                api(projects.core.persistence)
                api(projects.core.preferences)
                api(projects.core.resources)
                api(projects.core.utils)

                api(projects.domain.identity)
                api(projects.domain.inbox)
                api(projects.domain.lemmy.data)
                api(projects.domain.lemmy.pagination)
                api(projects.domain.lemmy.repository)
                api(projects.domain.lemmy.usecase)

                api(projects.unit.about)
                api(projects.unit.accountsettings)
                api(projects.unit.acknowledgements)
                api(projects.unit.ban)
                api(projects.unit.chat)
                api(projects.unit.communitydetail)
                api(projects.unit.communityinfo)
                api(projects.unit.configurecontentview)
                api(projects.unit.configurenavbar)
                api(projects.unit.configureswipeactions)
                api(projects.unit.createcomment)
                api(projects.unit.createpost)
                api(projects.unit.drafts)
                api(projects.unit.drawer)
                api(projects.unit.editcommunity)
                api(projects.unit.explore)
                api(projects.unit.filteredcontents)
                api(projects.unit.instanceinfo)
                api(projects.unit.licences)
                api(projects.unit.login)
                api(projects.unit.manageaccounts)
                api(projects.unit.manageban)
                api(projects.unit.managesubscriptions)
                api(projects.unit.medialist)
                api(projects.unit.mentions)
                api(projects.unit.messages)
                api(projects.unit.moderatewithreason)
                api(projects.unit.modlog)
                api(projects.unit.multicommunity)
                api(projects.unit.myaccount)
                api(projects.unit.postdetail)
                api(projects.unit.postlist)
                api(projects.unit.rawcontent)
                api(projects.unit.replies)
                api(projects.unit.reportlist)
                api(projects.unit.selectcommunity)
                api(projects.unit.selectinstance)
                api(projects.unit.userdetail)
                api(projects.unit.userinfo)
                api(projects.unit.usertags)
                api(projects.unit.web)
                api(projects.unit.zoomableimage)

                api(projects.feature.home)
                api(projects.feature.inbox)
                api(projects.feature.search)
                api(projects.feature.profile)
                api(projects.feature.settings)
            }
        }
        commonTest {
            dependencies {
                implementation(kotlin("test"))
            }
        }
    }
}

customKotlinMultiplatformExtension {
    iosFramework(
        baseName = "shared",
    )
}

customDiExtension {
    useCompose(withViewModels = true)
}

dependencies {
    kover(projects.shared)
    kover(projects.core.appearance)
    kover(projects.core.navigation)
    kover(projects.core.notifications)
    kover(projects.core.persistence)
    kover(projects.core.preferences)
    kover(projects.core.utils)
    kover(projects.domain.identity)
    kover(projects.domain.inbox)
    kover(projects.domain.lemmy.repository)
    kover(projects.domain.lemmy.pagination)
    kover(projects.domain.lemmy.usecase)
    kover(projects.feature.inbox)
    kover(projects.feature.profile)
}

kover {
    reports {
        filters {
            excludes {
                androidGeneratedClasses()
                classes(
                    "*Entity",
                    "*Queries",
                )
                packages(
                    "*.resources",
                    "*.di",
                    "*.entities.*",
                    "*.core.persistence.entities",
                    "*.core.persistence.provider",
                    "*.core.utils.appicon",
                    "*.core.utils.compose",
                    "*.core.utils.datetime",
                    "*.core.utils.debug",
                    "*.core.utils.fs",
                    "*.core.utils.gallery",
                    "*.core.utils.imageload",
                    "*.core.utils.keepscreenon",
                    "*.core.utils.network",
                    "*.core.utils.share",
                    "*.core.utils.texttoolbar",
                    "*.core.utils.url",
                    "*.core.utils.vibrate",
                    "*.domain.inbox.notification",
                )
            }
        }
    }
}

spotless {
    kotlin {
        target("**/App.kt")
        suppressLintsFor {
            step = "ktlint"
            shortCode = "compose:modifier-missing-check"
        }
        target("**/main.kt", "**/main.ios.kt")
        suppressLintsFor {
            step = "ktlint"
            shortCode = "standard:filename"
        }
    }
}
