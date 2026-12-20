#!/bin/sh
# Erzeugt ../arbeitsblatt.pdf und ../loesung.pdf (benötigt pandoc und xelatex)
cd "$(dirname "$0")" && for f in arbeitsblatt loesung; do pandoc $f.md -o ../$f.pdf --pdf-engine=xelatex -H header.tex --highlight-style=kate; done
