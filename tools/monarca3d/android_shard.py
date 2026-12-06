#!/usr/bin/env python3
"""Select a deterministic disjoint slice and check every actual Android result."""
import os
import re
import sys
from pathlib import Path

ROOT = Path('app/src/androidTest/java/com/huntersystem/app')
PACKAGE = 'com.huntersystem.app'
CLASSES = ('MonarcaDemoOnDeviceTest', 'MonarcaRetiredDemoOnDeviceTest', 'MonarcaFinitePlaybackOnDeviceTest')
METHOD = re.compile(r'^\s*@Test[ \t\r\n]+fun[ \t]+([a-zA-Z_]\w*)[ \t]*\(', re.M)
STATUS = re.compile(r'^INSTRUMENTATION_STATUS: (class|test)=(\S+)$')
CODE = re.compile(r'^INSTRUMENTATION_STATUS_CODE: (-?\d+)$')

def require(ok, explanation):
    if not ok:
        raise SystemExit(explanation)

def collect(expected):
    methods = []
    for c in CLASSES:
        s = (ROOT / (c + '.kt')).read_text()
        names = METHOD.findall(s)
        require(len(names) == len(re.findall(r'(?m)^\s*@Test\b', s)), f'Unsupported @Test declaration in {c}')
        methods.extend(f'{PACKAGE}.{c}#{name}' for name in names)
    require(len(methods) == expected, f'{len(methods)} target tests found; {expected} required')
    require(len(set(methods)) == len(methods), 'Duplicated Android test name')
    return methods

def actual(text):
    ended = []
    fields = {}
    for line in text.splitlines():
        if m := STATUS.fullmatch(line):
            fields[m[1]] = m[2]
        elif m := CODE.fullmatch(line):
            require(m[1] in ('0', '1', '2'), f'Unexpected instrumentation test status: {m[1]}')
            if m[1] == '0':
                require({'class', 'test'} <= fields.keys(), 'Successful result missing class or test')
                ended.append(fields['class'] + '#' + fields['test'])
            fields.clear()
    return ended

if __name__ == '__main__':
    op, expected, count, shard = sys.argv[1:5]
    expected, count, shard = map(int, (expected, count, shard))
    require(1 <= count <= 12 and 0 <= shard < count, 'Invalid shard index/count')
    discovered = collect(expected)
    prefix = os.environ.get('MONARCA_QA_METHOD_PREFIX', '')
    class_filter = os.environ.get('MONARCA_QA_EXACT_CLASS', '')
    if class_filter:
        require(not prefix and re.fullmatch(r'[A-Za-z0-9_.]+', class_filter), 'Invalid exact diagnostic class')
        discovered = [x for x in discovered if x.split('#', 1)[0] == class_filter]
        require(len(discovered) == int(os.environ['MONARCA_QA_FILTERED_EXPECTED']), 'Wrong targeted class size')
    if prefix:
        require(re.fullmatch(r'[A-Za-z0-9_]+', prefix), 'Invalid test prefix')
        discovered = [x for x in discovered if x.split('#', 1)[1].startswith(prefix)]
        require(len(discovered) == int(os.environ['MONARCA_QA_FILTERED_EXPECTED']), 'Wrong targeted selection count')
    groups = [discovered[i::count] for i in range(count)]
    require(sum(map(len, groups)) == len(discovered) and all(groups), 'Invalid shard allocation')
    chosen = groups[shard]
    if op == 'select':
        print(','.join(chosen))
    elif op == 'check':
        text = Path(sys.argv[5]).read_text(errors='replace')
        got = actual(text)
        require(len(got) == len(set(got)) == len(chosen) and set(got) == set(chosen), 'Android result has missing, duplicate or unexpected tests')
        require(re.search(rf'^OK \({len(chosen)} tests?\)$', text, re.M), 'Wrong successful count')
        require(re.search(r'^INSTRUMENTATION_CODE: -1$', text, re.M), 'Instrumentation did not exit successfully')
        print(f'Validated Android shard {shard + 1}/{count}: {len(chosen)} tests')
    else:
        raise SystemExit('Invalid operation')
