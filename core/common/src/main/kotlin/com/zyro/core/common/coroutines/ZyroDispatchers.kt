package com.zyro.core.common.coroutines

import javax.inject.Qualifier

/**
 * Hilt qualifier for injecting named coroutine dispatchers.
 */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class Dispatcher(val dispatcher: ZyroDispatchers)

/**
 * Supported coroutine dispatcher categories for dependency injection.
 */
enum class ZyroDispatchers {
    IO,
    DEFAULT,
    MAIN,
}
