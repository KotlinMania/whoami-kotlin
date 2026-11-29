#ifndef WHOAMI_OS_UNIX_OS_UNIX_WRAPPER_H
#define WHOAMI_OS_UNIX_OS_UNIX_WRAPPER_H

#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

int32_t whoamiOsUnixGetpwuidR(uint32_t uid, void* pwd, void* buf, uint64_t buflen, void* result);
uint32_t whoamiOsUnixGeteuid(void);
int32_t whoamiOsUnixGethostname(void* name, uint64_t len);
uint8_t whoamiOsUnixCFStringGetCString(void* theString, void* buffer, int64_t bufferSize, uint32_t encoding);
int64_t whoamiOsUnixCFStringGetLength(void* theString);
int64_t whoamiOsUnixCFStringGetMaximumSizeForEncoding(int64_t length, uint32_t encoding);
void whoamiOsUnixCFRelease(void* cf);
void* whoamiOsUnixSCDynamicStoreCopyComputerName(void* store, void* encoding);
int32_t whoamiOsUnixUnameExternUname(void* buf);
int32_t whoamiOsUnixLastErrno(void);
void* whoamiOsUnixGetenv(const char* name);
int64_t whoamiOsUnixReadFile(const char* path, void* buf, uint64_t cap);
int32_t whoamiOsUnixHostKind(void);

#ifdef __cplusplus
}
#endif

#endif /* WHOAMI_OS_UNIX_OS_UNIX_WRAPPER_H */
