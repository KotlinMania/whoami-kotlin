#ifndef _GNU_SOURCE
#define _GNU_SOURCE
#endif
#include <napi.h>
#include <cstdint>
#include <cstddef>
#include <cstdio>
#include <cstdlib>
#include <cstring>
#include <cerrno>
#include <string>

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

struct KmNapiRegistrarNode {
    void (*register_fn)(Napi::Env, Napi::Object);
    KmNapiRegistrarNode* next;
};
#if defined(__GNUC__) || defined(__clang__)
__attribute__((visibility("hidden")))
#endif
extern KmNapiRegistrarNode* km_napi_registrar_head;

namespace {

[[maybe_unused]] static inline int64_t km_napi_arg_i64(const Napi::Value& v) {
    if (v.IsNull() || v.IsUndefined()) return 0;
    if (v.IsString()) {
        std::string s = v.As<Napi::String>().Utf8Value();
        return static_cast<int64_t>(std::strtoll(s.c_str(), nullptr, 10));
    }
    if (v.IsNumber()) return v.As<Napi::Number>().Int64Value();
    return 0;
}

[[maybe_unused]] static inline uint64_t km_napi_arg_u64(const Napi::Value& v) {
    if (v.IsNull() || v.IsUndefined()) return 0;
    if (v.IsString()) {
        std::string s = v.As<Napi::String>().Utf8Value();
        return static_cast<uint64_t>(std::strtoull(s.c_str(), nullptr, 10));
    }
    if (v.IsNumber()) return static_cast<uint64_t>(v.As<Napi::Number>().Int64Value());
    return 0;
}

#if !defined(_WIN32) && defined(__APPLE__)
static void* km_napi_open_core_foundation() {
    static void* handle = nullptr;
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
static void* km_napi_open_system_configuration() {
    static void* handle = nullptr;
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

static Napi::Value whoamiOsUnixGetpwuidR_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    uint32_t uid = static_cast<uint32_t>(km_info.Length() > 0 ? km_info[0].ToNumber().Int32Value() : 0);
    void* pwd = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    void* buf = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0));
    uint64_t buflen = km_info.Length() > 3 ? km_napi_arg_u64(km_info[3]) : 0;
    void* result = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 4 ? km_napi_arg_u64(km_info[4]) : 0));
    (void)uid;
    (void)pwd;
    (void)buf;
    (void)buflen;
    (void)result;
#ifdef _WIN32
    errno = ENOSYS;
    return Napi::Number::New(km_env, static_cast<int32_t>(ENOSYS));
#else
    typedef int32_t (*km_fn_t)(uint32_t, void*, void*, size_t, void*);
    static km_fn_t km_fn_ptr = nullptr;
    if (km_fn_ptr == nullptr) {
        km_fn_ptr = reinterpret_cast<km_fn_t>(dlsym(RTLD_DEFAULT, "getpwuid_r"));
    }
    int32_t km_res = ENOSYS;
    if (km_fn_ptr != nullptr) {
        km_res = km_fn_ptr(uid, pwd, buf, static_cast<size_t>(buflen), result);
    } else {
        errno = ENOSYS;
    }
    return Napi::Number::New(km_env, km_res);
#endif
}

static Napi::Value whoamiOsUnixGeteuid_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
#if !defined(_WIN32)
    return Napi::Number::New(km_env, static_cast<int32_t>(static_cast<uint32_t>(geteuid())));
#else
    errno = ENOSYS;
    return Napi::Number::New(km_env, 0);
#endif
}

static Napi::Value whoamiOsUnixGethostname_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* name = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    uint64_t len = km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0;
    (void)name;
    (void)len;
#ifdef _WIN32
    errno = ENOSYS;
    return Napi::Number::New(km_env, -1);
#else
    typedef int32_t (*km_fn_t)(char*, size_t);
    static km_fn_t km_fn_ptr = nullptr;
    if (km_fn_ptr == nullptr) {
        km_fn_ptr = reinterpret_cast<km_fn_t>(dlsym(RTLD_DEFAULT, "gethostname"));
    }
    int32_t km_res = -1;
    if (km_fn_ptr != nullptr) {
        km_res = km_fn_ptr(static_cast<char*>(name), static_cast<size_t>(len));
    } else {
        errno = ENOSYS;
    }
    return Napi::Number::New(km_env, km_res);
