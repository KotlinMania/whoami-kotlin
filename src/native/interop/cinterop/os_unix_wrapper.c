#ifndef _GNU_SOURCE
#define _GNU_SOURCE
#endif
#include "os_unix_wrapper.h"
#include <errno.h>
#include <stdio.h>
#include <stdlib.h>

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
static void* km_open_core_foundation(void) {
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
static void* km_open_system_configuration(void) {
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

int32_t whoamiOsUnixGetpwuidR(uint32_t uid, void* pwd, void* buf, uint64_t buflen, void* result) {
    (void)uid;
    (void)pwd;
    (void)buf;
    (void)buflen;
    (void)result;
#if defined(_WIN32)
    errno = ENOSYS;
    return ENOSYS;
#else
    typedef int32_t (*km_fn_t)(uint32_t, void*, void*, size_t, void*);
    static km_fn_t km_fn_ptr = NULL;
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "getpwuid_r");
    }
    if (km_fn_ptr != NULL) {
        return km_fn_ptr(uid, pwd, buf, (size_t)buflen, result);
    }
    errno = ENOSYS;
    return ENOSYS;
#endif
}

uint32_t whoamiOsUnixGeteuid(void) {
#if !defined(_WIN32)
    return (uint32_t)geteuid();
#else
    errno = ENOSYS;
    return 0;
#endif
}

int32_t whoamiOsUnixGethostname(void* name, uint64_t len) {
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
        return km_fn_ptr((char*)name, (size_t)len);
    }
    errno = ENOSYS;
    return -1;
#endif
}

uint8_t whoamiOsUnixCFStringGetCString(void* theString, void* buffer, int64_t bufferSize, uint32_t encoding) {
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
            void* cf = km_open_core_foundation();
            if (cf != NULL) {
                km_fn_ptr = (km_fn_t)dlsym(cf, "CFStringGetCString");
            }
        }
    }
    if (km_fn_ptr != NULL) {
        return km_fn_ptr(theString, buffer, bufferSize, encoding);
    }
#endif
    errno = ENOSYS;
    return 0;
}

int64_t whoamiOsUnixCFStringGetLength(void* theString) {
    (void)theString;
#if !defined(_WIN32) && defined(__APPLE__)
    typedef int64_t (*km_fn_t)(void*);
    static km_fn_t km_fn_ptr = NULL;
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "CFStringGetLength");
        if (km_fn_ptr == NULL) {
            void* cf = km_open_core_foundation();
            if (cf != NULL) {
                km_fn_ptr = (km_fn_t)dlsym(cf, "CFStringGetLength");
            }
        }
    }
    if (km_fn_ptr != NULL) {
        return km_fn_ptr(theString);
    }
#endif
    errno = ENOSYS;
    return -1;
}

int64_t whoamiOsUnixCFStringGetMaximumSizeForEncoding(int64_t length, uint32_t encoding) {
    (void)length;
    (void)encoding;
#if !defined(_WIN32) && defined(__APPLE__)
    typedef int64_t (*km_fn_t)(int64_t, uint32_t);
    static km_fn_t km_fn_ptr = NULL;
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "CFStringGetMaximumSizeForEncoding");
        if (km_fn_ptr == NULL) {
            void* cf = km_open_core_foundation();
            if (cf != NULL) {
                km_fn_ptr = (km_fn_t)dlsym(cf, "CFStringGetMaximumSizeForEncoding");
            }
        }
    }
    if (km_fn_ptr != NULL) {
        return km_fn_ptr(length, encoding);
    }
#endif
    errno = ENOSYS;
    return -1;
}

void whoamiOsUnixCFRelease(void* cf) {
    (void)cf;
#if !defined(_WIN32) && defined(__APPLE__)
    typedef void (*km_fn_t)(void*);
    static km_fn_t km_fn_ptr = NULL;
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "CFRelease");
        if (km_fn_ptr == NULL) {
            void* cfLib = km_open_core_foundation();
            if (cfLib != NULL) {
                km_fn_ptr = (km_fn_t)dlsym(cfLib, "CFRelease");
            }
        }
    }
    if (km_fn_ptr != NULL) {
        km_fn_ptr(cf);
        return;
    }
#endif
    errno = ENOSYS;
}

void* whoamiOsUnixSCDynamicStoreCopyComputerName(void* store, void* encoding) {
    (void)store;
    (void)encoding;
#if !defined(_WIN32) && defined(__APPLE__) && defined(TARGET_OS_OSX) && TARGET_OS_OSX
    typedef void* (*km_fn_t)(void*, void*);
    static km_fn_t km_fn_ptr = NULL;
    if (km_fn_ptr == NULL) {
        km_fn_ptr = (km_fn_t)dlsym(RTLD_DEFAULT, "SCDynamicStoreCopyComputerName");
        if (km_fn_ptr == NULL) {
            void* scLib = km_open_system_configuration();
            if (scLib != NULL) {
                km_fn_ptr = (km_fn_t)dlsym(scLib, "SCDynamicStoreCopyComputerName");
            }
        }
    }
    if (km_fn_ptr != NULL) {
        return km_fn_ptr(store, encoding);
    }
#endif
    errno = ENOSYS;
    return NULL;
}

int32_t whoamiOsUnixUnameExternUname(void* buf) {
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
        return km_fn_ptr(buf);
    }
    errno = ENOSYS;
    return -1;
#endif
}

int32_t whoamiOsUnixLastErrno(void) {
    return (int32_t)errno;
}

void* whoamiOsUnixGetenv(const char* name) {
    if (name == NULL) {
        return NULL;
    }
    return (void*)getenv(name);
}

int64_t whoamiOsUnixReadFile(const char* path, void* buf, uint64_t cap) {
    if (path == NULL || (buf == NULL && cap > 0)) {
        errno = EINVAL;
        return -1;
    }
    FILE* fp = fopen(path, "rb");
    if (fp == NULL) {
        return -1;
    }
    size_t total = 0;
    uint8_t* dst = (uint8_t*)buf;
    while (total < (size_t)cap) {
        size_t n = fread(dst + total, 1, (size_t)cap - total, fp);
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
    return (int64_t)total;
}

int32_t whoamiOsUnixHostKind(void) {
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
