# Immediate Actions - High-Value Files

Based on AST analysis, here are the concrete next steps.

## Summary

- **Files Present:** 16/17 (94.1%)
- **Function parity:** 115/133 matched (target 272) — 86.5%
- **Class/type parity:** 11/18 matched (target 92) — 61.1%
- **Combined symbol parity:** 126/151 matched (target 364) — 83.4%
- **Average inline-code cosine:** 0.21 (function body across 16 matched files)
- **Average documentation cosine:** 0.51 (doc text across 16 matched files)
- **Cheat-zeroed Files:** 0
- **Critical Issues:** 15 files with <0.60 function similarity
- **Needs Review:** 0 files with 0.60-0.84 function similarity
- **Excellent:** 1 files with >=0.85 function similarity

## Priority 1: Fix Incomplete High-Dependency Files

No incomplete high-dependency files detected.

## Priority 2: Port Missing High-Value Files

Critical missing files (>10 dependencies):

No missing high-value files detected.

## Detailed Work Items

Every matched file is listed below with function and type symbol parity.

### 1. result

- **Target:** `Result`
- **Similarity:** 1.00
- **Dependents:** 2
- **Priority Score:** 2000100.0
- **Functions:** 0/0 matched
- **Missing functions:** _none_
- **Types:** 1/1 matched
- **Missing types:** _none_

### 2. os.unix

- **Target:** `os.Unix`
- **Similarity:** 0.03
- **Dependents:** 0
- **Priority Score:** 122209.7
- **Functions:** 10/19 matched
- **Missing functions:** `strlen`, `strlen_gecos`, `os_from_cstring_gecos`, `os_from_cstring`, `os_from_cfstring`, `getpwuid`, `default`, `uname`, `uname`
- **Types:** 0/3 matched
- **Missing types:** `PassWd`, `Name`, `UtsName`

### 3. os.redox

- **Target:** `os.Redox`
- **Similarity:** 0.11
- **Dependents:** 0
- **Priority Score:** 62408.9
- **Functions:** 18/22 matched (target 25)
- **Missing functions:** `to_io_error`, `euid`, `egid`, `hostname`
- **Types:** 0/2 matched (target 3)
- **Missing types:** `Passwd`, `Uname`

### 4. os.windows

- **Target:** `os.Windows`
- **Similarity:** 0.09
- **Dependents:** 0
- **Priority Score:** 51709.1
- **Functions:** 10/13 matched (target 14)
- **Missing functions:** `extended_name`, `username`, `proc`
- **Types:** 2/4 matched (target 6)
- **Missing types:** `OsVersionInfoEx`, `SystemInfo`

### 5. os.web

- **Target:** `os.Web`
- **Similarity:** 0.10
- **Dependents:** 0
- **Priority Score:** 21109.0
- **Functions:** 9/11 matched (target 12)
- **Missing functions:** `user_agent`, `document_domain`
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 6. api

- **Target:** `Api`
- **Similarity:** 0.12
- **Dependents:** 0
- **Priority Score:** 1508.8
- **Functions:** 15/15 matched (target 92)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 4)
- **Missing types:** _none_

### 7. fallible

- **Target:** `fallible.Fallible`
- **Similarity:** 0.08
- **Dependents:** 0
- **Priority Score:** 1009.2
- **Functions:** 10/10 matched
- **Missing functions:** _none_
- **Types:** 0/0 matched
- **Missing types:** _none_

### 8. os.target

- **Target:** `os.Target`
- **Similarity:** 0.15
- **Dependents:** 0
- **Priority Score:** 908.5
- **Functions:** 9/9 matched
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 9. os.wasi

- **Target:** `os.Wasi`
- **Similarity:** 0.16
- **Dependents:** 0
- **Priority Score:** 908.4
- **Functions:** 9/9 matched
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 10. os.daku

- **Target:** `os.Daku`
- **Similarity:** 0.17
- **Dependents:** 0
- **Priority Score:** 908.3
- **Functions:** 9/9 matched
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 11. os

- **Target:** `os.Os`
- **Similarity:** 0.40
- **Dependents:** 0
- **Priority Score:** 706.0
- **Functions:** 5/5 matched (target 7)
- **Missing functions:** _none_
- **Types:** 2/2 matched
- **Missing types:** _none_

### 12. language

- **Target:** `Language`
- **Similarity:** 0.23
- **Dependents:** 0
- **Priority Score:** 507.7
- **Functions:** 3/3 matched (target 10)
- **Missing functions:** _none_
- **Types:** 2/2 matched (target 5)
- **Missing types:** _none_

### 13. arch

- **Target:** `Arch`
- **Similarity:** 0.25
- **Dependents:** 0
- **Priority Score:** 507.5
- **Functions:** 3/3 matched (target 42)
- **Missing functions:** _none_
- **Types:** 2/2 matched (target 30)
- **Missing types:** _none_

### 14. desktop_env

- **Target:** `DesktopEnv`
- **Similarity:** 0.22
- **Dependents:** 0
- **Priority Score:** 407.8
- **Functions:** 3/3 matched (target 7)
- **Missing functions:** _none_
- **Types:** 1/1 matched (target 19)
- **Missing types:** _none_

### 15. platform

- **Target:** `Platform`
- **Similarity:** 0.27
- **Dependents:** 0
- **Priority Score:** 207.3
- **Functions:** 1/1 matched (target 5)
- **Missing functions:** _none_
- **Types:** 1/1 matched (target 15)
- **Missing types:** _none_

### 16. conversions

- **Target:** `Conversions`
- **Similarity:** 0.02
- **Dependents:** 0
- **Priority Score:** 109.8
- **Functions:** 1/1 matched (target 2)
- **Missing functions:** _none_
- **Types:** 0/0 matched
- **Missing types:** _none_

## Success Criteria

For each file to be considered "complete":
- **Similarity ≥ 0.85** (Excellent threshold)
- All public APIs ported
- All tests ported
- Documentation ported
- port-lint header present

## Reexport / Wiring Modules

These files match `reexport_modules` patterns in `.ast_distance_config.json`. They are filtered out of
normal priority and missing-file ladders because they are wiring
modules, not direct logic ports. Consult them for call-site routing;
do not treat them as the next implementation target by default.

### Missing

| Source | Expected target | Deps | Source path | Expected path |
|--------|-----------------|------|-------------|---------------|
| `lib` | `Lib` | 0 | `lib.rs` | `Lib.kt` |

