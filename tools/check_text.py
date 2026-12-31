"""Validate editable Android resources before building. Uses only the Python standard library."""
from pathlib import Path
import re
import xml.etree.ElementTree as ET

root = Path(__file__).resolve().parents[1]
values = root / 'res/values'
counts = dict(pages=6, menu=9, download_steps=3, theme_names=3, theme_notes=3,
              sample_weather=6, sights=48, empty_hints=6)
# Each character is the expected Java String.format type of one positional argument.
formats = dict(app_version='ss', from_cache='s', downloaded='s', degrees='s', station='s',
               temp_range='s', area_station='ss', report_at='s', empty_action='s',
               alert_incomplete='s', alert_as_of='s', alert_saved='s', alert_count='d', alert_missing='s',
               warning_at='ss', analysis_time='s', radar_scale='ds', strikes='dd', strike_window='s',
               current_city='s', registered='s', delete_city='s', example_number='dd', sample_night='s',
               update_failed='s', progress='sd')
seen = set()
for path in sorted(values.glob('*.xml')):
    for item in ET.parse(path).getroot():
        if item.tag not in ('string', 'string-array'):
            continue
        key = item.attrib['name']
        if key in seen:
            raise SystemExit(f'{path.name} {key} が重複しています')
        seen.add(key)
        if item.tag == 'string-array':
            if key in counts and len(item) != counts[key]:
                raise SystemExit(f'{key} は {counts[key]} 項目です')
            if key.startswith('help_') and not 2 <= len(item) <= 11:
                raise SystemExit(f'{key} は見出しと本文1〜10行にしてください')
            if any(not (line.text or '').strip() for line in item):
                raise SystemExit(f'{key} に空欄があります')
            continue
        value = item.text or ''
        if not value.strip():
            raise SystemExit(f'{key} が空欄です')
        expected = sorted(f'%{i}${letter}' for i, letter in enumerate(formats.get(key, ''), 1))
        actual = re.findall(r'%[1-9]\$[sd]', value)
        if expected != sorted(actual) or (expected and '%' in re.sub(r'%%|%[1-9]\$[sd]', '', value)):
            raise SystemExit(f'{key} に必要な置換記号 {expected} を確認してください')
missing = (set(counts) | set(formats)) - seen
if missing:
    raise SystemExit(f'項目がありません {sorted(missing)}')
print(f'XML: {len(seen)} names, lists and placeholders OK')
