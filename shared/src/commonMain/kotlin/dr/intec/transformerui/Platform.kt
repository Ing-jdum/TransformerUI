package dr.intec.transformerui

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform