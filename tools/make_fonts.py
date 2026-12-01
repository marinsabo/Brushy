#!/usr/bin/env python3
"""Instantiate static Nunito weights from the Google Fonts variable font.

Usage: make_fonts.py <Nunito[wght].ttf> <out res/font dir>
Source: https://github.com/google/fonts/tree/main/ofl/nunito (SIL OFL 1.1)
"""
import sys
from pathlib import Path
from fontTools.ttLib import TTFont
from fontTools.varLib.instancer import instantiateVariableFont

WEIGHTS = {"regular": 400, "semibold": 600, "bold": 700, "extrabold": 800, "black": 900}

src, out = Path(sys.argv[1]), Path(sys.argv[2])
out.mkdir(parents=True, exist_ok=True)
for name, wght in WEIGHTS.items():
    f = instantiateVariableFont(TTFont(src), {"wght": wght}, updateFontNames=True)
    f.save(out / f"nunito_{name}.ttf")
    print(out / f"nunito_{name}.ttf")
