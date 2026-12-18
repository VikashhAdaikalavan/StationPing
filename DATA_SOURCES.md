# Station data

The bundled stations.geojson comes from DataMeet's Indian Railways dataset.

Source https://github.com/datameet/railways
License CC0 as stated in the upstream README.
Downloaded 2026-12-16.

The app discards records without valid coordinates and deduplicates station/code/coordinate combinations. This validates shape and coordinate ranges, not real-world accuracy. The community dataset can contain old names or inaccurate locations. Users should confirm destinations. A nationwide ground-truth coordinate audit remains release validation work.

The downloaded file contains 8,990 records. A local validation found 8,697 records with nonempty names and finite coordinates in valid ranges. The MYS record is MYSORE JN at latitude 12.318946, longitude 76.646013.

## Travel search

Generate rail.tsv with `python scripts/rail.py schedules.json` from [DataMeet Railways](https://github.com/datameet/railways) (CC0). The December 2026 audit retained 4,932 of 5,187 historical records. The importer removes equal-time points and rejects incomplete endpoints, missing labels and backwards times. This may omit very short stops. They cannot establish current service, operating days, passenger stops or delays. Station codes link the table to local coordinates.

Generate areas.tsv with `python scripts/areas.py IN.zip` from [GeoNames India](https://download.geonames.org/export/dump/IN.zip), [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). The adapted extract retains 71,672 populated place records for Tamil Nadu and Karnataka, using ASCII names, district labels where present and approximate point coordinates. Source names, boundaries and coordinates may be inaccurate. Confirm the district before travel.
The optional [Indian Railways lookup](https://www.indianrail.gov.in/enquiry/SCHEDULE/TrainSchedule.html) opens in the browser for reserved trains. It does not refresh the offline archive.


## Charminar corrections

Checked 18 December 2026. [Railway Board 2026 index](https://rb.indianrailways.gov.in/uploads/directorate/coaching/TAG_2026/TableNumberIndex.pdf) lists Tambaram and Hyderabad for the pair. The offline snapshot uses published stop times for [12760](https://etrain.info/train/Charminar-Exp-12760/schedule) and [12759](https://erail.in/train-enquiry/12759?view_mode=m). Temporary diversions and service changes may differ. Recheck both directions before refreshing the overrides in scripts/rail.py.
