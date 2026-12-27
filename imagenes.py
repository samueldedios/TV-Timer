from PIL import Image, ImageDraw, ImageFont
F="/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
def reloj(d,x,y,r):
    d.ellipse([x-r,y-r,x+r,y+r],outline="#FFC857",width=max(4,r//7))
    d.rounded_rectangle([x-r*.36,y-r*.42,x-r*.1,y+r*.42],r*.08,fill="white")
    d.rounded_rectangle([x+r*.1,y-r*.42,x+r*.36,y+r*.42],r*.08,fill="white")
b=Image.new("RGB",(1280,720),"#0F2230"); d=ImageDraw.Draw(b); reloj(d,290,360,170); d.text((530,360),"Pausa TV",font=ImageFont.truetype(F,140),fill="white",anchor="lm"); b.resize((320,180),1).save("res/drawable-nodpi/banner.png")
