import argparse
import json
import sys
from datetime import date

parser = argparse.ArgumentParser()
parser.add_argument("report")
parser.add_argument("--threshold", type=float, default=5.0)
parser.add_argument("--mode", choices=["report", "enforce"], default="report")
parser.add_argument("--allowlist", default="")
parser.add_argument("--include-unfixed", action="store_true")
args = parser.parse_args()

# Si le rapport n'a aucun score CVSS, on se rabat sur le niveau de gravité
FALLBACK = {"CRITICAL": 9.0, "HIGH": 7.0, "MEDIUM": 5.0, "LOW": 2.0}


def score_of(vuln):
    cvss = vuln.get("CVSS") or {}
    v3 = [s.get("V3Score") for s in cvss.values() if s.get("V3Score")]
    v2 = [s.get("V2Score") for s in cvss.values() if s.get("V2Score")]
    if v3:
        return max(v3)
    if v2:
        return max(v2)
    return FALLBACK.get(vuln.get("Severity"), 0.0)


def load_allowlist(path):
    accepted = {}
    if not path:
        return accepted
    try:
        with open(path, encoding="utf-8") as f:
            lines = f.read().splitlines()
    except FileNotFoundError:
        return accepted
    for line in lines:
        line = line.strip()
        if not line or line.startswith("#"):
            continue
        parts = [p.strip() for p in line.split("|")]
        if len(parts) < 3:
            print(f"::warning::Ligne ignorée (format : ID | date | justification) : {line}")
            continue
        accepted[parts[0]] = (parts[1], parts[2])
    return accepted


with open(args.report, encoding="utf-8") as f:
    data = json.load(f)

accepted = load_allowlist(args.allowlist)
today = date.today()

seen = set()
total = above = unfixed = n_accepted = 0
blocking = []

for res in data.get("Results") or []:
    for v in res.get("Vulnerabilities") or []:
        key = (v.get("VulnerabilityID"), v.get("PkgName"), v.get("InstalledVersion"))
        if key in seen:
            continue
        seen.add(key)
        total += 1

        score = score_of(v)
        if score <= args.threshold:
            continue
        above += 1

        if not v.get("FixedVersion") and not args.include_unfixed:
            unfixed += 1
            continue

        entry = accepted.get(v.get("VulnerabilityID"))
        if entry:
            try:
                expired = date.fromisoformat(entry[0]) < today
            except ValueError:
                expired = True
            if not expired:
                n_accepted += 1
                continue
            print(f"::warning::Acceptation expirée pour {v.get('VulnerabilityID')} ({entry[0]})")

        blocking.append((
            score, v.get("VulnerabilityID"), v.get("PkgName"),
            v.get("InstalledVersion"), v.get("FixedVersion"), res.get("Target", ""),
        ))

blocking.sort(reverse=True)

print(f"Seuil : CVSS > {args.threshold}  |  mode : {args.mode}")
print(f"  vulnérabilités uniques analysées : {total}")
print(f"  au-dessus du seuil               : {above}")
print(f"    sans correctif disponible      : {unfixed}  (non bloquantes, à surveiller)")
print(f"    risque accepté (encore valide) : {n_accepted}")
print(f"  BLOQUANTES                       : {len(blocking)}")
for score, vid, pkg, inst, fix, target in blocking[:40]:
    print(f"  {score:>4}  {vid:<22} {pkg} {inst} -> {fix}   [{target}]")
if len(blocking) > 40:
    print(f"  ... et {len(blocking) - 40} autres")

if blocking and args.mode == "enforce":
    print("ÉCHEC : le seuil est dépassé, le pipeline est arrêté.")
    sys.exit(1)