#endif
}

static Napi::Value whoamiOsUnixCFStringGetCString_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* theString = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* buffer = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    int64_t bufferSize = km_info.Length() > 2 ? km_napi_arg_i64(km_info[2]) : 0;
    uint32_t encoding = static_cast<uint32_t>(km_info.Length() > 3 ? km_info[3].ToNumber().Int32Value() : 0);
    (void)theString;
    (void)buffer;
    (void)bufferSize;
    (void)encoding;
#if !defined(_WIN32) && defined(__APPLE__)
    typedef uint8_t (*km_fn_t)(void*, void*, int64_t, uint32_t);
    static km_fn_t km_fn_ptr = nullptr;
    if (km_fn_ptr == nullptr) {
        km_fn_ptr = reinterpret_cast<km_fn_t>(dlsym(RTLD_DEFAULT, "CFStringGetCString"));
        if (km_fn_ptr == nullptr) {
            void* cf = km_napi_open_core_foundation();
            if (cf != nullptr) {
                km_fn_ptr = reinterpret_cast<km_fn_t>(dlsym(cf, "CFStringGetCString"));
            }
        }
    }
    if (km_fn_ptr != nullptr) {
        return Napi::Number::New(km_env, static_cast<int32_t>(km_fn_ptr(theString, buffer, bufferSize, encoding)));
    }
#endif
    errno = ENOSYS;
    return Napi::Number::New(km_env, 0);
}

static Napi::Value whoamiOsUnixCFStringGetLength_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* theString = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    (void)theString;
#if !defined(_WIN32) && defined(__APPLE__)
    typedef int64_t (*km_fn_t)(void*);
    static km_fn_t km_fn_ptr = nullptr;
    if (km_fn_ptr == nullptr) {
        km_fn_ptr = reinterpret_cast<km_fn_t>(dlsym(RTLD_DEFAULT, "CFStringGetLength"));
        if (km_fn_ptr == nullptr) {
            void* cf = km_napi_open_core_foundation();
            if (cf != nullptr) {
                km_fn_ptr = reinterpret_cast<km_fn_t>(dlsym(cf, "CFStringGetLength"));
            }
        }
    }
    if (km_fn_ptr != nullptr) {
        return Napi::String::New(km_env, std::to_string(km_fn_ptr(theString)));
    }
#endif
    errno = ENOSYS;
    return Napi::String::New(km_env, "-1");
}

static Napi::Value whoamiOsUnixCFStringGetMaximumSizeForEncoding_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    int64_t length = km_info.Length() > 0 ? km_napi_arg_i64(km_info[0]) : 0;
    uint32_t encoding = static_cast<uint32_t>(km_info.Length() > 1 ? km_info[1].ToNumber().Int32Value() : 0);
    (void)length;
    (void)encoding;
#if !defined(_WIN32) && defined(__APPLE__)
    typedef int64_t (*km_fn_t)(int64_t, uint32_t);
    static km_fn_t km_fn_ptr = nullptr;
    if (km_fn_ptr == nullptr) {
        km_fn_ptr = reinterpret_cast<km_fn_t>(dlsym(RTLD_DEFAULT, "CFStringGetMaximumSizeForEncoding"));
        if (km_fn_ptr == nullptr) {
            void* cf = km_napi_open_core_foundation();
            if (cf != nullptr) {
                km_fn_ptr = reinterpret_cast<km_fn_t>(dlsym(cf, "CFStringGetMaximumSizeForEncoding"));
            }
        }
    }
    if (km_fn_ptr != nullptr) {
        return Napi::String::New(km_env, std::to_string(km_fn_ptr(length, encoding)));
    }
#endif
    errno = ENOSYS;
    return Napi::String::New(km_env, "-1");
}

