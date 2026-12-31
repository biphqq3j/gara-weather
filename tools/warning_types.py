"""Build the per-office bulletin baseline from JMA's nationwide warning snapshot.

A bulletin type may first appear later in a season. New types are always parsed.
Only type identifiers are stored here, never the alerts themselves.
"""
from collections import defaultdict
from pathlib import Path
import json

root = Path(__file__).resolve().parents[1]
assets = root / "assets"
rows = [row.split("\t") for row in (assets / "cities.tsv").read_text().splitlines()]
office = {row[0]:row[4] for row in rows}
cities = defaultdict(set)
types = defaultdict(set)
for code, region in office.items():
    cities[region].add(code)
source = root / "build/samples/warning_data_r8_map.json"
for bulletin in json.loads(source.read_text()):
    items = bulletin["warning"]["class20Items"]
    region = office[items[0]["areaCode"]]
    assert {c["areaCode"] for c in items if c["kinds"]} == cities[region], region
    types[region].add(bulletin["dataTypeCode"])
assert types.keys() == cities.keys()
with (assets / "warning_types.tsv").open("w") as out:
    for region, codes in sorted(types.items()):
        assert {"VPWW58", "VPWW61"} <= codes
        print(region, ",".join(sorted(codes)), sep="\t", file=out)
print(len(types), "offices,", len(office), "areas")
