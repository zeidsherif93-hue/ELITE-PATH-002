#!/usr/bin/env bash
set -euo pipefail

OUT="app/src/main/assets/videos"
mkdir -p "$OUT"
FONT="/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
if [[ ! -f "$FONT" ]]; then
  FONT="/usr/share/fonts/truetype/liberation2/LiberationSans-Bold.ttf"
fi

download_commons_clip() {
  local id="$1" filename="$2"
  local source="/tmp/elite_path_${id}.webm"
  curl -fL --retry 3 --retry-delay 2 -A "ELITE-PATH offline academy build" \
    "https://commons.wikimedia.org/wiki/Special:FilePath/${filename}" -o "$source"
  ffmpeg -hide_banner -loglevel error -y -i "$source" \
    -vf "scale=1280:720:force_original_aspect_ratio=decrease,pad=1280:720:(ow-iw)/2:(oh-ih)/2" \
    -c:v libx264 -preset fast -crf 23 -pix_fmt yuv420p -c:a aac -b:a 128k \
    -movflags +faststart "$OUT/${id}.mp4"
}

generate_clip() {
  local id="$1" title="$2" start_x="$3" start_y="$4" end_x="$5" end_y="$6"
  local p1x="$7" p1y="$8" p2x="$9" p2y="${10}" p3x="${11}" p3y="${12}"
  local ball_x="((${start_x})+((${end_x})-(${start_x}))*t/15)"
  local ball_y="((${start_y})+((${end_y})-(${start_y}))*t/15)"
  local vf="drawbox=x=54:y=48:w=1172:h=624:color=white@0.75:t=4,
drawbox=x=638:y=48:w=4:h=624:color=white@0.55:t=fill,
drawbox=x=54:y=235:w=180:h=250:color=white@0.55:t=4,
drawbox=x=1046:y=235:w=180:h=250:color=white@0.55:t=4,
drawbox=x=54:y=305:w=60:h=110:color=white@0.45:t=4,
drawbox=x=1166:y=305:w=60:h=110:color=white@0.45:t=4,
drawbox=x=638:y=48:w=4:h=624:color=white@0.25:t=fill,
drawbox=x='(${p1x})+((${p2x})-(${p1x}))*t/15':y='(${p1y})+((${p2y})-(${p1y}))*t/15':w=28:h=28:color=0x27D9A0:t=fill,
drawbox=x='(${p2x})+((${p3x})-(${p2x}))*t/15':y='(${p2y})+((${p3y})-(${p2y}))*t/15':w=28:h=28:color=0x27D9A0:t=fill,
drawbox=x=${p3x}:y=${p3y}:w=28:h=28:color=0x27D9A0:t=fill,
drawbox=x=430:y=190:w=28:h=28:color=0xFF7184:t=fill,
drawbox=x=780:y=480:w=28:h=28:color=0xFF7184:t=fill,
drawbox=x='${ball_x}':y='${ball_y}':w=18:h=18:color=white:t=fill,
drawtext=fontfile='${FONT}':text='${title}':fontcolor=white:fontsize=30:x=70:y=660:box=1:boxcolor=0x071A14@0.85:boxborderw=10"
  ffmpeg -hide_banner -loglevel error -y \
    -f lavfi -i "color=c=0x0B3B2D:s=1280x720:r=24:d=15" \
    -vf "$vf" -an -c:v libx264 -preset fast -profile:v high -level 4.0 \
    -pix_fmt yuv420p -b:v 1800k -maxrate 2200k -bufsize 3600k \
    -movflags +faststart "$OUT/$id.mp4"
}

generate_clip "short_pass_triangle" "SHORT PASS TRIANGLE" 160 520 930 250 150 520 560 350 900 520
generate_clip "switch_play" "SWITCH THE PLAY" 180 500 1040 180 180 500 570 340 1000 200
generate_clip "through_ball" "THROUGH BALL TIMING" 260 470 1030 170 250 470 610 390 900 220
generate_clip "first_touch" "FIRST TOUCH - OPEN BODY" 600 360 900 250 420 360 650 520 880 300
generate_clip "dribble_change" "DRIBBLE AND CHANGE DIRECTION" 180 520 960 250 180 520 500 300 930 500
generate_clip "finish_shot" "CONTROLLED FINISH" 650 360 1100 330 620 360 850 250 1040 460
generate_clip "defensive_cover" "DEFENSIVE COVER" 1040 280 650 470 650 470 820 360 980 500
generate_clip "interception_lane" "INTERCEPT THE PASSING LANE" 950 350 520 390 520 390 760 250 980 520
generate_clip "fullback_overlap" "FULLBACK OVERLAP" 200 520 1080 220 200 520 580 390 920 230
generate_clip "underlap_run" "UNDERLAP INTO HALF SPACE" 210 260 850 430 210 260 520 410 840 430
generate_clip "number_six_screen" "NUMBER SIX - SCREEN THE SPACE" 800 430 580 350 580 350 780 250 990 480
generate_clip "counterpress" "COUNTERPRESS TOGETHER" 930 420 650 390 650 390 810 310 1030 500
generate_clip "winger_diagonal" "WINGER DIAGONAL RUN" 180 250 1030 500 180 250 560 350 1020 500
generate_clip "pressing_trigger" "PRESSING TRIGGER" 1040 240 700 390 700 390 890 250 980 500
generate_clip "recovery_run" "RECOVERY RUN TO SHAPE" 1040 180 250 500 250 500 520 380 820 300
generate_clip "cutback_cross" "LOW CROSS AND CUTBACK" 180 520 1030 420 180 520 620 300 980 420
generate_clip "defend_to_attack" "DEFEND - WIN - PLAY FORWARD" 930 500 250 250 250 250 580 420 940 250
generate_clip "attack_to_defend" "ATTACK - LOSS - RECOVER" 180 220 880 470 880 470 620 360 280 520

# Additional real-world training footage from Wikimedia Commons (CC BY-SA).
download_commons_clip "real_training_01" "Football_training.webm"
download_commons_clip "real_training_02" "Football_training_video.webm"
download_commons_clip "real_training_03" "This_is_soccer.webm"
download_commons_clip "real_training_04" "Girls_football_training.webm"
download_commons_clip "offside_explainer" "Offside_Rule_%E2%80%93_explained_in_two_minutes.webm"

count="$(find "$OUT" -maxdepth 1 -name '*.mp4' | wc -l)"
if [[ "$count" -ne 23 ]]; then
  echo "Expected 23 offline learning clips, found $count" >&2
  exit 1
fi
for clip in "$OUT"/*.mp4; do
  ffprobe -v error -select_streams v:0 -show_entries stream=codec_name,width,height -of csv=p=0 "$clip" >/dev/null
done
echo "Verified $count playable offline football learning MP4 clips in $OUT"
