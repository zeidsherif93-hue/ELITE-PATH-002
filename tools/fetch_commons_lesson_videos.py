#!/usr/bin/env python3
"""Discover and bundle additional distinct, redistributable lesson videos from Wikimedia Commons."""
from concurrent.futures import ThreadPoolExecutor, as_completed
from html import unescape
from pathlib import Path
import json, re, subprocess, sys, time, threading, urllib.parse, urllib.request, urllib.error

ROOT = Path(__file__).resolve().parents[1]
MANIFEST = ROOT / "docs" / "VIDEO_ASSET_MANIFEST.md"
ASSETS = ROOT / "app" / "src" / "main" / "assets" / "videos"
ATTRIBUTION = ROOT / "docs" / "VIDEO_ATTRIBUTION_AUTO.md"
API = "https://commons.wikimedia.org/w/api.php"
UA = "ELITE-PATH-Android-VideoIndexer/1.0"
MAX_SOURCE_BYTES = 80 * 1024 * 1024
MAX_DURATION_SECONDS = 120
SEARCH_LOCK = threading.Lock()
LAST_SEARCH_AT = 0.0

TERMS = {
 "sprint_speed":"football sprint speed running","acceleration":"football sprint acceleration",
 "reaction_speed":"football goalkeeper reaction time","sprint_mechanics":"sprint running mechanics",
 "first_step_acceleration":"sprint start acceleration","speed_braking":"running deceleration braking",
 "aerobic_endurance":"running aerobic endurance","interval_endurance":"football soccer beep test endurance",
 "active_recovery":"active recovery running","graded_aerobic":"aerobic running endurance exercise",
 "ball_interval":"football interval training","cooldown_breathing":"cool down breathing exercise",
 "thigh_strength":"bodyweight squat exercise","calf_ankle":"calf raise ankle exercise",
 "hip_strength":"bodyweight hip strengthening exercise","core_stability":"core stability plank exercise",
 "upper_body":"bodyweight push up exercise","single_leg_strength":"single leg squat exercise",
 "bodyweight_squat":"bodyweight squat demonstration","forward_lunge":"forward lunge exercise",
 "calf_raise":"calf raise exercise","glute_bridge":"glute bridge exercise",
 "change_direction":"football agility change direction","lateral_movement":"lateral shuffle exercise",
 "deceleration":"running deceleration technique","dynamic_balance":"single leg dynamic balance exercise",
 "joint_stability":"knee stability exercise","single_leg_balance":"single leg balance exercise",
 "landing_balance":"jump landing balance","jumping":"jumping technique exercise",
 "landing_control":"safe landing mechanics","low_level_hops":"low hops exercise",
 "hip_mobility":"hip mobility exercise","ankle_mobility":"ankle mobility exercise",
 "dynamic_mobility":"dynamic warm up mobility","thoracic_mobility":"thoracic mobility exercise",
 "hamstring_mobility":"hamstring stretch exercise","foot_coordination":"footwork coordination exercise",
 "visual_motor":"football goalkeeper reaction drill","rhythm_steps":"agility ladder footwork",
 "ball_foot_coordination":"football footwork ball control","knee_control":"knee control exercise",
 "hamstring_support":"hamstring strengthening exercise","pelvic_stability":"pelvic stability exercise",
 "trunk_control":"trunk core stability exercise","posterior_chain_support":"posterior chain exercise",
 "warmup":"football warm up drills","cooldown":"cool down stretching exercise",
 "running_mechanics":"running technique sprint","football_stability":"football balance exercise",
 "ball_control":"football ball control","first_touch":"soccer first touch receiving ball",
 "two_foot_reception":"football receiving both feet","turns":"football turning with ball",
 "receiving_pressure":"football receiving under pressure","open_body_receive":"football open body receiving",
 "shielding":"football shielding ball","weak_foot":"football weak foot control",
 "double_touch":"football double touch dribble","step_over":"football step over dribble",
 "body_feint":"football body feint dribble","elastico":"football elastico dribble",
 "close_dribbling":"football close control dribbling","change_of_pace":"football change of pace dribble",
 "attacking_1v1":"football attacking one versus one dribbling","escape_pressure":"football escape pressure dribbling",
 "short_passing":"football short passing drill","long_passing":"football long passing",
 "one_touch":"football one touch passing","through_ball":"football through ball passing",
 "pressure_passing":"football passing under pressure","scanning":"football scanning awareness",
 "switch_play":"football switch play","diagonal_pass":"football diagonal pass",
 "vertical_pass":"football vertical passing","crossing":"football crossing drill",
 "early_cross":"football early crossing","overlap":"football overlap fullback",
 "underlap":"football underlap fullback","cutback_cross":"football cutback cross",
 "finishing_accuracy":"football soccer shooting practice target","shot_power":"soccer player kicking football ball striking",
 "finishing_angles":"football finishing goal scoring","one_touch_shot":"soccer one touch finish goal",
 "weak_foot_shot":"football weak foot shooting","headed_finish":"football header finishing",
 "rebound_finish":"football rebound finishing","set_pieces":"football corner free kick set piece",
 "defending_1v1":"football defending one versus one","interceptions":"football interception defending",
 "defensive_positioning":"soccer defensive positioning drill","pressing":"football pressing drill",
 "defensive_transition":"football defensive transition","tackling_control":"football tackling technique",
 "man_marking":"football man marking","tracking_runs":"football tracking runs defending",
 "counter_press":"football counter pressing","center_back":"football center back defending",
 "fullback":"football fullback defending","number_six":"football defensive midfielder",
 "number_eight":"football central midfielder","number_ten":"football attacking midfielder",
 "wingers":"football winger movement","striker":"football striker movement finishing",
 "goalkeeper":"football goalkeeper training","low_saves":"football goalkeeper low saves",
 "high_saves":"football goalkeeper high saves","claim_crosses":"goalkeeper claiming crosses",
 "keeper_distribution":"goalkeeper distribution football","aerial_timing":"football aerial duel timing",
 "aerial_control":"football aerial ball control","build_up":"football team passing build up play",
 "attacking_transition":"football attacking transition counter attack",
 "off_ball_movement":"football player off ball movement","team_shape":"football team shape tactics",
 "communication":"football team communication"
}

