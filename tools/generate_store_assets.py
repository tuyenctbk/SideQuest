#!/usr/bin/env python3
"""Generate cohesive Play Store icon, adaptive foreground, mipmap icons,
feature graphic (1024x500), and Android TV banners (1280x720 & 640x360)."""
import math
import os
from PIL import Image, ImageChops, ImageDraw, ImageFilter, ImageFont

ICON_SRC = "/Users/user/.gemini/antigravity/brain/30562088-5c94-47ad-b616-cc018f15217c/icon_master_gen_1798586573052.jpg"
HERO_SRC = "/Users/user/.gemini/antigravity/brain/30562088-5c94-47ad-b616-cc018f15217c/sidequest_hero_backdrop_1798586526524.jpg"

CINZEL_PATH = "app/src/main/res/font/cinzel.ttf"
SPACE_PATH = "app/src/main/res/font/space_grotesk.ttf"
JAKARTA_PATH = "app/src/main/res/font/plus_jakarta_sans.ttf"

GOLD = (245, 196, 81)
GOLD_DARK = (212, 175, 55)
CYAN = (0, 229, 255)
EMERALD = (52, 211, 153)
ARCANE = (167, 139, 250)
NAVY = (10, 14, 23)


def load_font(path, size):
    if os.path.exists(path):
        return ImageFont.truetype(path, size)
    return ImageFont.load_default()


