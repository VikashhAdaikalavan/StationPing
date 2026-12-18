"""Convert GeoNames IN.zip (CC BY 4.0) to a southern India area index."""
import zipfile, sys
states = {"25": "Tamil Nadu", "19": "Karnataka"}
districts, places = {}, []
for line in zipfile.ZipFile(sys.argv[1]).open("IN.txt"):
    r = line.decode().split("\t")
    if r[10] not in states:
        continue
    key = (r[10], r[11])
    if r[7] == "ADM2":
        districts[key] = r[2]
    if r[6] == "P" and r[7] not in ("PPLH","PPLQ","PPLW"):
        places.append((int(r[14]), r[2], key, r[4], r[5]))
with open("app/src/main/assets/areas.tsv","w",encoding="utf8") as out:
    for _, name, key, lat, lon in sorted(places, reverse=True):
        region = ", ".join(filter(None, (districts.get(key), states[key[0]])))
        print(name, region, lat, lon, sep="\t", file=out)
print(len(places))
