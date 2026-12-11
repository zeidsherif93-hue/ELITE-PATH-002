#!/usr/bin/env python3
"""Create original 2D lesson-specific animated demonstrations where no suitable redistributable clip exists."""
from pathlib import Path
import math,re,subprocess,tempfile
from PIL import Image,ImageDraw,ImageFont
ROOT=Path(__file__).resolve().parents[1]
MANIFEST=ROOT/"docs/VIDEO_ASSET_MANIFEST.md"
ASSETS=ROOT/"app/src/main/assets/videos"
ATTR=ROOT/"docs/VIDEO_ATTRIBUTION_AUTO.md"
W,H,FPS,N=480,270,12,48
FONT=ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",13)
def rows():
    rx=re.compile(r"^\|\s*\d+\s*\|\s*([^|]+)\|\s*([^|]+)\|\s*([^|]+)\|\s*\x60videos/([^\x60]+)\.mp4\x60\s*\|$")
    out=[]
    for line in MANIFEST.read_text(encoding="utf-8").splitlines():
        m=rx.match(line)
        if m: out.append(dict(module=m[1].strip(),lesson=m[3].strip(),key=m[4].strip()))
    return out
def title(d,key):
    d.rounded_rectangle((12,10,W-12,34),8,fill=(10,18,28))
    d.text((20,16),key.replace("_"," ").upper()[:43],font=FONT,fill=(245,205,92))
