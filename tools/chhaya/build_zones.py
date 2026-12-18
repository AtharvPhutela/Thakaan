"""Build the pedestrian zones for the speed coach from OpenStreetMap.

Run:  python -I tools/chhaya/build_zones.py            (from the repo root)
Reads assets/osm/zones.osm and writes assets/chhaya/zones.json and app/src/main/assets/chhaya/zones.json.

assets/osm/zones.osm is an Overpass API extract (data (c) OpenStreetMap contributors, ODbL) of the demo area, fetched with:

  [out:xml][timeout:90];
  ( node["amenity"~"^(school|college|kindergarten|university)$"](S,W,N,E);
    way["amenity"~"^(school|college|kindergarten|university)$"](S,W,N,E);
    node["highway"="crossing"](S,W,N,E);
    node["highway"="bus_stop"](S,W,N,E);
    node["public_transport"="platform"]["bus"="yes"](S,W,N,E);
    node["amenity"="marketplace"](S,W,N,E);
    way["amenity"="marketplace"](S,W,N,E);
    way["highway"="pedestrian"](S,W,N,E); );
  out body; >; out skel qt;

with S,W,N,E = 12.958,77.583,12.992,77.617 (the graph's bbox plus its margin).

Zone schema: {"t": kind, "lat", "lon", "r": radius in metres, "name"}; kind in school|crossing|bus_stop|market.
- school: schools and kindergartens (not colleges: the zone is about children): within 60 m of the grounds' edge (the
  boundary sampled every 40 m), or 100 m round a school mapped as a point.
  The app applies school zones on school days at school-run times only.
- crossing: marked, zebra or signalled pedestrian crossings, radius 25 m.
- bus_stop: bus stops and platforms, merged within 25 m, radius 35 m.
- market: marketplaces and pedestrian streets (sampled every 40 m), radius = extent + 30 m or 30 m.
"""
import json
import math
import os
import sys
import xml.etree.ElementTree as ET

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
SRC = os.path.join(ROOT, "assets", "osm", "zones.osm")
OUTS = [os.path.join(ROOT, "assets", "chhaya", "zones.json"), os.path.join(ROOT, "app", "src", "main", "assets", "chhaya", "zones.json")]
BBOX = (12.960, 77.585, 12.990, 77.615)
MARGIN = 0.002


def hav(a, b):
    r = 6371000.0
    p1, p2 = math.radians(a[0]), math.radians(b[0])
    h = math.sin((p2 - p1) / 2) ** 2 + math.cos(p1) * math.cos(p2) * math.sin(math.radians(b[1] - a[1]) / 2) ** 2
    return 2 * r * math.asin(math.sqrt(h))


def inside(lat, lon):
    return BBOX[0] - MARGIN <= lat <= BBOX[2] + MARGIN and BBOX[1] - MARGIN <= lon <= BBOX[3] + MARGIN


def crossing_counts(t):
    """Marked, zebra or signalled crossings: places where people are expected to step out."""
    if t.get("crossing") in ("marked", "zebra", "traffic_signals", "uncontrolled"):
        return t.get("crossing:markings") != "no"
    return t.get("crossing:markings") in ("zebra", "yes", "lines", "surface")


def main():
    root = ET.parse(SRC).getroot()
    nodes, tagged_nodes, ways = {}, [], []
    for el in root:
        tags = {x.get("k"): x.get("v") for x in el.findall("tag")}
        if el.tag == "node":
            p = (float(el.get("lat")), float(el.get("lon")))
            nodes[el.get("id")] = p
            if tags:
                tagged_nodes.append((p, tags))
        elif el.tag == "way":
            ways.append(([nd.get("ref") for nd in el.findall("nd")], tags))

    zones = []

    def add(kind, p, r, name=""):
        if inside(*p):
            zones.append({"t": kind, "lat": round(p[0], 6), "lon": round(p[1], 6), "r": round(r), "name": name})

    def centre_extent(pts):
        c = (sum(p[0] for p in pts) / len(pts), sum(p[1] for p in pts) / len(pts))
        return c, max(hav(c, p) for p in pts)

    stops = []
    for p, t in tagged_nodes:
        a = t.get("amenity")
        if a in ("school", "kindergarten"):
            add("school", p, 100, t.get("name", ""))  # a point school: assume 40 m of grounds
        elif t.get("highway") == "crossing" and crossing_counts(t):
            add("crossing", p, 25)
        elif t.get("highway") == "bus_stop" or (t.get("public_transport") == "platform" and t.get("bus") == "yes"):
            if all(hav(p, q) > 25 for q in stops):
                stops.append(p)
                add("bus_stop", p, 35, t.get("name", ""))
        elif a == "marketplace":
            add("market", p, 70, t.get("name", ""))  # a point market: assume 40 m of stalls

    for refs, t in ways:
        pts = [nodes[r] for r in refs if r in nodes]
        if not pts:
            continue
        a = t.get("amenity")
        if a in ("school", "kindergarten"):
            # within 60 m of the grounds' edge: the boundary sampled every 40 m, so a big campus does not cover roads far from it
            for i in range(len(pts) - 1):
                n = max(1, int(hav(pts[i], pts[i + 1]) / 40))
                for k in range(n):
                    f = k / n
                    add("school", (pts[i][0] + (pts[i + 1][0] - pts[i][0]) * f, pts[i][1] + (pts[i + 1][1] - pts[i][1]) * f), 60, t.get("name", ""))
        elif a == "marketplace":
            c, ext = centre_extent(pts)
            add("market", c, ext + 30, t.get("name", ""))
        elif t.get("highway") == "pedestrian":
            for i in range(len(pts) - 1):
                n = max(1, int(hav(pts[i], pts[i + 1]) / 40))
                for k in range(n + 1):
                    f = k / n
                    add("market", (pts[i][0] + (pts[i + 1][0] - pts[i][0]) * f, pts[i][1] + (pts[i + 1][1] - pts[i][1]) * f), 30, t.get("name", ""))

    out = {"attribution": "© OpenStreetMap contributors (ODbL)", "zones": zones}
    for path in OUTS:
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "w", encoding="utf8") as f:
            json.dump(out, f, separators=(",", ":"), ensure_ascii=False)
    kinds = {}
    for z in zones:
        kinds[z["t"]] = kinds.get(z["t"], 0) + 1
    print("zones:", kinds, file=sys.stderr)


if __name__ == "__main__":
    main()
