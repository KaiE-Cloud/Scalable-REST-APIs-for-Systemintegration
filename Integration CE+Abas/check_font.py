import matplotlib.font_manager as fm

# Check if Aptos is available
fonts = [f.name for f in fm.fontManager.ttflist]
print("Aptos" in fonts)