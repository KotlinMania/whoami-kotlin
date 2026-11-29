#ifndef _GNU_SOURCE
#define _GNU_SOURCE
#endif
#include <napi.h>
#include <cstdint>
#include <cstddef>
#include <cstdlib>
#include <cstring>
#include <cerrno>
#include <string>

#ifdef _WIN32
#ifndef WIN32_LEAN_AND_MEAN
#define WIN32_LEAN_AND_MEAN
#endif
#include <windows.h>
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

[[maybe_unused]] static inline uint64_t km_napi_arg_u64(const Napi::Value& v) {
    if (v.IsNull() || v.IsUndefined()) return 0;
    if (v.IsString()) {
        std::string s = v.As<Napi::String>().Utf8Value();
        return static_cast<uint64_t>(std::strtoull(s.c_str(), nullptr, 10));
    }
    if (v.IsNumber()) return static_cast<uint64_t>(v.As<Napi::Number>().Int64Value());
    return 0;
}

static Napi::Value whoamiOsWindowsGetUserNameExW_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    int32_t nameFormat = km_info.Length() > 0 ? km_info[0].ToNumber().Int32Value() : 0;
    void* lpNameBuffer = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    void* nSize = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0));
    (void)nameFormat;
    (void)lpNameBuffer;
    (void)nSize;
#ifdef _WIN32
    typedef uint8_t (__stdcall *km_fn_t)(int32_t, void*, void*);
    static km_fn_t km_fn_ptr = nullptr;
    if (km_fn_ptr == nullptr) {
        HMODULE mod = GetModuleHandleA("secur32.dll");
        if (mod == nullptr) mod = LoadLibraryA("secur32.dll");
        if (mod != nullptr) km_fn_ptr = reinterpret_cast<km_fn_t>(reinterpret_cast<void*>(GetProcAddress(mod, "GetUserNameExW")));
    }
    if (km_fn_ptr != nullptr) {
        return Napi::Number::New(km_env, static_cast<int32_t>(km_fn_ptr(nameFormat, lpNameBuffer, nSize)));
    }
    SetLastError(ERROR_PROC_NOT_FOUND);
    return Napi::Number::New(km_env, 0);
#else
    errno = ENOSYS;
    return Napi::Number::New(km_env, 0);
#endif
}

static Napi::Value whoamiOsWindowsGetUserNameW_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* a = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* b = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    (void)a;
    (void)b;
#ifdef _WIN32
    typedef int32_t (__stdcall *km_fn_t)(void*, void*);
    static km_fn_t km_fn_ptr = nullptr;
    if (km_fn_ptr == nullptr) {
        HMODULE mod = GetModuleHandleA("advapi32.dll");
        if (mod == nullptr) mod = LoadLibraryA("advapi32.dll");
        if (mod != nullptr) km_fn_ptr = reinterpret_cast<km_fn_t>(reinterpret_cast<void*>(GetProcAddress(mod, "GetUserNameW")));
    }
    if (km_fn_ptr != nullptr) {
        return Napi::Number::New(km_env, km_fn_ptr(a, b));
    }
    SetLastError(ERROR_PROC_NOT_FOUND);
    return Napi::Number::New(km_env, 0);
#else
    errno = ENOSYS;
    return Napi::Number::New(km_env, 0);
#endif
}

static Napi::Value whoamiOsWindowsGetUserPreferredUILanguages_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    uint64_t dwFlags = km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0;
    void* pulNumLanguages = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    void* pwszLanguagesBuffer = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0));
    void* pcchLanguagesBuffer = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 3 ? km_napi_arg_u64(km_info[3]) : 0));
    (void)dwFlags;
    (void)pulNumLanguages;
    (void)pwszLanguagesBuffer;
    (void)pcchLanguagesBuffer;
#ifdef _WIN32
    typedef int32_t (__stdcall *km_fn_t)(uint32_t, void*, void*, void*);
    static km_fn_t km_fn_ptr = nullptr;
    if (km_fn_ptr == nullptr) {
        HMODULE mod = GetModuleHandleA("kernel32.dll");
        if (mod == nullptr) mod = LoadLibraryA("kernel32.dll");
        if (mod != nullptr) km_fn_ptr = reinterpret_cast<km_fn_t>(reinterpret_cast<void*>(GetProcAddress(mod, "GetUserPreferredUILanguages")));
    }
    if (km_fn_ptr != nullptr) {
        return Napi::Number::New(km_env, km_fn_ptr(static_cast<uint32_t>(dwFlags), pulNumLanguages, pwszLanguagesBuffer, pcchLanguagesBuffer));
    }
    SetLastError(ERROR_PROC_NOT_FOUND);
    return Napi::Number::New(km_env, 0);
#else
    errno = ENOSYS;
    return Napi::Number::New(km_env, 0);
#endif
}

static Napi::Value whoamiOsWindowsGetNativeSystemInfo_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* systemInfo = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    (void)systemInfo;
#ifdef _WIN32
    GetNativeSystemInfo(static_cast<LPSYSTEM_INFO>(systemInfo));
#else
    errno = ENOSYS;
#endif
    return km_env.Undefined();
}

static Napi::Value whoamiOsWindowsGetComputerNameExW_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    int32_t nameType = km_info.Length() > 0 ? km_info[0].ToNumber().Int32Value() : 0;
    void* lpBuffer = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    void* nSize = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0));
    (void)nameType;
    (void)lpBuffer;
    (void)nSize;
