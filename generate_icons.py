from PIL import Image

logo = Image.open("doctor-craft-logo.png").convert("RGBA")

sizes = {
    "mdpi": 48,
    "hdpi": 72,
    "xhdpi": 96,
    "xxhdpi": 144,
    "xxxhdpi": 192
}

for density, size in sizes.items():
    canvas = Image.new("RGBA", (size, size), (30, 15, 50, 255))

    fitted = logo.copy()
    fitted.thumbnail((int(size * 0.82), int(size * 0.82)), Image.Resampling.LANCZOS)

    x = (size - fitted.width) // 2
    y = (size - fitted.height) // 2
    canvas.alpha_composite(fitted, (x, y))

    folder = f"ZalithLauncher/src/main/res/mipmap-{density}"
    canvas.save(f"{folder}/ic_launcher.webp", "WEBP", quality=95)
    canvas.save(f"{folder}/ic_launcher_round.webp", "WEBP", quality=95)

print("Doctor Craft square icons generated successfully!")