static Napi::Value whoamiOsUnixCFRelease_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* cf = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    (void)cf;
#if !defined(_WIN32) && defined(__APPLE__)
    typedef void (*km_fn_t)(void*);
    static km_fn_t km_fn_ptr = nullptr;
    if (km_fn_ptr == nullptr) {
        km_fn_ptr = reinterpret_cast<km_fn_t>(dlsym(RTLD_DEFAULT, "CFRelease"));
        if (km_fn_ptr == nullptr) {
            void* cfLib = km_napi_open_core_foundation();
            if (cfLib != nullptr) {
                km_fn_ptr = reinterpret_cast<km_fn_t>(dlsym(cfLib, "CFRelease"));
            }
        }
    }
    if (km_fn_ptr != nullptr) {
        km_fn_ptr(cf);
        return km_env.Undefined();
    }
#endif
    errno = ENOSYS;
    return km_env.Undefined();
}

static Napi::Value whoamiOsUnixSCDynamicStoreCopyComputerName_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* store = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* encoding = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    (void)store;
    (void)encoding;
#if !defined(_WIN32) && defined(__APPLE__) && defined(TARGET_OS_OSX) && TARGET_OS_OSX
    typedef void* (*km_fn_t)(void*, void*);
    static km_fn_t km_fn_ptr = nullptr;
    if (km_fn_ptr == nullptr) {
        km_fn_ptr = reinterpret_cast<km_fn_t>(dlsym(RTLD_DEFAULT, "SCDynamicStoreCopyComputerName"));
        if (km_fn_ptr == nullptr) {
            void* scLib = km_napi_open_system_configuration();
            if (scLib != nullptr) {
                km_fn_ptr = reinterpret_cast<km_fn_t>(dlsym(scLib, "SCDynamicStoreCopyComputerName"));
            }
        }
    }
    if (km_fn_ptr != nullptr) {
        void* res = km_fn_ptr(store, encoding);
        return Napi::String::New(km_env, std::to_string(static_cast<int64_t>(reinterpret_cast<uintptr_t>(res))));
    }
#endif
    errno = ENOSYS;
    return Napi::String::New(km_env, "0");
}

static Napi::Value whoamiOsUnixUnameExternUname_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* buf = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    (void)buf;
#ifdef _WIN32
    errno = ENOSYS;
    return Napi::Number::New(km_env, -1);
#else
    typedef int32_t (*km_fn_t)(void*);
    static km_fn_t km_fn_ptr = nullptr;
    if (km_fn_ptr == nullptr) {
        km_fn_ptr = reinterpret_cast<km_fn_t>(dlsym(RTLD_DEFAULT, "uname"));
    }
    int32_t km_res = -1;
    if (km_fn_ptr != nullptr) {
        km_res = km_fn_ptr(buf);
    } else {
        errno = ENOSYS;
    }
    return Napi::Number::New(km_env, km_res);
#endif
}

static Napi::Value whoamiOsUnixLastErrno_napi(const Napi::CallbackInfo& km_info) {
    return Napi::Number::New(km_info.Env(), static_cast<int32_t>(errno));
}

static Napi::Value whoamiOsUnixGetenv_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    const char* name = reinterpret_cast<const char*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* val = name != nullptr ? reinterpret_cast<void*>(std::getenv(name)) : nullptr;
    return Napi::String::New(km_env, std::to_string(static_cast<int64_t>(reinterpret_cast<uintptr_t>(val))));
}

static Napi::Value whoamiOsUnixReadFile_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    const char* path = reinterpret_cast<const char*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    uint8_t* dst = reinterpret_cast<uint8_t*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    size_t cap = static_cast<size_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0);
    if (path == nullptr || (dst == nullptr && cap > 0)) {
        errno = EINVAL;
        return Napi::String::New(km_env, "-1");
    }
    std::FILE* fp = std::fopen(path, "rb");
    if (fp == nullptr) {
        return Napi::String::New(km_env, "-1");
    }
    size_t total = 0;
    while (total < cap) {
        size_t n = std::fread(dst + total, 1, cap - total, fp);
        if (n == 0) {
            if (std::ferror(fp)) {
                int saved = errno;
                std::fclose(fp);
                errno = saved != 0 ? saved : EIO;
                return Napi::String::New(km_env, "-1");
            }
            break;
        }
        total += n;
    }
    std::fclose(fp);
    return Napi::String::New(km_env, std::to_string(static_cast<int64_t>(total)));
}

