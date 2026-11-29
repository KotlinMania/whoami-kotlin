#ifndef _GNU_SOURCE
#define _GNU_SOURCE
#endif
#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>
#include <stdlib.h>
#include <errno.h>

#if defined(__has_include)
#  if __has_include(<jni.h>)
#    include <jni.h>
#    define KM_HAS_JNI_H 1
#  endif
#endif
#ifndef KM_HAS_JNI_H
typedef uint8_t jboolean;
typedef int8_t jbyte;
typedef uint16_t jchar;
typedef int16_t jshort;
typedef int32_t jint;
typedef int64_t jlong;
typedef float jfloat;
typedef double jdouble;
typedef jint jsize;
typedef void* jobject;
typedef jobject jclass;
typedef jobject jstring;
typedef jobject jthrowable;
typedef jobject jarray;
typedef jarray jbyteArray;
struct JNINativeInterface_;
typedef const struct JNINativeInterface_* JNIEnv;
struct JNINativeInterface_ {
    const char* (*GetStringUTFChars)(JNIEnv*, jstring, jboolean*);
    void (*ReleaseStringUTFChars)(JNIEnv*, jstring, const char*);
};
#ifdef _WIN32
#  define JNIEXPORT __declspec(dllexport)
#  define JNICALL __stdcall
#else
#  define JNIEXPORT __attribute__((visibility("default")))
#  define JNICALL
#endif
#endif

#ifdef _WIN32
#ifndef WIN32_LEAN_AND_MEAN
#define WIN32_LEAN_AND_MEAN
#endif
#include <windows.h>
#endif

#define KM_WIN_JNI(Name) Java_io_github_kotlinmania_whoami_os_windows_OsWindowsJniBridge_##Name

JNIEXPORT jbyte JNICALL KM_WIN_JNI(whoamiOsWindowsGetUserNameExW)(
    JNIEnv* km_env,
    jclass km_clazz,
    jint nameFormat,
    jlong lpNameBuffer,
    jlong nSize
) {
    (void)km_env;
    (void)km_clazz;
    (void)nameFormat;
    (void)lpNameBuffer;
    (void)nSize;
#ifdef _WIN32
    typedef uint8_t (__stdcall *km_fn_t)(int32_t, void*, void*);
    static km_fn_t km_fn_ptr = NULL;
    if (km_fn_ptr == NULL) {
        HMODULE mod = GetModuleHandleA("secur32.dll");
        if (mod == NULL) {
            mod = LoadLibraryA("secur32.dll");
        }
        if (mod != NULL) {
            km_fn_ptr = (km_fn_t)(void*)GetProcAddress(mod, "GetUserNameExW");
        }
    }
    if (km_fn_ptr != NULL) {
        return (jbyte)km_fn_ptr(
            (int32_t)nameFormat,
            (void*)(uintptr_t)lpNameBuffer,
            (void*)(uintptr_t)nSize
        );
    }
    SetLastError(ERROR_PROC_NOT_FOUND);
    return 0;
#else
    errno = ENOSYS;
    return 0;
#endif
}

JNIEXPORT jint JNICALL KM_WIN_JNI(whoamiOsWindowsGetUserNameW)(
    JNIEnv* km_env,
    jclass km_clazz,
    jlong a,
    jlong b
) {
    (void)km_env;
    (void)km_clazz;
    (void)a;
    (void)b;
#ifdef _WIN32
    typedef int32_t (__stdcall *km_fn_t)(void*, void*);
    static km_fn_t km_fn_ptr = NULL;
    if (km_fn_ptr == NULL) {
        HMODULE mod = GetModuleHandleA("advapi32.dll");
        if (mod == NULL) {
            mod = LoadLibraryA("advapi32.dll");
        }
        if (mod != NULL) {
            km_fn_ptr = (km_fn_t)(void*)GetProcAddress(mod, "GetUserNameW");
        }
    }
    if (km_fn_ptr != NULL) {
        return (jint)km_fn_ptr((void*)(uintptr_t)a, (void*)(uintptr_t)b);
    }
    SetLastError(ERROR_PROC_NOT_FOUND);
    return 0;
#else
    errno = ENOSYS;
    return 0;
#endif
}

JNIEXPORT jint JNICALL KM_WIN_JNI(whoamiOsWindowsGetUserPreferredUILanguages)(
    JNIEnv* km_env,
    jclass km_clazz,
    jlong dwFlags,
    jlong pulNumLanguages,
    jlong pwszLanguagesBuffer,
    jlong pcchLanguagesBuffer
) {
    (void)km_env;
    (void)km_clazz;
    (void)dwFlags;
    (void)pulNumLanguages;
    (void)pwszLanguagesBuffer;
    (void)pcchLanguagesBuffer;
#ifdef _WIN32
    typedef int32_t (__stdcall *km_fn_t)(uint32_t, void*, void*, void*);
    static km_fn_t km_fn_ptr = NULL;
    if (km_fn_ptr == NULL) {
        HMODULE mod = GetModuleHandleA("kernel32.dll");
        if (mod == NULL) {
            mod = LoadLibraryA("kernel32.dll");
        }
        if (mod != NULL) {
            km_fn_ptr = (km_fn_t)(void*)GetProcAddress(mod, "GetUserPreferredUILanguages");
        }
    }
    if (km_fn_ptr != NULL) {
        return (jint)km_fn_ptr(
            (uint32_t)dwFlags,
            (void*)(uintptr_t)pulNumLanguages,
            (void*)(uintptr_t)pwszLanguagesBuffer,
            (void*)(uintptr_t)pcchLanguagesBuffer
        );
    }
    SetLastError(ERROR_PROC_NOT_FOUND);
    return 0;
#else
    errno = ENOSYS;
    return 0;
#endif
}