def football(row,f):
    im=Image.new("RGB",(W,H),(15,78,57)); d=ImageDraw.Draw(im); t=f/(N-1); p=2*math.pi*t
    for x in range(0,W,48): d.line((x,40,x,H),fill=(22,91,65))
    d.rectangle((28,44,W-28,H-20),outline=(230,240,225),width=2)
    d.line((W//2,44,W//2,H-20),fill=(230,240,225),width=2)
    d.ellipse((W//2-34,H//2-34,W//2+34,H//2+34),outline=(230,240,225),width=2)
    d.rectangle((28,110,88,206),outline=(230,240,225),width=2); d.rectangle((W-88,110,W-28,206),outline=(230,240,225),width=2)
    title(d,row["key"]); k=row["key"]
    if any(z in k for z in ("pass","through","switch","diagonal","vertical","build_up","one_touch")):
        paths={"switch_play":[(95,190),(190,155),(290,95),(385,80)],"through_ball":[(100,190),(205,155),(330,120),(395,95)],"diagonal_pass":[(90,205),(200,170),(310,95),(395,70)]}
        q=paths.get(k,[(95,185),(190,145),(285,130),(385,90)]); j=min(2,int(t*3)); a=t*3-j
        x=q[j][0]*(1-a)+q[j+1][0]*a; y=q[j][1]*(1-a)+q[j+1][1]*a
        for px,py in q: d.ellipse((px-9,py-9,px+9,py+9),fill=(240,245,250),outline=(15,20,20))
        d.line(q,fill=(245,203,84),width=3)
    elif any(z in k for z in ("defend","intercept","press","mark","track","counter","center_back","fullback","number_six")):
        x=230+int(95*math.sin(p)); y=145+int(40*math.cos(p))
        d.line((80,145,x,y),fill=(245,203,84),width=3)
        for px,py in ((95,145),(170,105),(170,185),(x,y),(385,135)): d.ellipse((px-9,py-9,px+9,py+9),fill=(65,165,238),outline="white",width=2)
    elif any(z in k for z in ("keeper","save","goalkeeper","claim_cross","aerial")):
        x=75+int(300*t); y=95+int(75*math.sin(math.pi*t))
        d.rectangle((W-45,105,W-22,175),outline="white",width=3); d.ellipse((x-11,y-11,x+11,y+11),fill=(245,203,84))
    else:
        x=75+int(310*t); y=155+int(55*math.sin(p))
        d.line((x-50,y+20,x,y),fill=(245,203,84),width=3)
        for px,py in ((140,100),(210,190),(300,100),(365,180)): d.ellipse((px-8,py-8,px+8,py+8),fill=(60,150,225),outline="white")
    d.ellipse((x-6,y-6,x+6,y+6),fill=(250,250,250),outline=(15,15,15),width=2)
    return im
def exercise(row,f):
    im=Image.new("RGB",(W,H),(18,27,38)); d=ImageDraw.Draw(im); d.rectangle((0,210,W,H),fill=(29,48,58)); d.line((0,210,W,210),fill=(110,135,140),width=2); title(d,row["key"])
    k=row["key"]; t=f/(N-1); p=math.sin(2*math.pi*t); cx=240; mode="run"
    if any(z in k for z in ("squat","strength","thigh","calf_raise")): mode="squat"
    if any(z in k for z in ("lunge","deceleration","braking")): mode="lunge"
    if any(z in k for z in ("jump","hop","landing")): mode="jump"
    if any(z in k for z in ("mobility","stretch","cooldown","warmup","recovery")): mode="stretch"
    if any(z in k for z in ("balance","stability","knee_control")): mode="balance"
    if any(z in k for z in ("plank","core","trunk","superman")): mode="core"
    head=(cx,82); hip=(cx,142); sh=(cx,105)
    if mode=="run":
        s=42*p; lift=15*abs(math.sin(2*math.pi*t)); k1=(cx-20-s,177-lift); f1=(cx-38-s,204-lift); k2=(cx+20+s,177); f2=(cx+38+s,204)
        e1=(cx-35+s*.35,125); h1=(cx-48+s*.35,151); e2=(cx+35-s*.35,125); h2=(cx+48-s*.35,151)
    elif mode=="squat":
        hip=(cx,154+int(18*abs(p))); sh=(cx,112+int(18*abs(p))); head=(cx,88+int(18*abs(p)))
        k1=(cx-27,178+int(8*abs(p))); f1=(cx-40,205); k2=(cx+27,178+int(8*abs(p))); f2=(cx+40,205)
        e1=(cx-30,130); h1=(cx-42,145); e2=(cx+30,130); h2=(cx+42,145)
    elif mode=="lunge":
        k1=(cx-45,180); f1=(cx-70,205); k2=(cx+38,180); f2=(cx+60,205); e1=(cx-30,125); h1=(cx-42,150); e2=(cx+30,125); h2=(cx+42,150)
    elif mode=="jump":
        lift=int(28*abs(math.sin(math.pi*t))); head=(cx,82-lift); sh=(cx,105-lift); hip=(cx,142-lift)
        k1=(cx-28,173-lift); f1=(cx-43,190-lift); k2=(cx+28,173-lift); f2=(cx+43,190-lift)
        e1=(cx-42,95-lift); h1=(cx-53,75-lift); e2=(cx+42,95-lift); h2=(cx+53,75-lift)
    elif mode=="stretch":
        head=(cx+int(10*p),82); k1=(cx-28,178); f1=(cx-38,205); k2=(cx+28,178); f2=(cx+38,205)
        e1=(cx-28,75+int(10*p)); h1=(cx-35,48+int(10*p)); e2=(cx+28,75-int(10*p)); h2=(cx+35,48-int(10*p))
    elif mode=="balance":
        k1=(cx-24,178); f1=(cx-30,205); k2=(cx+35,165-int(15*p)); f2=(cx+55,145-int(15*p))
        e1=(cx-38,95); h1=(cx-60,80); e2=(cx+38,95); h2=(cx+60,80)
    else:
        head=(cx-68,155); sh=(cx-35,165); hip=(cx+38,175); k1=(cx+60,188); f1=(cx+85,198); k2=(cx+45,190); f2=(cx+75,202)
        e1=(cx-20,190); h1=(cx-10,205); e2=(cx+5,190); h2=(cx+15,205)
    def line(a,b,w=9,c=(230,235,239)): d.line((a,b),fill=c,width=w)
    line(sh,hip,12,(245,202,91)); line(sh,e1); line(e1,h1); line(sh,e2); line(e2,h2); line(hip,k1); line(k1,f1); line(hip,k2); line(k2,f2)
    d.ellipse((head[0]-13,head[1]-13,head[0]+13,head[1]+13),fill=(235,239,242),outline=(15,20,24),width=2)
    d.arc((cx-75,115,cx+75,225),180,180+int(120*t),fill=(245,202,91),width=2)
    return im
def main():
    ASSETS.mkdir(parents=True,exist_ok=True); allrows=rows(); missing=[r for r in allrows if not (ASSETS/(r["key"]+".mp4")).is_file()]
    attr=ATTR.read_text(encoding="utf-8") if ATTR.exists() else "# Additional video attributions\n"; added=0
    with tempfile.TemporaryDirectory(prefix="elitepath-animation-") as td:
        td=Path(td)
        for i,r in enumerate(missing,1):
            fr=td/"frames"; fr.mkdir(); skill="المهارات" in r["module"]
            for n in range(N): (football(r,n) if skill else exercise(r,n)).save(fr/f"f{n:03d}.png")
            out=ASSETS/(r["key"]+".mp4")
            subprocess.run(["ffmpeg","-hide_banner","-loglevel","error","-y","-framerate",str(FPS),"-i",str(fr/"f%03d.png"),"-c:v","libx264","-preset","ultrafast","-crf","27","-pix_fmt","yuv420p","-movflags","+faststart",str(out)],check=True)
            if out.stat().st_size<1500: raise RuntimeError("Invalid generated clip "+r["key"])
            kind="animated football tactics" if skill else "animated movement demonstration"
            attr+=f"\n## videos/{r['key']}.mp4\n\n- Lesson: {r['lesson']}\n- Creator: ELITE PATH project (original animation)\n- Source: Original project-generated 2D animation; no third-party footage.\n- License: Original project asset\n- Changes: Silent H.264 clip created specifically for this lesson; {kind}.\n"
            added+=1; print(f"GENERATED {i}/{len(missing)} {r['key']} - {kind}",flush=True)
            for p in fr.iterdir(): p.unlink()
            fr.rmdir()
    if added: ATTR.write_text(attr,encoding="utf-8")
    present=sum((ASSETS/(r["key"]+".mp4")).is_file() for r in allrows)
    print(f"Original animations added: {added}; total lesson videos: {present}/{len(allrows)}",flush=True)
if __name__=="__main__": main()
