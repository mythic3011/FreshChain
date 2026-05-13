#!/usr/bin/env python3
import re
from pathlib import Path
import subprocess

ROOT = Path(__file__).resolve().parent.parent
PATCH = ROOT / 'webapp-refactor.patch'
FIXED = ROOT / 'webapp-refactor.fixed.patch'

text = PATCH.read_text(encoding='utf-8')
# Ensure file-separators start on new lines: insert a newline before any '--- ' that directly follows non-newline
text = re.sub(r"([^\n])\n?--- ", r"\1\n\n--- ", text)
# Also fix occurrences of '}\n---' -> '}\n\n---'
text = text.replace('}\n--- ', '}\n\n--- ')
# Trim excessive spaces on lines with only whitespace
text = re.sub(r"^[ \t]+$", "", text, flags=re.M)
FIXED.write_text(text, encoding='utf-8')
print('Fixed patch written to', FIXED)

# Try to apply the fixed patch with whitespace fix and create rejects if necessary
apply_cmd = ['git', 'apply', '--reject', '--whitespace=fix', str(FIXED)]
proc = subprocess.run(apply_cmd, cwd=str(ROOT))
print('git apply exit code:', proc.returncode)

# list generated .rej files
for p in ROOT.glob('**/*.rej'):
    print('REJ:', p.relative_to(ROOT))

# show git status porcelain
subp = subprocess.run(['git','status','--porcelain','--untracked-files=all'], cwd=str(ROOT), capture_output=True, text=True)
print(subp.stdout)
