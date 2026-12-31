"""Create a local source distribution. Never include device captures, keys, logs or binaries from dist/."""
from zipfile import ZipFile, ZIP_DEFLATED
import stat

from app_id import root, source_dir

files = [
    '.gitignore', 'AndroidManifest.xml', 'README.md', 'CONTRIBUTING.md', 'LICENSE',
    'NOTICE.md', 'build.sh', 'test.sh', 'docs/EDITING.md', 'docs/NAGI.md', 'docs/GUIDE.md',
    'assets/cities.tsv', 'assets/districts.bin', 'assets/warning_types.tsv',
    'res/drawable/icon.xml', 'res/drawable-nodpi/nagi.png',
    'tools/regions.py', 'tools/warning_types.py', 'tools/check_text.py', 'tools/source_archive.py',
    'tools/app_id.py',
]
for pattern in ('res/values/*.xml', f'{source_dir.relative_to(root)}/*.java', 'test/*.java', 'test/fixtures/*.json'):
    files.extend(path.relative_to(root).as_posix() for path in root.glob(pattern) if not path.name.startswith('.'))
for name in files:
    path = root / name
    if path.resolve() != path or not path.is_file() or path.stat().st_nlink != 1:
        raise SystemExit(f'Unexpected or missing path: {name}')

target = root / 'dist/Joyner-source.zip'
target.parent.mkdir(exist_ok=True)
with ZipFile(target, 'w', compression=ZIP_DEFLATED, compresslevel=9) as archive:
    for name in sorted(files):
        archive.write(root / name, 'Joyner/' + name)
with ZipFile(target) as archive:
    if archive.testzip() is not None:
        raise SystemExit('ZIP verification failed')
    for name in ['build.sh', 'test.sh']:
        if not archive.getinfo('Joyner/' + name).external_attr >> 16 & stat.S_IXUSR:
            raise SystemExit('Set executable permissions for ' + name)
print(f'{target.name}: {len(files)} files. Review contents before sharing.')
