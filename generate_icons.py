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
    fitted.thumbnail((int(size * 0.78), int(size * 0.78)), Image.Resampling.LANCZOS)
    canvas.alpha_composite(fitted, (
        (size - fitted.width) // 2,
        (size - fitted.height) // 2
    ))

    folder = f"ZalithLauncher/src/main/res/mipmap-{density}"
    canvas.save(f"{folder}/ic_launcher.webp", "WEBP", quality=95)
    canvas.save(f"{folder}/ic_launcher_round.webp", "WEBP", quality=95)

# Adaptive icon foreground
canvas = Image.new("RGBA", (432, 432), (0, 0, 0, 0))
fitted = logo.copy()
fitted.thumbnail((300, 300), Image.Resampling.LANCZOS)
canvas.alpha_composite(fitted, (
    (432 - fitted.width) // 2,
    (432 - fitted.height) // 2
))
canvas.save(
    "ZalithLauncher/src/main/res/drawable-nodpi/doctor_craft_foreground.webp",
    "WEBP",
    quality=100
)

print("All Doctor Craft icons regenerated!")