JNIEXPORT void JNICALL KM_WIN_JNI(whoamiOsWindowsGetNativeSystemInfo)(
    JNIEnv* km_env,
    jclass km_clazz,
    jlong systemInfo
) {
    (void)km_env;
    (void)km_clazz;
    (void)systemInfo;
#ifdef _WIN32
    GetNativeSystemInfo((LPSYSTEM_INFO)(uintptr_t)systemInfo);
#else
    errno = ENOSYS;
#endif
}

JNIEXPORT jint JNICALL KM_WIN_JNI(whoamiOsWindowsGetComputerNameExW)(
    JNIEnv* km_env,
    jclass km_clazz,
    jint nameType,
    jlong lpBuffer,
    jlong nSize
) {
    (void)km_env;
    (void)km_clazz;
    (void)nameType;
    (void)lpBuffer;
    (void)nSize;
#ifdef _WIN32
    typedef int32_t (__stdcall *km_fn_t)(int32_t, void*, void*);
    static km_fn_t km_fn_ptr = NULL;
    if (km_fn_ptr == NULL) {
        HMODULE mod = GetModuleHandleA("kernel32.dll");
        if (mod == NULL) {
            mod = LoadLibraryA("kernel32.dll");
        }
        if (mod != NULL) {
            km_fn_ptr = (km_fn_t)(void*)GetProcAddress(mod, "GetComputerNameExW");
        }
    }
    if (km_fn_ptr != NULL) {
        return (jint)km_fn_ptr(
            (int32_t)nameType,
            (void*)(uintptr_t)lpBuffer,
            (void*)(uintptr_t)nSize
        );
    }
    SetLastError(ERROR_PROC_NOT_FOUND);
    return 0;
#else
    errno = ENOSYS;
    return 0;
#endif
}

JNIEXPORT jlong JNICALL KM_WIN_JNI(whoamiOsWindowsDistroExternLoadLibraryExW)(
    JNIEnv* km_env,
    jclass km_clazz,
    jlong filename,
    jlong hfile,
    jlong dwflags
) {
    (void)km_env;
    (void)km_clazz;
    (void)filename;
    (void)hfile;
    (void)dwflags;
#ifdef _WIN32
    return (jlong)(uintptr_t)LoadLibraryExW(
        (LPCWSTR)(uintptr_t)filename,
        (HANDLE)(uintptr_t)hfile,
        (DWORD)dwflags
    );
#else
    errno = ENOSYS;
    return 0;
#endif
}

JNIEXPORT jint JNICALL KM_WIN_JNI(whoamiOsWindowsDistroExternFreeLibrary)(
    JNIEnv* km_env,
    jclass km_clazz,
    jlong hmodule
) {
    (void)km_env;
    (void)km_clazz;
    (void)hmodule;
#ifdef _WIN32
    return (jint)FreeLibrary((HMODULE)(uintptr_t)hmodule);
#else
    errno = ENOSYS;
    return 0;
#endif
}

JNIEXPORT jlong JNICALL KM_WIN_JNI(whoamiOsWindowsDistroExternGetProcAddress)(
    JNIEnv* km_env,
    jclass km_clazz,
    jlong hmodule,
    jlong procname
) {
    (void)km_env;
    (void)km_clazz;
    (void)hmodule;
    (void)procname;
#ifdef _WIN32
    return (jlong)(uintptr_t)(void*)GetProcAddress(
        (HMODULE)(uintptr_t)hmodule,
        (const char*)(uintptr_t)procname
    );
#else
    errno = ENOSYS;
    return 0;
#endif
}

JNIEXPORT jint JNICALL KM_WIN_JNI(whoamiOsWindowsCallRtlGetVersion)(
    JNIEnv* km_env,
    jclass km_clazz,
    jlong fnPtr,
    jlong versionPtr
) {
    (void)km_env;
    (void)km_clazz;
    (void)fnPtr;
    (void)versionPtr;
#ifdef _WIN32
    void* fn_raw = (void*)(uintptr_t)fnPtr;
    void* ver_raw = (void*)(uintptr_t)versionPtr;
    if (fn_raw == NULL || ver_raw == NULL) {
        return (jint)(uint32_t)0xC000000Du;
    }
    typedef uint32_t (__stdcall *km_rtl_fn_t)(void*);
    km_rtl_fn_t fn = (km_rtl_fn_t)fn_raw;
    return (jint)fn(ver_raw);
#else
    errno = ENOSYS;
    return (jint)(uint32_t)0xC0000001u;
#endif
}

JNIEXPORT jint JNICALL KM_WIN_JNI(whoamiOsWindowsLastError)(JNIEnv* km_env, jclass km_clazz) {
    (void)km_env;
    (void)km_clazz;
#ifdef _WIN32
    return (jint)GetLastError();
#else
    return (jint)errno;
#endif
}