def clean(value):
    value = re.sub(r"<[^>]+>", " ", unescape(str(value or "")))
    return re.sub(r"\s+", " ", value).strip()

def metadata(info, key):
    return clean((info.get("extmetadata") or {}).get(key, {}).get("value", ""))

def allowed(license_name):
    lic = (license_name or "").lower()
    if any(x in lic for x in ("noncommercial","non-commercial","no derivatives","cc by-nd","cc by-nc")):
        return False
    return any(x in lic for x in ("cc by","cc0","public domain","gnu free documentation license","gfdl"))

def search(terms):
    params = {"action":"query","generator":"search","gsrsearch":"filetype:video "+terms,
              "gsrnamespace":"6","gsrlimit":"30","prop":"imageinfo",
              "iiprop":"url|size|mime|extmetadata","format":"json","formatversion":"2"}
    req = urllib.request.Request(API+"?"+urllib.parse.urlencode(params), headers={"User-Agent":UA})
    payload = None
    for attempt in range(4):
        try:
            global LAST_SEARCH_AT
            with SEARCH_LOCK:
                wait = max(0.0, 3.2 - (time.monotonic() - LAST_SEARCH_AT))
                if wait:
                    time.sleep(wait)
                LAST_SEARCH_AT = time.monotonic()
            with urllib.request.urlopen(req, timeout=15) as response:
                payload = json.loads(response.read().decode("utf-8"))
            break
        except urllib.error.HTTPError as exc:
            if exc.code not in (429, 503) or attempt == 3:
                raise
            time.sleep(8 * (attempt + 1))
    if payload is None:
        return []
    found=[]
    for page in payload.get("query",{}).get("pages",[]):
        infos=page.get("imageinfo") or []
        if not infos: continue
        info=infos[0]
        mime=(info.get("mime") or "").lower()
        if not (mime.startswith("video/") or mime=="application/ogg"): continue
        size=int(info.get("size") or 0)
        if size>MAX_SOURCE_BYTES: continue
        lic=metadata(info,"LicenseShortName")
        if not allowed(lic) or not info.get("url"): continue
        title=page.get("title","").removeprefix("File:")
        page_url="https://commons.wikimedia.org/wiki/"+urllib.parse.quote("File:"+title.replace(" ","_"),safe=":/()'!,-_.")
        found.append({"title":title,"url":info["url"],"page":page_url,"size":size,
                      "description":metadata(info,"ImageDescription"),
                      "artist":metadata(info,"Artist") or "Creator not listed",
                      "license":lic,"license_url":metadata(info,"LicenseUrl") or page_url})
    return found


