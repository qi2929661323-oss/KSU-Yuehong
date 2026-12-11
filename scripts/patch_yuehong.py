#!/usr/bin/env python3
"""把月虹的构建脚本适配到 KernelSU 的 AGP 9.5."""
import glob
import os
import re
import sys

ROOT = "ksu-root/manager/yuehong-src"
changed = 0

for path in glob.glob(f"{ROOT}/**/build.gradle", recursive=True):
    if "/gradle/" in path:
        continue
    src = open(path, encoding="utf-8").read()
    out = src

    # 1) AGP 9 内置 Kotlin，kotlin.android 插件会直接报错
    out = re.sub(r"^\s*id\(['\"]org\.jetbrains\.kotlin\.android['\"]\)\s*$", "", out, flags=re.M)
    out = re.sub(r"^\s*id\s+['\"]org\.jetbrains\.kotlin\.android['\"]\s*$", "", out, flags=re.M)

    # 2) AGP 9 移除了 kotlinOptions {}
    out = re.sub(r"\n\s*kotlinOptions\s*\{[^{}]*\}", "", out)

    # 3) compileSdk 原本由月虹根 subprojects{} 注入，这里补进各模块
    if ("com.android.library" in out or "com.android.application" in out) and "compileSdk" not in out:
        out = re.sub(r"^android\s*\{", "android {\n    compileSdk 37", out, count=1, flags=re.M)

    # 4) maven-publish 配置与 AGP 9.5 不兼容，且与本次合并无关
    out = re.sub(r"^\s*apply from:\s*file\(['\"]\.\./publish\.gradle['\"]\)\s*$", "", out, flags=re.M)

    if out != src:
        open(path, "w", encoding="utf-8").write(out)
        print("  patched:", path)
        changed += 1

# 5) KernelSU 仓库根有 Cargo.toml workspace，会把月虹的 Rust crate 误吞进去。
#    给每个 crate 加空 [workspace] 表，声明它是独立 workspace。
for cargo in glob.glob(f"{ROOT}/**/Cargo.toml", recursive=True):
    if "/target/" in cargo:
        continue
    src = open(cargo, encoding="utf-8").read()
    if "[workspace]" in src:
        continue
    open(cargo, "a", encoding="utf-8").write("\n[workspace]\n")
    print("  standalone workspace:", cargo)
    changed += 1

# 6) ghostlock 的 build.gradle 硬编码了 Windows 版工具链后缀，CI 是 Linux。
ghostlock = f"{ROOT}/third_party/ghostlock/app/build.gradle"
if os.path.exists(ghostlock):
    src = open(ghostlock, encoding="utf-8").read()
    out = src
    out = out.replace(
        "    def clang = new File(ndkBin, 'aarch64-linux-android34-clang.cmd').absolutePath",
        "    def isWinHost = System.getProperty('os.name').toLowerCase().contains('windows')\n"
        "    def clang = new File(ndkBin, isWinHost ? 'aarch64-linux-android34-clang.cmd' : 'aarch64-linux-android34-clang').absolutePath")
    out = out.replace(
        "    def ar = new File(ndkBin, 'llvm-ar.exe').absolutePath",
        "    def ar = new File(ndkBin, isWinHost ? 'llvm-ar.exe' : 'llvm-ar').absolutePath")
    out = out.replace(
        "        def strip = new File(ndkBinDir(), 'llvm-strip.exe')",
        "        def strip = new File(ndkBinDir(), System.getProperty('os.name').toLowerCase().contains('windows') ? 'llvm-strip.exe' : 'llvm-strip')")
    if out != src:
        open(ghostlock, "w", encoding="utf-8").write(out)
        print("  patched (host toolchain):", ghostlock)
        changed += 1

print(f"[patch_yuehong] 修改 {changed} 个构建脚本")
