#!/bin/sh
# Erzeugt ../arbeitsblatt.pdf (benötigt pandoc und xelatex)
cd "$(dirname "$0")" && pandoc arbeitsblatt.md -o ../arbeitsblatt.pdf --pdf-engine=xelatex -H header.tex --highlight-style=kate