def archive_allowed(url):
    value = (url or "").lower()
    if any(x in value for x in ("by-nc", "by-nd", "noncommercial", "no-derivatives")):
        return False
    return (
        "creativecommons.org/licenses/by/" in value
        or "creativecommons.org/licenses/by-sa/" in value
        or "creativecommons.org/publicdomain/zero/" in value
        or "creativecommons.org/publicdomain/mark/" in value
        or "creativecommons.org/licenses/publicdomain/" in value
    )

def archive_search(terms):
    """Search Internet Archive once per broad subject and inspect actual item licenses."""
    params = {
        "q": "mediatype:movies AND (" + terms + ") AND "
             "(licenseurl:http*by* OR licenseurl:http*zero* OR licenseurl:http*publicdomain*)",
        "fl[]": ["identifier", "title", "description", "licenseurl", "subject"],
        "rows": "8",
        "output": "json",
        "page": "1",
    }
    req = urllib.request.Request(
        "https://archive.org/advancedsearch.php?" + urllib.parse.urlencode(params, doseq=True),
        headers={"User-Agent": UA},
    )
    try:
        with urllib.request.urlopen(req, timeout=40) as response:
            docs = json.loads(response.read().decode("utf-8")).get("response", {}).get("docs", [])
    except Exception as exc:
        print("ARCHIVE SEARCH WARNING:", exc, flush=True)
        return []
    results = []
    for doc in docs:
        identifier = doc.get("identifier", "")
        indexed_license = doc.get("licenseurl", "")
        if not identifier or not archive_allowed(indexed_license):
            continue
        try:
            req = urllib.request.Request(
                "https://archive.org/metadata/" + urllib.parse.quote(identifier),
                headers={"User-Agent": UA},
            )
            with urllib.request.urlopen(req, timeout=35) as response:
                meta = json.loads(response.read().decode("utf-8"))
            md = meta.get("metadata", {})
            actual_license = md.get("licenseurl") or indexed_license
            if not archive_allowed(actual_license):
                continue
            files = md.get("files") or meta.get("files") or []
            video_files = []
            for item in files:
                name = item.get("name", "")
                fmt = (item.get("format") or "").lower()
                size = int(item.get("size") or 0)
                if (name.lower().endswith(".mp4") or "mpeg4" in fmt) and 1024 < size <= MAX_SOURCE_BYTES:
                    if not name.startswith(("_", "__")) and "thumb" not in name.lower():
                        video_files.append(item)
            if not video_files:
                continue
            video_files.sort(key=lambda x: (int(x.get("size") or 0) > 45*1024*1024,
                                             int(x.get("size") or 0)))
            chosen = video_files[0]
            filename = chosen["name"]
            url = "https://archive.org/download/" + urllib.parse.quote(identifier, safe="") + "/" + urllib.parse.quote(filename, safe="")
            title = clean(md.get("title") or doc.get("title") or identifier)
            description = clean(md.get("description") or doc.get("description") or "")
            subjects = doc.get("subject") or md.get("subject") or []
            if isinstance(subjects, str):
                subjects = [subjects]
            description += " " + clean(" ".join(str(x) for x in subjects))
            results.append({
                "title": title + " [" + identifier + "]",
                "url": url,
                "page": "https://archive.org/details/" + identifier,
                "size": int(chosen.get("size") or 0),
                "description": description,
                "artist": clean(md.get("creator") or "Creator not listed"),
                "license": actual_license,
                "license_url": actual_license,
            })
        except Exception as exc:
            print("ARCHIVE ITEM SKIP:", identifier, exc, flush=True)
    print(f"ARCHIVE {terms}: {len(results)} redistributable MP4 candidates", flush=True)
    return results

DOWNLOAD_LOCK = threading.Lock()
LAST_DOWNLOAD_AT = 0.0

