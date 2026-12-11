package com.prernamittal.captiongenerator.ai.nativebridge

/**
 * Abstraction for loading native ONNX Runtime or C++ libraries.
 * Keeps platform JNI loading decoupled, safe, and testable.
 */
interface NativeLibraryLoader {
    fun loadLibrary(name: String): Boolean
    fun isAvailable(): Boolean
}

class DefaultNativeLibraryLoader : NativeLibraryLoader {
    private var isLoaded = false

    override fun loadLibrary(name: String): Boolean {
        return try {
            System.loadLibrary(name)
            isLoaded = true
            true
        } catch (e: UnsatisfiedLinkError) {
            isLoaded = false
            false
        }
    }

    override fun isAvailable(): Boolean = isLoaded
}
