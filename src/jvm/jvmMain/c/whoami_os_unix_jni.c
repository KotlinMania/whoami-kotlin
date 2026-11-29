#ifndef _GNU_SOURCE
#define _GNU_SOURCE
#endif
#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>
#include <stdio.h>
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

#ifdef __APPLE__
#include <TargetConditionals.h>
#endif

#ifdef _WIN32
#ifndef WIN32_LEAN_AND_MEAN
#define WIN32_LEAN_AND_MEAN
#endif
#include <windows.h>
#else
#include <dlfcn.h>
#include <unistd.h>
#ifndef RTLD_DEFAULT
#define RTLD_DEFAULT ((void*)0)
#endif
#endif

#if !defined(_WIN32) && defined(__APPLE__)
static void* km_jni_open_core_foundation(void) {
    static void* handle = NULL;
    static bool initialized = false;
    if (!initialized) {
        initialized = true;
        handle = dlopen(
            "/System/Library/Frameworks/CoreFoundation.framework/CoreFoundation",
            RTLD_LAZY | RTLD_LOCAL
        );
    }
    return handle;
}

#if defined(TARGET_OS_OSX) && TARGET_OS_OSX
static void* km_jni_open_system_configuration(void) {
    static void* handle = NULL;
    static bool initialized = false;
    if (!initialized) {
        initialized = true;
        handle = dlopen(
            "/System/Library/Frameworks/SystemConfiguration.framework/SystemConfiguration",
            RTLD_LAZY | RTLD_LOCAL
        );
    }
    return handle;
}
#endif
#endif

#define KM_UNIX_JNI(Name) Java_io_github_kotlinmania_whoami_os_unix_OsUnixJniBridge_##Name

JNIEXPORT jint JNICALL KM_UNIX_JNI(whoamiOsUnixGetpwuidR)(
    JNIEnv* km_env,
    jclass km_clazz,
    jint uid,
    jlong pwd,
    jlong buf,
    jlong buflen,
    jlong result
) {
    (void)km_env;
    (void)km_clazz;
    (void)uid;
    (void)pwd;
    (void)buf;
    (void)buflen;
    (void)result;
#if defined(_WIN32)
    errno = ENOSYS;
    return (jint)ENOSYS;
#else
    typedef int32_t (*km_fn_t)(uint32_t, void*, void*, size_t, void*);
    static km_fn_t km_fn_ptr = NULL;
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "getpwuid_r");
    }
    if (km_fn_ptr != NULL) {
        return (jint)km_fn_ptr(
            (uint32_t)uid,
            (void*)(uintptr_t)pwd,
            (void*)(uintptr_t)buf,
            (size_t)buflen,
            (void*)(uintptr_t)result
        );
    }
    errno = ENOSYS;
    return (jint)ENOSYS;
#endif
}

JNIEXPORT jint JNICALL KM_UNIX_JNI(whoamiOsUnixGeteuid)(JNIEnv* km_env, jclass km_clazz) {
    (void)km_env;
    (void)km_clazz;
#if !defined(_WIN32)
    return (jint)(uint32_t)geteuid();
#else
    errno = ENOSYS;
    return 0;
#endif
}

JNIEXPORT jint JNICALL KM_UNIX_JNI(whoamiOsUnixGethostname)(
    JNIEnv* km_env,
    jclass km_clazz,
    jlong name,
    jlong len
) {
    (void)km_env;
    (void)km_clazz;
    (void)name;
    (void)len;
#if defined(_WIN32)
    errno = ENOSYS;
    return -1;
#else
    typedef int32_t (*km_fn_t)(char*, size_t);
    static km_fn_t km_fn_ptr = NULL;
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "gethostname");
    }
    if (km_fn_ptr != NULL) {
        return (jint)km_fn_ptr((char*)(uintptr_t)name, (size_t)len);
    }
    errno = ENOSYS;
    return -1;
#endif
}