def download(url,path):
    """Fetch one licensed source politely, retrying transient Wikimedia throttling."""
    global LAST_DOWNLOAD_AT
    last_error = None
    for attempt in range(4):
        try:
            with DOWNLOAD_LOCK:
                wait = max(0.0, 5.0 - (time.monotonic() - LAST_DOWNLOAD_AT))
                if wait:
                    time.sleep(wait)
                LAST_DOWNLOAD_AT = time.monotonic()
            req=urllib.request.Request(url,headers={"User-Agent":UA})
            total=0
            with urllib.request.urlopen(req,timeout=90) as response, open(path,"wb") as out:
                while True:
                    block=response.read(1024*1024)
                    if not block: break
                    total+=len(block)
                    if total>MAX_SOURCE_BYTES: raise ValueError("source too large")
                    out.write(block)
            return
        except urllib.error.HTTPError as exc:
            last_error = exc
            path.unlink(missing_ok=True)
            if exc.code not in (429, 500, 502, 503, 504) or attempt == 3:
                raise
            retry_after = exc.headers.get("Retry-After")
            try:
                delay = min(90, max(20, int(retry_after))) if retry_after else (20, 40, 70)[attempt]
            except ValueError:
                delay = (20, 40, 70)[attempt]
            print(f"DOWNLOAD THROTTLED ({exc.code}); retrying in {delay}s", flush=True)
            time.sleep(delay)
        except Exception as exc:
            last_error = exc
            path.unlink(missing_ok=True)
            if attempt == 3:
                raise
            time.sleep((8, 16, 24)[attempt])
    raise last_error

def duration(path):
    r=subprocess.run(["ffprobe","-v","error","-show_entries","format=duration",
        "-of","default=noprint_wrappers=1:nokey=1",str(path)],capture_output=True,text=True,check=True)
    return float(r.stdout.strip())

def rows():
    rx=re.compile(r"^\|\s*\d+\s*\|\s*([^|]+)\|\s*([^|]+)\|\s*([^|]+)\|\s*`videos/([^`]+)\.mp4`\s*\|$")
    out=[]
    for line in MANIFEST.read_text(encoding="utf-8").splitlines():
        m=rx.match(line)
        if m: out.append({"module":m.group(1).strip(),"category":m.group(2).strip(),
                          "lesson":m.group(3).strip(),"key":m.group(4).strip()})
    return out

