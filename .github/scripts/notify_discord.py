import json
import os
import re
import sys
import urllib.request

summary_file, label = sys.argv[1], sys.argv[2]

url = os.environ.get("DISCORD_WEBHOOK_URL", "")
if not url:
    print("Pas de webhook Discord disponible : notification ignorée.")
    sys.exit(0)

try:
    with open(summary_file, encoding="utf-8") as f:
        summary = f.read()
except FileNotFoundError:
    print("Pas de résumé à envoyer.")
    sys.exit(0)

match = re.search(r"BLOQUANTES\s*:\s*(\d+)", summary)
blocking = int(match.group(1)) if match else 0
if blocking == 0:
    print("Aucune faille bloquante : pas de notification.")
    sys.exit(0)

start = summary.find("Seuil")
text = (summary[start:] if start >= 0 else summary)[:1400]

repo = os.environ.get("GITHUB_REPOSITORY", "?")
branch = os.environ.get("GITHUB_REF_NAME", "?")
server = os.environ.get("GITHUB_SERVER_URL", "https://github.com")
run_url = f"{server}/{repo}/actions/runs/{os.environ.get('GITHUB_RUN_ID', '')}"

content = (
    f"🚨 **{blocking} faille(s) bloquante(s)** - {label}\n"
    f"Dépôt : {repo} | Branche : {branch}\n"
    f"{run_url}\n```\n{text}\n```"
)

payload = json.dumps({"content": content[:1900]}).encode("utf-8")
# Discord refuse les requêtes sans User-Agent explicite
req = urllib.request.Request(
    url,
    data=payload,
    headers={"Content-Type": "application/json", "User-Agent": "travelo-ci-notifier"},
)
with urllib.request.urlopen(req, timeout=20) as response:
    print("Discord a répondu :", response.status)