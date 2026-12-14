#!/usr/bin/env python3
import datetime
import json
import os
import re
import urllib.request


HEADERS = {"User-Agent": "Mozilla/5.0 (compatible; EurojacpotSync/1.0)"}


def fetch_text(url: str) -> str:
    req = urllib.request.Request(url, headers=HEADERS)
    with urllib.request.urlopen(req, timeout=25) as resp:
        return resp.read().decode("utf-8", errors="ignore")


def parse_eurojackpot_net(html: str, draws: dict) -> None:
    rows = re.findall(r"<tr[^>]*>(.*?)</tr>", html, flags=re.S)
    for row in rows:
        date_m = re.search(r"/es/resultados/(\d{2})-(\d{2})-(\d{4})", row)
        if not date_m:
            continue
        iso_date = f"{date_m.group(3)}-{date_m.group(2)}-{date_m.group(1)}"
        mains = [int(x) for x in re.findall(r'<li class="ball"><span>(\d+)</span></li>', row)]
        euros = [int(x) for x in re.findall(r'<li class="euro"><span>(\d+)</span></li>', row)]
        if len(mains) == 5 and len(euros) == 2 and all(1 <= n <= 50 for n in mains) and all(1 <= n <= 12 for n in euros):
            draws[iso_date] = {
                "date": iso_date,
                "mainNumbers": sorted(mains),
                "euroNumbers": sorted(euros),
            }

    # Also parse card blocks on /es/resultados
    blocks = re.findall(r'<ul class="balls">(.*?)</ul>.*?/es/resultados/(\d{2})-(\d{2})-(\d{4})', html, flags=re.S)
    for ul_html, dd, mm, yyyy in blocks:
        iso_date = f"{yyyy}-{mm}-{dd}"
        mains = [int(x) for x in re.findall(r'<li class="ball"><span>(\d+)</span></li>', ul_html)]
        euros = [int(x) for x in re.findall(r'<li class="euro"><span>(\d+)</span></li>', ul_html)]
        if len(mains) == 5 and len(euros) == 2 and all(1 <= n <= 50 for n in mains) and all(1 <= n <= 12 for n in euros):
            draws[iso_date] = {
                "date": iso_date,
                "mainNumbers": sorted(mains),
                "euroNumbers": sorted(euros),
            }


def parse_juegosonce(html: str, draws: dict) -> None:
    date_m = re.search(r'"startDate"\s*:\s*"(\d{4}-\d{2}-\d{2})', html)
    nums_m = re.search(
        r"Combinaci(?:\\u00F3|ó)n ganadora:\s*(\d{1,2}),(\d{1,2}),(\d{1,2}),(\d{1,2}),(\d{1,2})\s*\+\s*(\d{1,2}),(\d{1,2})",
        html,
    )
    if date_m and nums_m:
        iso_date = date_m.group(1)
        mains = sorted(int(nums_m.group(i)) for i in range(1, 6))
        euros = sorted(int(nums_m.group(i)) for i in range(6, 8))
        if len(set(mains)) == 5 and len(set(euros)) == 2 and all(1 <= n <= 50 for n in mains) and all(1 <= n <= 12 for n in euros):
            draws[iso_date] = {
                "date": iso_date,
                "mainNumbers": mains,
                "euroNumbers": euros,
            }


def main() -> None:
    data_path = os.path.join("data", "draws.json")
    assets_path = os.path.join("app", "src", "main", "assets", "draws.json")
    draws: dict[str, dict] = {}

    if os.path.exists(data_path):
        with open(data_path, "r", encoding="utf-8") as f:
            existing = json.load(f)
            for item in existing.get("draws", []):
                if "date" in item:
                    draws[item["date"]] = item

    current_year = datetime.datetime.now(datetime.timezone.utc).year
    urls = [
        "https://www.euro-jackpot.net/es/resultados",
        f"https://www.euro-jackpot.net/es/archivo-resultados-{current_year}",
        f"https://www.euro-jackpot.net/es/archivo-resultados-{current_year - 1}",
    ]
    for url in urls:
        try:
            parse_eurojackpot_net(fetch_text(url), draws)
        except Exception as exc:
            print(f"Warning fetching {url}: {exc}")

    try:
        parse_juegosonce(fetch_text("https://www.juegosonce.es/resultados-eurojackpot"), draws)
    except Exception as exc:
        print(f"Warning fetching juegosonce: {exc}")

    sorted_draws = sorted(draws.values(), key=lambda d: d["date"], reverse=True)
    payload = {
        "updatedAt": datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
        "count": len(sorted_draws),
        "draws": sorted_draws,
    }

    os.makedirs(os.path.dirname(data_path), exist_ok=True)
    os.makedirs(os.path.dirname(assets_path), exist_ok=True)

    # Only overwrite if draws changed to avoid noisy timestamp-only commits
    old_draws = []
    if os.path.exists(data_path):
        with open(data_path, "r", encoding="utf-8") as f:
            old_draws = json.load(f).get("draws", [])

    if old_draws != sorted_draws:
        content = json.dumps(payload, indent=2, ensure_ascii=False)
        with open(data_path, "w", encoding="utf-8") as f:
            f.write(content)
        with open(assets_path, "w", encoding="utf-8") as f:
            f.write(content)
        print(f"Updated draws.json with {len(sorted_draws)} draws (latest: {sorted_draws[0]['date'] if sorted_draws else 'none'}).")
    else:
        print(f"Already up to date ({len(sorted_draws)} draws).")


if __name__ == "__main__":
    main()