def main():
    ASSETS.mkdir(parents=True,exist_ok=True)
    lessons=rows()
    missing=[r for r in lessons if not (ASSETS/(r["key"]+".mp4")).exists()]
    used=set()
    for attribution_file in (ROOT/"docs"/"VIDEO_ATTRIBUTION.md", ATTRIBUTION):
        if attribution_file.exists():
            for line in attribution_file.read_text(encoding="utf-8").splitlines():
                if line.startswith("- Original title:") or line.startswith("- Source file:"):
                    used.add(line.split(":",1)[1].strip().lower())
    print(f"Searching Commons for {len(missing)} missing lesson videos.")
    # Build reusable discovery pools once instead of querying the archive 97 times.
    # Commons search remains lesson-specific; the shared pools widen recall without
    # relaxing the per-lesson relevance checks or reusing a source file.
    broad_commons = []
    for broad_query in ("football training", "soccer skills", "football match", "exercise demonstration"):
        try:
            broad_commons.extend(search(broad_query))
        except Exception as exc:
            print("BROAD COMMONS SEARCH WARNING:", broad_query, exc, flush=True)
    broad_archive = []
    for broad_query in ("football OR soccer OR sports", "exercise OR fitness OR running"):
        broad_archive.extend(archive_search(broad_query))
    archive_seen = set()
    broad_archive = [x for x in broad_archive if not (x["title"].lower() in archive_seen or archive_seen.add(x["title"].lower()))]
    broad_pool = broad_commons + broad_archive

    def run_one(row):
        terms=TERMS.get(row["key"],row["key"].replace("_"," "))
        return row,search(terms) + broad_pool
    found={}
    with ThreadPoolExecutor(max_workers=4) as executor:
        futures=[executor.submit(run_one,row) for row in missing]
        for index, future in enumerate(as_completed(futures), 1):
            print(f"SEARCHED {index}/{len(futures)} lesson queries", flush=True)
            try:
                row,candidates=future.result()
                found[row["key"]]=candidates
            except Exception as exc:
                print("SEARCH WARNING:",exc,file=sys.stderr)
    auto=ATTRIBUTION.read_text(encoding="utf-8") if ATTRIBUTION.exists() else "# Additional Wikimedia Commons video attributions\n"
    added=0
    source_temp=ROOT/".commons_video_source"
    for row in missing:
        key=row["key"]
        target=ASSETS/(key+".mp4")
        candidates=found.get(key,[])
        terms=TERMS.get(key,key.replace("_"," ")).lower().split()
        specific_terms=[t for t in terms if t not in {"football","soccer","exercise","training","drill","video"}]
        def relevance(candidate):
            title=candidate["title"].lower()
            description=candidate["description"].lower()
            combined=title+" "+description
            # Reject unrelated scientific, military, weapon, or other non-sport material.
            excluded=("military","soldier","infantry","gunnery","navy","saturn","eclipse",
                      "pendulum","whisker","research article","quarterly report","spacecraft","pone.","satellite-cell","myogenic","scientific","journal article")
            if any(word in combined for word in excluded):
                return 0
            if row["module"] == "المهارات الكروية" and not any(
                word in combined for word in ("football","soccer","goalkeeper","goal scoring")
            ):
                return 0
            hits=sum(3 for t in specific_terms if t in title) + sum(
                1 for t in specific_terms if t in description
            )
            if row["module"] == "التمارين البدنية":
                movement_terms=("sprint","run","runner","endurance","lunge","squat","calf",
                                "hip","mobility","balance","jump","hop","stretch","warm",
                                "cooldown","push up","plank","agility","shuffle","dead bug")
                if not any(term in title for term in movement_terms):
                    return 0
            return hits
        candidates.sort(key=relevance,reverse=True)
        print(f"CANDIDATES {key}: {sum(1 for item in candidates if relevance(item) >= 1)} relevant metadata matches", flush=True)
        attempted = 0
        for candidate in candidates:
            if relevance(candidate) < 1:
                continue
            if candidate["title"].lower() in used: continue
            if attempted >= 2:
                print("CANDIDATE LIMIT", key, "using original visual fallback if needed", flush=True)
                break
            attempted += 1
            try:
                print("TRY",key,candidate["title"])
                download(candidate["url"],source_temp)
                seconds=duration(source_temp)
                if seconds<1 or seconds>MAX_DURATION_SECONDS: raise ValueError(f"duration {seconds:.1f}s out of range")
                subprocess.run(["ffmpeg","-y","-i",str(source_temp),"-t",str(min(seconds,90)),
                    "-vf","scale=-2:480","-c:v","libx264","-preset","veryfast","-crf","28",
                    "-pix_fmt","yuv420p","-an","-movflags","+faststart",str(target)],
                    check=True,stdout=subprocess.DEVNULL,stderr=subprocess.PIPE)
                if target.stat().st_size<1024: raise ValueError("converted video too small")
                used.add(candidate["title"].lower())
                auto+=(f"\n## videos/{key}.mp4\n\n- Lesson: {row['lesson']}\n"
                       f"- Source file: {candidate['title']}\n- Creator: {candidate['artist']}\n"
                       f"- Source: {candidate['page']}\n- License: {candidate['license']}\n"
                       f"- License URL: {candidate['license_url']}\n"
                       "- Changes: transcoded to H.264 MP4, resized to 480p, trimmed to at most 90 seconds, audio removed.\n")
                added+=1
                print("ADDED",key,candidate["title"])
                break
            except Exception as exc:
                target.unlink(missing_ok=True)
                print("SKIP",candidate["title"],exc,file=sys.stderr)
            finally:
                source_temp.unlink(missing_ok=True)
    if added: ATTRIBUTION.write_text(auto,encoding="utf-8")
    present=sum(1 for r in lessons if (ASSETS/(r["key"]+".mp4")).is_file())
    print(f"Commons additions: {added}; bundled lesson MP4s: {present}/{len(lessons)}")

if __name__=="__main__":
    main()