def extract_transparent_emblem(src_img: Image.Image) -> Image.Image:
    """Extract the solid metallic compass rose cleanly onto transparency
    by flood-filling dark background pixels from the outer edges, leaving
    zero stray faint grid speckles outside the rose."""
    from collections import deque

    rgba = src_img.convert("RGBA")
    w, h = rgba.size
    px = rgba.load()

    # Sample background color from corners
    corners = [px[8, 8], px[w - 9, 8], px[8, h - 9], px[w - 9, h - 9]]
    bg_r = sum(c[0] for c in corners) / 4.0
    bg_g = sum(c[1] for c in corners) / 4.0
    bg_b = sum(c[2] for c in corners) / 4.0

    def is_bg_like(r, g, b):
        # Gold/cyan emblem pixels are bright or saturated; background & faint blue grid are dark/low-saturation
        dist = math.sqrt((r - bg_r) ** 2 + (g - bg_g) ** 2 + (b - bg_b) ** 2)
        lum = 0.299 * r + 0.587 * g + 0.114 * b
        mx = max(r, g, b)
        mn = min(r, g, b)
        sat = 0.0 if mx == 0 else (mx - mn) / mx
        # Faint blue outer grid rings have low luminance and stay close to dark navy
        return (lum < 85 and dist < 80) or (sat < 0.28 and lum < 75)

    # Flood-fill from outer border through background/faint-grid pixels
    visited = bytearray(w * h)
    q = deque()
    for x in range(w):
        for y in (0, h - 1):
            idx = y * w + x
            if not visited[idx]:
                visited[idx] = 1
                q.append((x, y))
    for y in range(h):
        for x in (0, w - 1):
            idx = y * w + x
            if not visited[idx]:
                visited[idx] = 1
                q.append((x, y))

    while q:
        x, y = q.popleft()
        for nx, ny in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
            if 0 <= nx < w and 0 <= ny < h:
                nidx = ny * w + nx
                if not visited[nidx]:
                    r, g, b, _ = px[nx, ny]
                    if is_bg_like(r, g, b):
                        visited[nidx] = 1
                        q.append((nx, ny))

    # Build clean alpha mask: background = 0, interior compass = 255
    mask = Image.new("L", (w, h), 255)
    mpx = mask.load()
    for y in range(h):
        row = y * w
        for x in range(w):
            if visited[row + x]:
                mpx[x, y] = 0

    # Smooth the edge slightly (1px anti-alias feather)
    mask = mask.filter(ImageFilter.GaussianBlur(radius=0.8))

    out = rgba.copy()
    out.putalpha(mask)

    bbox = mask.point(lambda a: 255 if a > 20 else 0).getbbox()
    if bbox:
        cropped = out.crop(bbox)
        side = max(cropped.width, cropped.height)
        sq = Image.new("RGBA", (side, side), (0, 0, 0, 0))
        sq.paste(cropped, ((side - cropped.width) // 2, (side - cropped.height) // 2))
        return sq
    return out


def add_subtle_glow(emblem: Image.Image, radius=12, opacity=0.45) -> Image.Image:
    pad = radius * 3
    canvas = Image.new("RGBA", (emblem.width + pad * 2, emblem.height + pad * 2), (0, 0, 0, 0))
    alpha = emblem.split()[3]
    glow_layer = Image.new("RGBA", emblem.size, (CYAN[0], CYAN[1], CYAN[2], 0))
    glow_layer.putalpha(alpha.point(lambda a: int(a * opacity)))
    canvas.paste(glow_layer, (pad, pad))
    canvas = canvas.filter(ImageFilter.GaussianBlur(radius=radius))
    canvas.alpha_composite(emblem, (pad, pad))
    return canvas


def build_icons():
    src = Image.open(ICON_SRC).convert("RGB")

    # 1. Play Store App Icon: 512x512 RGB full-bleed square (no transparent corners!)
    store_icon = src.resize((512, 512), Image.Resampling.LANCZOS)
    os.makedirs("docs", exist_ok=True)
    store_icon.save("docs/ic_launcher-512.png", "PNG", optimize=True)
    store_icon.save("ic_launcher-512.png", "PNG", optimize=True)
    print("Saved 512x512 Play Store icon -> docs/ic_launcher-512.png & ic_launcher-512.png")

    # 2. Adaptive Icon Foreground: 432x432 RGBA (emblem centered in safe zone ~68%)
    emblem = extract_transparent_emblem(src)
    fg_size = 432
    emblem_target = int(fg_size * 0.68)
    emblem_resized = emblem.resize((emblem_target, emblem_target), Image.Resampling.LANCZOS)
    fg_canvas = Image.new("RGBA", (fg_size, fg_size), (0, 0, 0, 0))
    offset = (fg_size - emblem_target) // 2
    fg_canvas.paste(emblem_resized, (offset, offset), emblem_resized)
    os.makedirs("app/src/main/res/drawable-nodpi", exist_ok=True)
    fg_canvas.save("app/src/main/res/drawable-nodpi/ic_launcher_fg_clean.png", "PNG", optimize=True)
    print("Saved 432x432 adaptive foreground -> app/src/main/res/drawable-nodpi/ic_launcher_fg_clean.png")

    # 3. Mipmap launcher icons (legacy rounded square + round)
    densities = {
        "mdpi": 48,
        "hdpi": 72,
        "xhdpi": 96,
        "xxhdpi": 144,
        "xxxhdpi": 192,
    }
    base_rgba = src.convert("RGBA")
    for name, sz in densities.items():
        d_dir = f"app/src/main/res/mipmap-{name}"
        os.makedirs(d_dir, exist_ok=True)

        # Rounded squircle icon
        sq_src = base_rgba.resize((sz * 2, sz * 2), Image.Resampling.LANCZOS)
        sq_mask = Image.new("L", (sz * 2, sz * 2), 0)
        ImageDraw.Draw(sq_mask).rounded_rectangle(
            [0, 0, sz * 2 - 1, sz * 2 - 1],
            radius=int(sz * 0.42),
            fill=255
        )
        sq_out = Image.new("RGBA", (sz * 2, sz * 2), (0, 0, 0, 0))
        sq_out.paste(sq_src, (0, 0), sq_mask)
        sq_out.resize((sz, sz), Image.Resampling.LANCZOS).save(f"{d_dir}/ic_launcher.png", "PNG", optimize=True)

        # Round icon
        rd_mask = Image.new("L", (sz * 2, sz * 2), 0)
        ImageDraw.Draw(rd_mask).ellipse([0, 0, sz * 2 - 1, sz * 2 - 1], fill=255)
        rd_out = Image.new("RGBA", (sz * 2, sz * 2), (0, 0, 0, 0))
        rd_out.paste(sq_src, (0, 0), rd_mask)
        rd_out.resize((sz, sz), Image.Resampling.LANCZOS).save(f"{d_dir}/ic_launcher_round.png", "PNG", optimize=True)
    print("Updated all 5 mipmap densities (ic_launcher.png & ic_launcher_round.png)")

    return emblem


def fit_cover(img: Image.Image, target_w: int, target_h: int) -> Image.Image:
    src_ratio = img.width / img.height
    dst_ratio = target_w / target_h
    if src_ratio > dst_ratio:
        new_h = target_h
        new_w = int(target_h * src_ratio)
    else:
        new_w = target_w
        new_h = int(target_w / src_ratio)
    resized = img.resize((new_w, new_h), Image.Resampling.LANCZOS)
    left = (new_w - target_w) // 2
    top = (new_h - target_h) // 2
    return resized.crop((left, top, left + target_w, top + target_h))


def draw_centered_pill(draw: ImageDraw.ImageDraw, x: int, y: int, w: int, h: int, label: str, font, color):
    draw.rounded_rectangle([x, y, x + w, y + h], radius=h // 2, fill=(11, 16, 28, 225), outline=color, width=2)
    bbox = draw.textbbox((0, 0), label, font=font)
    tw = bbox[2] - bbox[0]
    th = bbox[3] - bbox[1]
    tx = x + (w - tw) / 2 - bbox[0]
    ty = y + (h - th) / 2 - bbox[1]
    draw.text((tx, ty), label, font=font, fill=color)


def build_feature_graphic(emblem: Image.Image):
    W, H = 1024, 500
    hero = fit_cover(Image.open(HERO_SRC).convert("RGB"), W, H).convert("RGBA")

    # Left-side dark gradient scrim for ultra-crisp text contrast
    scrim = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    sd = ImageDraw.Draw(scrim)
    for x in range(W):
        if x < 340:
            a = 232
        elif x < 690:
            t = (x - 340) / 350.0
            a = int(232 * (1.0 - t * 0.88))
        else:
            a = 28
        sd.line([(x, 0), (x, H)], fill=(NAVY[0], NAVY[1], NAVY[2], a))
    # Subtle top/bottom vignette
    for y in range(56):
        a = int(140 * (1.0 - y / 56.0))
        sd.line([(0, y), (W, y)], fill=(NAVY[0], NAVY[1], NAVY[2], a))
        sd.line([(0, H - 1 - y), (W, H - 1 - y)], fill=(NAVY[0], NAVY[1], NAVY[2], a))
    hero.alpha_composite(scrim)

    # Compass emblem placed cleanly on right side
    emb_sz = 204
    emb = add_subtle_glow(emblem.resize((emb_sz, emb_sz), Image.Resampling.LANCZOS), radius=10, opacity=0.45)
    hero.alpha_composite(emb, (W - emb.width - 36, (H - emb.height) // 2 - 48))

    draw = ImageDraw.Draw(hero)
    f_title = load_font(CINZEL_PATH, 70)
    f_sub = load_font(SPACE_PATH, 19)
    f_body = load_font(JAKARTA_PATH, 19)
    f_pill = load_font(SPACE_PATH, 13)

    # Headline
    draw.text((54, 62), "SIDEQUEST", font=f_title, fill=(255, 255, 255))
    # Gold divider
    draw.rounded_rectangle([54, 152, 468, 156], radius=2, fill=GOLD)

    # Subtitle with vector gold diamonds (no missing font glyphs)
    sub_text = "REAL-WORLD AUDIO RPG & WALKING GUIDE"
    sub_bbox = draw.textbbox((0, 0), sub_text, font=f_sub)
    sub_w = sub_bbox[2] - sub_bbox[0]
    draw.polygon([(58, 187), (64, 181), (70, 187), (64, 193)], fill=CYAN)
    draw.text((80, 174), sub_text, font=f_sub, fill=GOLD)
    rx = 80 + sub_w + 14
    draw.polygon([(rx, 187), (rx + 6, 181), (rx + 12, 187), (rx + 6, 193)], fill=CYAN)

    # 3 crisp benefit bullets
    bullets = [
        "Live GPS & OpenStreetMap Exploration",
        "Hands-Free Pocket Voice Narration",
        "Zero-Ads • Gemini Vision & District Mastery",
    ]
    by = 230
    for b in bullets:
        # Small gold diamond marker
        draw.polygon([(62, by + 11), (68, by + 5), (74, by + 11), (68, by + 17)], fill=GOLD)
        draw.text((88, by), b, font=f_body, fill=(235, 240, 248))
        by += 44

    # 4 centered persona badges along bottom left
    pills = [
        ("CYBERPUNK", CYAN, 120),
        ("VICTORIAN", GOLD, 118),
        ("ARCANE", EMERALD, 102),
        ("NOIR", (203, 213, 225), 88),
    ]
    px = 54
    py = 408
    for label, col, pw in pills:
        draw_centered_pill(draw, px, py, pw, 36, label, f_pill, col)
        px += pw + 12

    out = hero.convert("RGB")
    out.save("docs/feature_graphic.png", "PNG", optimize=True)
    out.save("feature_graphic.png", "PNG", optimize=True)
    print("Saved 1024x500 feature graphic -> docs/feature_graphic.png & feature_graphic.png")


def build_tv_banner(emblem: Image.Image):
    W, H = 1280, 720
    hero = fit_cover(Image.open(HERO_SRC).convert("RGB"), W, H).convert("RGBA")

    # Balanced theatrical TV scrim for 10-foot legibility
    scrim = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    sd = ImageDraw.Draw(scrim)
    sd.rectangle([0, 0, W, H], fill=(NAVY[0], NAVY[1], NAVY[2], 155))
    # Subtle soft dark backdrop pill-band behind typography for crisp contrast
    for x in range(W):
        if 380 <= x <= 1160:
            edge = min(x - 380, 1160 - x) / 140.0
            a = int(68 * min(1.0, max(0.0, edge)))
            sd.line([(x, 180), (x, 540)], fill=(NAVY[0], NAVY[1], NAVY[2], a))
    scrim = scrim.filter(ImageFilter.GaussianBlur(radius=18))
    hero.alpha_composite(scrim)

    # Compass emblem left of title
    emb_sz = 236
    emb = add_subtle_glow(emblem.resize((emb_sz, emb_sz), Image.Resampling.LANCZOS), radius=14, opacity=0.5)
    hero.alpha_composite(emb, (132, (H - emb.height) // 2))

    draw = ImageDraw.Draw(hero)
    f_eyebrow = load_font(SPACE_PATH, 22)
    f_title = load_font(CINZEL_PATH, 108)
    f_sub = load_font(SPACE_PATH, 32)
    f_tag = load_font(JAKARTA_PATH, 24)

    tx = 468
    # Eyebrow pill
    draw_centered_pill(draw, tx, 206, 360, 44, "WALK  •  LISTEN  •  DISCOVER", f_eyebrow, CYAN)

    # Main Title
    draw.text((tx, 266), "SIDEQUEST", font=f_title, fill=(255, 255, 255))

    # Gold rule
    draw.rounded_rectangle([tx, 396, tx + 640, 402], radius=3, fill=GOLD)

    # Crisp 10-foot legible subtitle
    draw.text((tx, 422), "AUDIO RPG WALKS  •  100% AD-FREE", font=f_sub, fill=GOLD)
    draw.text((tx, 474), "Explore real landmarks, hear AI lore, master your city.", font=f_tag, fill=(226, 232, 240))

    full_rgb = hero.convert("RGB")
    os.makedirs("store_listing", exist_ok=True)
    os.makedirs("app/src/main/res/drawable-xxxhdpi", exist_ok=True)
    os.makedirs("app/src/main/res/drawable-xhdpi", exist_ok=True)
    os.makedirs("app/src/main/res/drawable", exist_ok=True)

    full_rgb.save("store_listing/tv_banner.png", "PNG", optimize=True)
    full_rgb.save("app/src/main/res/drawable-xxxhdpi/tv_banner.png", "PNG", optimize=True)

    half_rgb = full_rgb.resize((640, 360), Image.Resampling.LANCZOS)
    half_rgb.save("app/src/main/res/drawable-xhdpi/tv_banner.png", "PNG", optimize=True)
    half_rgb.save("app/src/main/res/drawable/tv_banner.png", "PNG", optimize=True)
    print("Saved TV banners: 1280x720 (store_listing & drawable-xxxhdpi) and 640x360 (drawable & drawable-xhdpi)")


if __name__ == "__main__":
    emblem = build_icons()
    build_feature_graphic(emblem)
    build_tv_banner(emblem)
