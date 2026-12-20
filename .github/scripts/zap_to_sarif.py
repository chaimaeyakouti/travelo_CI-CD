import json
import re
import sys
from urllib.parse import urlparse

src, dst, name = sys.argv[1], sys.argv[2], sys.argv[3]

SEV = {"3": ("error", "8.0"), "2": ("warning", "5.5"), "1": ("note", "3.0")}


def clean(text):
    return re.sub(r"<[^>]+>", "", text or "").strip()


with open(src, encoding="utf-8") as f:
    data = json.load(f)

rules, results = {}, []
for site in data.get("site", []):
    for alert in site.get("alerts", []):
        risk = str(alert.get("riskcode", "0"))
        if risk not in SEV:
            continue  # alertes purement informatives ignorées
        level, score = SEV[risk]
        rid = "zap-" + str(alert.get("pluginid"))
        title = alert.get("name", rid)
        rules[rid] = {
            "id": rid,
            "name": title,
            "shortDescription": {"text": title},
            "fullDescription": {"text": clean(alert.get("desc"))[:1000] or title},
            "help": {"text": clean(alert.get("solution")) or "Voir le rapport ZAP."},
            "properties": {"security-severity": score, "tags": ["security", "dast"]},
        }
        for inst in alert.get("instances", [])[:20]:
            uri = inst.get("uri", "")
            path = urlparse(uri).path.strip("/") or "root"
            results.append({
                "ruleId": rid,
                "level": level,
                "message": {"text": f"{title} - {inst.get('method', 'GET')} {uri}"},
                "locations": [{
                    "physicalLocation": {
                        "artifactLocation": {"uri": f"dast/{name}/{path}"},
                        "region": {"startLine": 1},
                    }
                }],
            })

sarif = {
    "version": "2.1.0",
    "$schema": "https://json.schemastore.org/sarif-2.1.0.json",
    "runs": [{
        "tool": {"driver": {
            "name": "OWASP ZAP",
            "informationUri": "https://www.zaproxy.org/",
            "rules": list(rules.values()),
        }},
        "results": results,
    }],
}

with open(dst, "w", encoding="utf-8") as f:
    json.dump(sarif, f, indent=2)
print(f"{len(results)} alertes converties vers {dst}")