static Napi::Value whoamiOsUnixHostKind_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
#if defined(_WIN32)
    int32_t kind = 1;
#elif defined(__APPLE__)
#if defined(TARGET_OS_WATCH) && TARGET_OS_WATCH
    int32_t kind = 5;
#elif defined(TARGET_OS_TV) && TARGET_OS_TV
    int32_t kind = 4;
#elif defined(TARGET_OS_IOS) && TARGET_OS_IOS
    int32_t kind = 3;
#else
    int32_t kind = 2;
#endif
#elif defined(__ANDROID__)
    int32_t kind = 6;
#elif defined(__linux__)
    int32_t kind = 7;
#elif defined(__FreeBSD__) || defined(__OpenBSD__) || defined(__NetBSD__) || defined(__DragonFly__)
    int32_t kind = 8;
#elif defined(__illumos__) || defined(__sun)
    int32_t kind = 9;
#else
    int32_t kind = 0;
#endif
    return Napi::Number::New(km_env, kind);
}

static void register_os_unix_napi(Napi::Env env, Napi::Object exports) {
    exports.Set("whoamiOsUnixGetpwuidR", Napi::Function::New(env, whoamiOsUnixGetpwuidR_napi));
    exports.Set("whoamiOsUnixGeteuid", Napi::Function::New(env, whoamiOsUnixGeteuid_napi));
    exports.Set("whoamiOsUnixGethostname", Napi::Function::New(env, whoamiOsUnixGethostname_napi));
    exports.Set("whoamiOsUnixCFStringGetCString", Napi::Function::New(env, whoamiOsUnixCFStringGetCString_napi));
    exports.Set("whoamiOsUnixCFStringGetLength", Napi::Function::New(env, whoamiOsUnixCFStringGetLength_napi));
    exports.Set("whoamiOsUnixCFStringGetMaximumSizeForEncoding", Napi::Function::New(env, whoamiOsUnixCFStringGetMaximumSizeForEncoding_napi));
    exports.Set("whoamiOsUnixCFRelease", Napi::Function::New(env, whoamiOsUnixCFRelease_napi));
    exports.Set("whoamiOsUnixSCDynamicStoreCopyComputerName", Napi::Function::New(env, whoamiOsUnixSCDynamicStoreCopyComputerName_napi));
    exports.Set("whoamiOsUnixUnameExternUname", Napi::Function::New(env, whoamiOsUnixUnameExternUname_napi));
    exports.Set("whoamiOsUnixLastErrno", Napi::Function::New(env, whoamiOsUnixLastErrno_napi));
    exports.Set("whoamiOsUnixGetenv", Napi::Function::New(env, whoamiOsUnixGetenv_napi));
    exports.Set("whoamiOsUnixReadFile", Napi::Function::New(env, whoamiOsUnixReadFile_napi));
    exports.Set("whoamiOsUnixHostKind", Napi::Function::New(env, whoamiOsUnixHostKind_napi));
}

static KmNapiRegistrarNode registrar_node = { &register_os_unix_napi, nullptr };
struct KmNapiAutoRegister {
    KmNapiAutoRegister() {
        registrar_node.next = km_napi_registrar_head;
        km_napi_registrar_head = &registrar_node;
    }
};
static KmNapiAutoRegister auto_register_instance;

} // namespace

#ifdef KM_NAPI_STANDALONE_MODULE
#if defined(__GNUC__) || defined(__clang__)
__attribute__((visibility("hidden")))
#endif
KmNapiRegistrarNode* km_napi_registrar_head = nullptr;
static Napi::Object KmNapiStandaloneInit(Napi::Env env, Napi::Object exports) {
    for (KmNapiRegistrarNode* cur = km_napi_registrar_head; cur != nullptr; cur = cur->next) {
        cur->register_fn(env, exports);
    }
    return exports;
}
NODE_API_MODULE(NODE_GYP_MODULE_NAME, KmNapiStandaloneInit)
#endif
