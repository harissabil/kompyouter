package id.harissabil.kompyouter

class Greeting {
    private val platform = getPlatform()

    fun greet(): String = sayHello(platform.name)
}
