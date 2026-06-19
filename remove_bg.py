import sys
from PIL import Image, ImageDraw

def remove_background(path):
    img = Image.open(path).convert("RGBA")
    
    # We will floodfill from all 4 corners to make the dark background transparent
    # The replacement color is pure transparent
    replace_color = (0, 0, 0, 0)
    
    # The threshold allows near-black pixels from compression/gradient to be wiped
    threshold = 40
    
    try:
        ImageDraw.floodfill(img, (0, 0), replace_color, thresh=threshold)
        ImageDraw.floodfill(img, (img.width-1, 0), replace_color, thresh=threshold)
        ImageDraw.floodfill(img, (0, img.height-1), replace_color, thresh=threshold)
        ImageDraw.floodfill(img, (img.width-1, img.height-1), replace_color, thresh=threshold)
    except Exception as e:
        print(f"Error drawing floodfill: {e}")
        
    img.save(path, "PNG")
    print("Background stripped successfully!")

if __name__ == "__main__":
    remove_background(r"app\src\main\res\drawable\app_icon_pro.png")
