"""Build offline route index from DataMeet schedules.json (CC0)."""
import json
from collections import defaultdict
from pathlib import Path
import sys

routes = defaultdict(list)
for row in json.loads(Path(sys.argv[1]).read_text(encoding="utf8")):
    routes[row["train_number"]].append(row)

# Published Charminar corrections and sources are recorded in DATA_SOURCES.md.
codes = "HYB SC KZJ WL MABD DKJ KMT BZA TEL CLX OGL KVZ NLR GDR NYP SPE MSB MS TBM".split()
updates = {
    "12760": (codes, "-/18:00 18:20/18:25 20:18/20:20 20:43/20:45 21:34/21:35 21:54/21:55 22:14/22:15 00:00/00:10 00:33/00:35 01:18/01:20 01:58/02:00 02:48/02:50 03:33/03:35 04:18/04:20 04:43/04:45 05:03/05:05 06:33/06:35 06:55/07:00 08:00/-"),
    "12759": (codes[::-1], "-/17:30 18:00/18:05 18:18/18:20 19:48/19:50 20:13/20:15 20:38/20:40 21:13/21:15 21:48/21:50 22:43/22:45 23:28/23:30 00:13/00:15 01:00/01:10 02:39/02:40 03:04/03:05 03:19/03:20 04:18/04:20 04:38/04:40 06:50/06:55 08:10/-"),
}
assets = Path("app/src/main/assets")
names = {f["properties"]["code"]: f["properties"]["name"]
         for f in json.loads((assets / "stations.geojson").read_text(encoding="utf8"))["features"]}
for number, (stations, times) in updates.items():
    routes[number] = []
    for index, (code, timing) in enumerate(zip(stations, times.split(), strict=True)):
        arrival, departure = timing.split("/")
        routes[number].append(dict(id=index, station_code=code, station_name=names[code],
            train_name="Charminar Express", day=1 if index < (7 if number == "12760" else 10) else 2,
            arrival=arrival, departure=departure))

def complete(stops):
    if len(stops) < 2 or stops[0][2] != "-" or stops[-1][3] != "-":
        return False
    previous = -1
    for i, (code, day, arrival, departure, name) in enumerate(stops):
        if not code or not name or (arrival == "-") != (i == 0) or (departure == "-") != (i == len(stops)-1):
            return False
        for time in (arrival, departure):
            if time == "-":
                continue
            h, m = map(int, time.split(":"))
            minutes = int(day) * 1440 + h * 60 + m
            if not (0 <= h < 24 and 0 <= m < 60) or minutes < previous:
                return False
            previous = minutes
    return True

with (assets / "rail.tsv").open("w", encoding="utf8", newline="") as out:
    for number, rows in sorted(routes.items()):
        rows.sort(key=lambda r: r["id"])
        stops = []
        for r in rows:
            a, d = [str(r[k])[:5] if ":" in str(r[k]) else "-" for k in ("arrival", "departure")]
            if a == d == "-":
                continue
            if a == d:
                continue
            stops.append((r["station_code"], str(r["day"]), a, d, r["station_name"]))
        if complete(stops):
            print(number, rows[0]["train_name"], *("|".join(stop) for stop in stops), sep=chr(9), file=out)
