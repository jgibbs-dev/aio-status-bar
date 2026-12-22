"""Fetch HD icons from the OSRS wiki into src/main/resources/com/chatstatusbar/icons/.

Usage: python -I scripts/fetch_icons.py scripts/icons.json src/main/resources/com/chatstatusbar/icons
icons.json maps "<group>/<ENUM_NAME>" to one or more wiki file stems separated by "|".
For each stem the "_detail" render is tried first, then the plain sprite. Images are trimmed to
their visible pixels, centred on a square canvas and saved at 128x128. Slayer task
icons that are much taller than wide are cropped to head and shoulders.
"""
import io, json, os, sys, urllib.parse, urllib.request
from PIL import Image

SIZE = 128
UA = {'User-Agent': 'chat-status-bar-icon-fetch/1.0'}

def get(stem):
    url = 'https://oldschool.runescape.wiki/images/' + urllib.parse.quote(stem + '.png')
    try:
        with urllib.request.urlopen(urllib.request.Request(url, headers=UA), timeout=20) as r:
            return Image.open(io.BytesIO(r.read())).convert('RGBA')
    except Exception:
        return None

def bust(im):
    """Tall full-body monster renders (slayer tasks) shrink to slivers at 16px: keep head and shoulders."""
    w, h = im.size
    return im.crop((0, 0, w, int(w * 1.35))) if h > 1.8 * w else im

def square(im, hd, crop_tall=False):
    bb = im.getbbox()
    im = im.crop(bb) if bb else im
    if crop_tall:
        im = bust(im)
    w, h = im.size
    s = max(w, h)
    c = Image.new('RGBA', (s, s), (0, 0, 0, 0))
    c.paste(im, ((s - w) // 2, (s - h) // 2))
    # pixel-art sprites smaller than SIZE scale up crisp; anything larger scales down smoothly
    return c.resize((SIZE, SIZE), Image.LANCZOS if hd or s > SIZE else Image.NEAREST)

def main(names_path, out):
    names = json.load(open(names_path, encoding='utf-8'))
    report = {}
    for key, stems in names.items():
        found = None
        for stem in stems.split('|'):
            for cand, hd in ((stem + '_detail', True), (stem.replace('_icon', '_icon_(detail)'), True), (stem, False)):
                if cand == stem + '_icon_(detail)' or (hd and cand == stem):
                    continue
                im = get(cand)
                if im:
                    found = (im, hd, cand)
                    break
            if found:
                break
        if not found:
            report[key] = 'MISSING'
            continue
        im, hd, cand = found
        path = os.path.join(out, key + '.png')
        os.makedirs(os.path.dirname(path), exist_ok=True)
        square(im, hd, crop_tall=key.startswith('slayer/')).save(path, optimize=True)
        report[key] = ('HD ' if hd else 'sprite ') + cand
    for k, v in report.items():
        print(f'{k:36} {v}')

if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2])
