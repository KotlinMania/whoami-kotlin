#ifndef WHOAMI_OS_WINDOWS_OS_WINDOWS_WRAPPER_H
#define WHOAMI_OS_WINDOWS_OS_WINDOWS_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

uint8_t whoamiOsWindowsGetUserNameExW(int32_t nameFormat, void* lpNameBuffer, void* nSize);
int32_t whoamiOsWindowsGetUserNameW(char* a, void* b);
int32_t whoamiOsWindowsGetUserPreferredUILanguages(uint64_t dwFlags, void* pulNumLanguages, void* pwszLanguagesBuffer, void* pcchLanguagesBuffer);
void whoamiOsWindowsGetNativeSystemInfo(void* systemInfo);
int32_t whoamiOsWindowsGetComputerNameExW(int32_t nameType, void* lpBuffer, void* nSize);
void* whoamiOsWindowsDistroExternLoadLibraryExW(void* filename, void* hfile, uint64_t dwflags);
int32_t whoamiOsWindowsDistroExternFreeLibrary(void* hmodule);
void* whoamiOsWindowsDistroExternGetProcAddress(void* hmodule, const char* procname);
uint32_t whoamiOsWindowsCallRtlGetVersion(void* fnPtr, void* versionPtr);
int32_t whoamiOsWindowsLastError(void);

#ifdef __cplusplus
}
#endif

#endif /* WHOAMI_OS_WINDOWS_OS_WINDOWS_WRAPPER_H */