JNIEXPORT jbyte JNICALL KM_UNIX_JNI(whoamiOsUnixCFStringGetCString)(
    JNIEnv* km_env,
    jclass km_clazz,
    jlong theString,
    jlong buffer,
    jlong bufferSize,
    jint encoding
) {
    (void)km_env;
    (void)km_clazz;
    (void)theString;
    (void)buffer;
    (void)bufferSize;
    (void)encoding;
#if !defined(_WIN32) && defined(__APPLE__)
    typedef uint8_t (*km_fn_t)(void*, void*, int64_t, uint32_t);
    static km_fn_t km_fn_ptr = NULL;
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "CFStringGetCString");
        if (km_fn_ptr == NULL) {
            void* cf = km_jni_open_core_foundation();
            if (cf != NULL) {
                km_fn_ptr = (km_fn_t)dlsym(cf, "CFStringGetCString");
            }
        }
    }
    if (km_fn_ptr != NULL) {
        return (jbyte)km_fn_ptr(
            (void*)(uintptr_t)theString,
            (void*)(uintptr_t)buffer,
            (int64_t)bufferSize,
            (uint32_t)encoding
        );
    }
#endif
    errno = ENOSYS;
    return 0;
}

JNIEXPORT jlong JNICALL KM_UNIX_JNI(whoamiOsUnixCFStringGetLength)(
    JNIEnv* km_env,
    jclass km_clazz,
    jlong theString
) {
    (void)km_env;
    (void)km_clazz;
    (void)theString;
#if !defined(_WIN32) && defined(__APPLE__)
    typedef int64_t (*km_fn_t)(void*);
    static km_fn_t km_fn_ptr = NULL;
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "CFStringGetLength");
        if (km_fn_ptr == NULL) {
            void* cf = km_jni_open_core_foundation();
            if (cf != NULL) {
                km_fn_ptr = (km_fn_t)dlsym(cf, "CFStringGetLength");
            }
        }
    }
    if (km_fn_ptr != NULL) {
        return (jlong)km_fn_ptr((void*)(uintptr_t)theString);
    }
#endif
    errno = ENOSYS;
    return -1;
}

JNIEXPORT jlong JNICALL KM_UNIX_JNI(whoamiOsUnixCFStringGetMaximumSizeForEncoding)(
    JNIEnv* km_env,
    jclass km_clazz,
    jlong length,
    jint encoding
) {
    (void)km_env;
    (void)km_clazz;
    (void)length;
    (void)encoding;
#if !defined(_WIN32) && defined(__APPLE__)
    typedef int64_t (*km_fn_t)(int64_t, uint32_t);
    static km_fn_t km_fn_ptr = NULL;
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "CFStringGetMaximumSizeForEncoding");
        if (km_fn_ptr == NULL) {
            void* cf = km_jni_open_core_foundation();
            if (cf != NULL) {
                km_fn_ptr = (km_fn_t)dlsym(cf, "CFStringGetMaximumSizeForEncoding");
            }
        }
    }
    if (km_fn_ptr != NULL) {
        return (jlong)km_fn_ptr((int64_t)length, (uint32_t)encoding);
    }
#endif
    errno = ENOSYS;
    return -1;
}

JNIEXPORT void JNICALL KM_UNIX_JNI(whoamiOsUnixCFRelease)(
    JNIEnv* km_env,
    jclass km_clazz,
    jlong cf
) {
    (void)km_env;
    (void)km_clazz;
    (void)cf;
#if !defined(_WIN32) && defined(__APPLE__)
    typedef void (*km_fn_t)(void*);
    static km_fn_t km_fn_ptr = NULL;
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "CFRelease");
        if (km_fn_ptr == NULL) {
            void* cfLib = km_jni_open_core_foundation();
            if (cfLib != NULL) {
                km_fn_ptr = (km_fn_t)dlsym(cfLib, "CFRelease");
            }
        }
    }
    if (km_fn_ptr != NULL) {
        km_fn_ptr((void*)(uintptr_t)cf);
        return;
    }
#endif
    errno = ENOSYS;
}

