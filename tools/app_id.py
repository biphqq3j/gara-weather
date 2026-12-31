"""Use the manifest package for Java, generated resources, tests and source archives."""
from pathlib import Path
import re
import xml.etree.ElementTree as ET


root = Path(__file__).resolve().parents[1]
app_id = ET.parse(root / 'AndroidManifest.xml').getroot().get('package', '')
if not re.fullmatch(r'[a-zA-Z][a-zA-Z0-9_]*(?:\.[a-zA-Z][a-zA-Z0-9_]*)+', app_id):
    raise SystemExit('Invalid package in AndroidManifest.xml')

source_dir = root / 'src' / app_id.replace('.', '/')
if not (source_dir / 'Main.java').is_file():
    raise SystemExit(f'Missing {source_dir}/Main.java')

if __name__ == '__main__':
    print(app_id)
