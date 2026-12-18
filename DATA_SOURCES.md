# Station data

The bundled stations.geojson comes from DataMeet's Indian Railways dataset.

Source https://github.com/datameet/railways
License CC0 as stated in the upstream README.
Downloaded 2026-12-16.

The app discards records without valid coordinates and deduplicates station/code/coordinate combinations. This validates shape and coordinate ranges, not real-world accuracy. The community dataset can contain old names or inaccurate locations. Users should confirm destinations. A nationwide ground-truth coordinate audit remains release validation work.

The downloaded file contains 8,990 records. A local validation found 8,697 records with nonempty names and finite coordinates in valid ranges. The MYS record is MYSORE JN at latitude 12.318946, longitude 76.646013.
