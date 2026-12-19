#!/usr/bin/env python3
"""Read-only audit of the active Java reward-pool metadata against the update workbook."""

import collections
import json
import pathlib
import re
import sys

import openpyxl


ROOT = pathlib.Path(__file__).resolve().parents[1]
WORKBOOK = pathlib.Path(sys.argv[1]) if len(sys.argv) > 1 else (
    ROOT / "updates" / "outputs" / "牧师卡牌设计_最终版_原表未改.xlsx"
)

source = (ROOT / "src/main/java/priestprototype/cards/V02CardSpec.java").read_text(encoding="utf-8")
pattern = re.compile(
    r'(\w+)\("([^"]+)",(\d+),T\.(\w+),R\.(\w+),G\.\w+(?:,(false))?\)'
)
specs = pattern.findall(source)
active = [spec for spec in specs if spec[5] != "false"]

strings = json.loads(
    (ROOT / "src/main/resources/priestprototype/localization/zhs/CardStrings.json").read_text(encoding="utf-8")
)
rarities = {"COMMON": "普通", "UNCOMMON": "罕见", "RARE": "稀有"}
types = {"ATTACK": "攻击", "SKILL": "技能", "POWER": "能力"}
implemented = [
    (strings["${modID}:" + spec[1]]["NAME"], rarities[spec[4]], types[spec[3]], int(spec[2]))
    for spec in active
]

sheet = openpyxl.load_workbook(WORKBOOK, read_only=True, data_only=True)["卡牌总表"]
expected = [
    (row[1], row[2], row[3], int(row[4]))
    for row in sheet.iter_rows(min_row=2, max_row=72, values_only=True)
]

print("active/spec rows: {}/{}".format(len(implemented), len(expected)))
metadata_match = collections.Counter(implemented) == collections.Counter(expected)
print("exact metadata match: {}".format(metadata_match))
print("enum order matches workbook: {} (order does not affect rewards)".format(implemented == expected))
if implemented != expected:
    for index, (actual, wanted) in enumerate(zip(implemented, expected), start=1):
        if actual != wanted:
            print("first order mismatch at {}: code={} workbook={}".format(index, actual, wanted))
            break
print("only in code: {}".format(sorted(set(implemented) - set(expected))))
print("only in workbook: {}".format(sorted(set(expected) - set(implemented))))
print("rarity distribution: {}".format(dict(collections.Counter(card[1] for card in implemented))))
print("type distribution: {}".format(dict(collections.Counter(card[2] for card in implemented))))
print("cost distribution: {}".format(dict(collections.Counter(card[3] for card in implemented))))

if not metadata_match:
    raise SystemExit(1)
