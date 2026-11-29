#ifndef _GNU_SOURCE
#define _GNU_SOURCE
#endif
#include "os_windows_wrapper.h"
#include <errno.h>

#ifdef _WIN32
#ifndef WIN32_LEAN_AND_MEAN
#define WIN32_LEAN_AND_MEAN
#endif
#include <windows.h>
#endif

uint8_t whoamiOsWindowsGetUserNameExW(int32_t nameFormat, void* lpNameBuffer, void* nSize) {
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
        return km_fn_ptr(nameFormat, lpNameBuffer, nSize);
    }
    SetLastError(ERROR_PROC_NOT_FOUND);
    return 0;
#else
    errno = ENOSYS;
    return 0;
#endif
}

int32_t whoamiOsWindowsGetUserNameW(char* a, void* b) {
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
        return km_fn_ptr((void*)a, b);
    }
    SetLastError(ERROR_PROC_NOT_FOUND);
    return 0;
#else
    errno = ENOSYS;
    return 0;
#endif
}

int32_t whoamiOsWindowsGetUserPreferredUILanguages(uint64_t dwFlags, void* pulNumLanguages, void* pwszLanguagesBuffer, void* pcchLanguagesBuffer) {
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
        return km_fn_ptr((uint32_t)dwFlags, pulNumLanguages, pwszLanguagesBuffer, pcchLanguagesBuffer);
    }
    SetLastError(ERROR_PROC_NOT_FOUND);
    return 0;
#else
    errno = ENOSYS;
    return 0;
#endif
}

void whoamiOsWindowsGetNativeSystemInfo(void* systemInfo) {
    (void)systemInfo;
#ifdef _WIN32
    GetNativeSystemInfo((LPSYSTEM_INFO)systemInfo);
#else
    errno = ENOSYS;
#endif
}

int32_t whoamiOsWindowsGetComputerNameExW(int32_t nameType, void* lpBuffer, void* nSize) {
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
        return km_fn_ptr(nameType, lpBuffer, nSize);
    }
    SetLastError(ERROR_PROC_NOT_FOUND);
    return 0;
#else
    errno = ENOSYS;
    return 0;
#endif
}

void* whoamiOsWindowsDistroExternLoadLibraryExW(void* filename, void* hfile, uint64_t dwflags) {
    (void)filename;
    (void)hfile;
    (void)dwflags;
#ifdef _WIN32
    return (void*)LoadLibraryExW((LPCWSTR)filename, (HANDLE)hfile, (DWORD)dwflags);
#else
    errno = ENOSYS;
    return NULL;
#endif
}

int32_t whoamiOsWindowsDistroExternFreeLibrary(void* hmodule) {
    (void)hmodule;
#ifdef _WIN32
    return (int32_t)FreeLibrary((HMODULE)hmodule);
#else
    errno = ENOSYS;
    return 0;
#endif
}

void* whoamiOsWindowsDistroExternGetProcAddress(void* hmodule, const char* procname) {
    (void)hmodule;
    (void)procname;
#ifdef _WIN32
    return (void*)GetProcAddress((HMODULE)hmodule, procname);
#else
    errno = ENOSYS;
    return NULL;
#endif
}

uint32_t whoamiOsWindowsCallRtlGetVersion(void* fnPtr, void* versionPtr) {
    (void)fnPtr;
    (void)versionPtr;
#ifdef _WIN32
    if (fnPtr == NULL || versionPtr == NULL) {
        return (uint32_t)0xC000000Du;
    }
    typedef uint32_t (__stdcall *km_rtl_fn_t)(void*);
    km_rtl_fn_t fn = (km_rtl_fn_t)fnPtr;
    return fn(versionPtr);
#else
    errno = ENOSYS;
    return (uint32_t)0xC0000001u;
#endif
}

int32_t whoamiOsWindowsLastError(void) {
#ifdef _WIN32
    return (int32_t)GetLastError();
#else
    return (int32_t)errno;
#endif
}