JNIEXPORT jlong JNICALL KM_UNIX_JNI(whoamiOsUnixSCDynamicStoreCopyComputerName)(
    JNIEnv* km_env,
    jclass km_clazz,
    jlong store,
    jlong encoding
) {
    (void)km_env;
    (void)km_clazz;
    (void)store;
    (void)encoding;
#if !defined(_WIN32) && defined(__APPLE__) && defined(TARGET_OS_OSX) && TARGET_OS_OSX
    typedef void* (*km_fn_t)(void*, void*);
    static km_fn_t km_fn_ptr = NULL;
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "SCDynamicStoreCopyComputerName");
        if (km_fn_ptr == NULL) {
            void* scLib = km_jni_open_system_configuration();
            if (scLib != NULL) {
                km_fn_ptr = (km_fn_t)dlsym(scLib, "SCDynamicStoreCopyComputerName");
            }
        }
    }
    if (km_fn_ptr != NULL) {
        return (jlong)(uintptr_t)km_fn_ptr((void*)(uintptr_t)store, (void*)(uintptr_t)encoding);
    }
#endif
    errno = ENOSYS;
    return 0;
}

JNIEXPORT jint JNICALL KM_UNIX_JNI(whoamiOsUnixUnameExternUname)(
    JNIEnv* km_env,
    jclass km_clazz,
    jlong buf
) {
    (void)km_env;
    (void)km_clazz;
    (void)buf;
#if defined(_WIN32)
    errno = ENOSYS;
    return -1;
#else
    typedef int32_t (*km_fn_t)(void*);
    static km_fn_t km_fn_ptr = NULL;
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "uname");
    }
    if (km_fn_ptr != NULL) {
        return (jint)km_fn_ptr((void*)(uintptr_t)buf);
    }
    errno = ENOSYS;
    return -1;
#endif
}

JNIEXPORT jint JNICALL KM_UNIX_JNI(whoamiOsUnixLastErrno)(JNIEnv* km_env, jclass km_clazz) {
    (void)km_env;
    (void)km_clazz;
    return (jint)errno;
}

JNIEXPORT jlong JNICALL KM_UNIX_JNI(whoamiOsUnixGetenv)(
    JNIEnv* km_env,
    jclass km_clazz,
    jlong name
) {
    (void)km_env;
    (void)km_clazz;
    const char* c_name = (const char*)(uintptr_t)name;
    if (c_name == NULL) {
        return 0;
    }
    return (jlong)(uintptr_t)getenv(c_name);
}

JNIEXPORT jlong JNICALL KM_UNIX_JNI(whoamiOsUnixReadFile)(
    JNIEnv* km_env,
    jclass km_clazz,
    jlong path,
    jlong buf,
    jlong cap
) {
    (void)km_env;
    (void)km_clazz;
    const char* c_path = (const char*)(uintptr_t)path;
    uint8_t* dst = (uint8_t*)(uintptr_t)buf;
    size_t max_cap = (size_t)cap;
    if (c_path == NULL || (dst == NULL && max_cap > 0)) {
        errno = EINVAL;
        return -1;
    }
    FILE* fp = fopen(c_path, "rb");
    if (fp == NULL) {
        return -1;
    }
    size_t total = 0;
    while (total < max_cap) {
        size_t n = fread(dst + total, 1, max_cap - total, fp);
        if (n == 0) {
            if (ferror(fp)) {
                int saved = errno;
                fclose(fp);
                errno = saved != 0 ? saved : EIO;
                return -1;
            }
            break;
        }
        total += n;
    }
    fclose(fp);
    return (jlong)total;
}

JNIEXPORT jint JNICALL KM_UNIX_JNI(whoamiOsUnixHostKind)(JNIEnv* km_env, jclass km_clazz) {
    (void)km_env;
    (void)km_clazz;
#if defined(_WIN32)
    return 1;
#elif defined(__APPLE__)
#if defined(TARGET_OS_WATCH) && TARGET_OS_WATCH
    return 5;
#elif defined(TARGET_OS_TV) && TARGET_OS_TV
    return 4;
#elif defined(TARGET_OS_IOS) && TARGET_OS_IOS
    return 3;
#else
    return 2;
#endif
#elif defined(__ANDROID__)
    return 6;
#elif defined(__linux__)
    return 7;
#elif defined(__FreeBSD__) || defined(__OpenBSD__) || defined(__NetBSD__) || defined(__DragonFly__)
    return 8;
#elif defined(__illumos__) || defined(__sun)
    return 9;
#else
    return 0;
#endif
}
