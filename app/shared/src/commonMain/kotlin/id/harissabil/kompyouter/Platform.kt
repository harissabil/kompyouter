package id.harissabil.kompyouter

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