#ifdef _WIN32
    typedef int32_t (__stdcall *km_fn_t)(int32_t, void*, void*);
    static km_fn_t km_fn_ptr = nullptr;
    if (km_fn_ptr == nullptr) {
        HMODULE mod = GetModuleHandleA("kernel32.dll");
        if (mod == nullptr) mod = LoadLibraryA("kernel32.dll");
        if (mod != nullptr) km_fn_ptr = reinterpret_cast<km_fn_t>(reinterpret_cast<void*>(GetProcAddress(mod, "GetComputerNameExW")));
    }
    if (km_fn_ptr != nullptr) {
        return Napi::Number::New(km_env, km_fn_ptr(nameType, lpBuffer, nSize));
    }
    SetLastError(ERROR_PROC_NOT_FOUND);
    return Napi::Number::New(km_env, 0);
#else
    errno = ENOSYS;
    return Napi::Number::New(km_env, 0);
#endif
}

static Napi::Value whoamiOsWindowsDistroExternLoadLibraryExW_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* filename = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* hfile = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    uint64_t dwflags = km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0;
    (void)filename;
    (void)hfile;
    (void)dwflags;
#ifdef _WIN32
    HMODULE mod = LoadLibraryExW(static_cast<LPCWSTR>(filename), static_cast<HANDLE>(hfile), static_cast<DWORD>(dwflags));
    return Napi::String::New(km_env, std::to_string(static_cast<int64_t>(reinterpret_cast<uintptr_t>(mod))));
#else
    errno = ENOSYS;
    return Napi::String::New(km_env, "0");
#endif
}

static Napi::Value whoamiOsWindowsDistroExternFreeLibrary_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* hmodule = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    (void)hmodule;
#ifdef _WIN32
    return Napi::Number::New(km_env, static_cast<int32_t>(FreeLibrary(static_cast<HMODULE>(hmodule))));
#else
    errno = ENOSYS;
    return Napi::Number::New(km_env, 0);
#endif
}

static Napi::Value whoamiOsWindowsDistroExternGetProcAddress_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* hmodule = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    const char* procname = reinterpret_cast<const char*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    (void)hmodule;
    (void)procname;
#ifdef _WIN32
    void* proc = reinterpret_cast<void*>(GetProcAddress(static_cast<HMODULE>(hmodule), procname));
    return Napi::String::New(km_env, std::to_string(static_cast<int64_t>(reinterpret_cast<uintptr_t>(proc))));
#else
    errno = ENOSYS;
    return Napi::String::New(km_env, "0");
#endif
}

static Napi::Value whoamiOsWindowsCallRtlGetVersion_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* fnPtr = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* versionPtr = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    (void)fnPtr;
    (void)versionPtr;
#ifdef _WIN32
    if (fnPtr == nullptr || versionPtr == nullptr) {
        return Napi::Number::New(km_env, static_cast<int32_t>(0xC000000Du));
    }
    typedef uint32_t (__stdcall *km_rtl_fn_t)(void*);
    km_rtl_fn_t fn = reinterpret_cast<km_rtl_fn_t>(fnPtr);
    return Napi::Number::New(km_env, static_cast<int32_t>(fn(versionPtr)));
#else
    errno = ENOSYS;
    return Napi::Number::New(km_env, static_cast<int32_t>(0xC0000001u));
#endif
}

static Napi::Value whoamiOsWindowsLastError_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
#ifdef _WIN32
    return Napi::Number::New(km_env, static_cast<int32_t>(GetLastError()));
#else
    return Napi::Number::New(km_env, static_cast<int32_t>(errno));
#endif
}

static void register_os_windows_napi(Napi::Env env, Napi::Object exports) {
    exports.Set("whoamiOsWindowsGetUserNameExW", Napi::Function::New(env, whoamiOsWindowsGetUserNameExW_napi));
    exports.Set("whoamiOsWindowsGetUserNameW", Napi::Function::New(env, whoamiOsWindowsGetUserNameW_napi));
    exports.Set("whoamiOsWindowsGetUserPreferredUILanguages", Napi::Function::New(env, whoamiOsWindowsGetUserPreferredUILanguages_napi));
    exports.Set("whoamiOsWindowsGetNativeSystemInfo", Napi::Function::New(env, whoamiOsWindowsGetNativeSystemInfo_napi));
    exports.Set("whoamiOsWindowsGetComputerNameExW", Napi::Function::New(env, whoamiOsWindowsGetComputerNameExW_napi));
    exports.Set("whoamiOsWindowsDistroExternLoadLibraryExW", Napi::Function::New(env, whoamiOsWindowsDistroExternLoadLibraryExW_napi));
    exports.Set("whoamiOsWindowsDistroExternFreeLibrary", Napi::Function::New(env, whoamiOsWindowsDistroExternFreeLibrary_napi));
    exports.Set("whoamiOsWindowsDistroExternGetProcAddress", Napi::Function::New(env, whoamiOsWindowsDistroExternGetProcAddress_napi));
    exports.Set("whoamiOsWindowsCallRtlGetVersion", Napi::Function::New(env, whoamiOsWindowsCallRtlGetVersion_napi));
    exports.Set("whoamiOsWindowsLastError", Napi::Function::New(env, whoamiOsWindowsLastError_napi));
}

static KmNapiRegistrarNode registrar_node = { &register_os_windows_napi, nullptr };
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
