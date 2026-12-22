"""Prepare a local Metal Upscaler Fixes jar for Fabric's named dev runtime."""

import sys
from pathlib import Path
from zipfile import ZipFile

source = Path(sys.argv[1])
dest = Path(__file__).parent / "mods/fixes/metalupscalerfixes.jar"
dest.parent.mkdir(parents=True, exist_ok=True)


def utf8_constant(value):
    return len(value).to_bytes(2, "big") + value


# Fixes 0.2.0 uses a descriptorless @At(FIELD). Fabric's dev refmap remapper
# tries to unmap its null descriptor. Qualify only this selector in the copy.
field = b"Lcom/metalupscaler/render/RenderScaler;lowTarget"
named = field + b":Lcom/mojang/blaze3d/pipeline/TextureTarget;"
temp = dest.with_suffix(".tmp")
with ZipFile(source) as src, ZipFile(temp, "w") as out:
    mixin = "dev/metalupscalerfixes/mixin/RenderScalerMixin.class"
    if mixin not in src.namelist():
        raise ValueError("Expected a Metal Upscaler Fixes jar")
    for entry in src.infolist():
        data = src.read(entry)
        if entry.filename == mixin:
            data = data.replace(utf8_constant(field), utf8_constant(named))
        out.writestr(entry, data)
temp.replace(dest)
