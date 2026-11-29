# Immediate Actions - High-Value Files

Based on AST analysis, here are the concrete next steps.

## Summary

- **Files Present:** 16/17 (94.1%)
- **Function parity:** 129/133 matched (target 369) — 97.0%
- **Class/type parity:** 18/18 matched (target 114) — 100.0%
- **Combined symbol parity:** 147/151 matched (target 483) — 97.4%
- **Average inline-code cosine:** 0.22 (function body across 16 matched files)
- **Average documentation cosine:** 0.49 (doc text across 16 matched files)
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

### 2. os.redox

- **Target:** `redox.Redox`
- **Similarity:** 0.13
- **Dependents:** 0
- **Priority Score:** 22408.7
- **Functions:** 20/22 matched (target 35)
- **Missing functions:** `euid`, `egid`
- **Types:** 2/2 matched (target 3)
- **Missing types:** _none_

### 3. os.unix

- **Target:** `unix.Unix`
- **Similarity:** 0.19
- **Dependents:** 0
- **Priority Score:** 12208.1
- **Functions:** 18/19 matched (target 51)
- **Missing functions:** `uname`
- **Types:** 3/3 matched (target 6)
- **Missing types:** _none_

### 4. os.windows

- **Target:** `windows.Windows`
- **Similarity:** 0.15
- **Dependents:** 0
- **Priority Score:** 11708.5
- **Functions:** 12/13 matched (target 41)
- **Missing functions:** `proc`
- **Types:** 4/4 matched (target 25)
- **Missing types:** _none_

### 5. api

- **Target:** `Api`
- **Similarity:** 0.12
- **Dependents:** 0
- **Priority Score:** 1508.8
- **Functions:** 15/15 matched (target 92)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 4)
- **Missing types:** _none_

### 6. os.web

- **Target:** `web.Web`
- **Similarity:** 0.09
- **Dependents:** 0
- **Priority Score:** 1109.1
- **Functions:** 11/11 matched (target 23)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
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
- **Similarity:** 0.13
- **Dependents:** 0
- **Priority Score:** 908.7
- **Functions:** 9/9 matched
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 9. os.wasi

- **Target:** `wasi.Wasi`
- **Similarity:** 0.14
- **Dependents:** 0
- **Priority Score:** 908.6
- **Functions:** 9/9 matched (target 18)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 10. os.daku

- **Target:** `daku.Daku`
- **Similarity:** 0.16
- **Dependents:** 0
- **Priority Score:** 908.4
- **Functions:** 9/9 matched (target 18)
- **Missing functions:** _none_
- **Types:** 0/0 matched (target 1)
- **Missing types:** _none_

### 11. os

- **Target:** `os.Os`
- **Similarity:** 0.40
- **Dependents:** 0
- **Priority Score:** 706.0
- **Functions:** 5/5 matched (target 6)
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

