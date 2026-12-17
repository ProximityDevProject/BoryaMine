import json,zipfile
with zipfile.ZipFile('borya.jar') as old, zipfile.ZipFile('journey-i.jar') as new,zipfile.ZipFile('Borya-Journey-2.0.0.jar','w',8) as out:
 for f in old.namelist():
  v=old.read(f)
  if f=='fabric.mod.json':
   m=json.loads(v);m['version']='2.0.0';m['name']='МяуCraft · Боря Edition'
   m["description"]="Боря в выживании. Дневник, поручения, свой дом и совместные экспедиции."
   m["icon"]="assets/boryajourney/face.png"
   m['authors']=['GG_godd'];m['mixins'].append({'config':'borya.signature.json','environment':'client'})
   m['entrypoints']['main'].append('borya.Journey');m['entrypoints']['client'].append('borya.Journal')
   v=json.dumps(m,ensure_ascii=False).encode()
  out.writestr(f,v)
 for f in new.namelist():
  if f.endswith('.class'):out.writestr(f,new.read(f))
 out.writestr('borya.signature.json',json.dumps({'required':True,'package':'borya.mixin','compatibilityLevel':'JAVA_21','client':['TitleSignature','WindowTitle'],'injectors':{'defaultRequire':1}}))
 import pathlib
 out.write("assets/boryajourney/face.png")
 out.write("soundcredits.txt","AUDIO-CREDITS.txt")
 for file in pathlib.Path("assets/boryajourney/sounds/nature").glob("*.ogg"):out.write(file)
 out.writestr("assets/boryajourney/sounds.json",json.dumps({"silas":{"sounds":["boryajourney:nature/silas"]},"purr":{"sounds":["boryajourney:nature/purr"+str(i) for i in [1,2,3]]}}))
 out.write('OFL.txt','Borya-Rubik-OFL.txt')
 for folder in ('assets/minecraft/font','assets/boryajourney/font'):
  for path in pathlib.Path(folder).glob('*'):out.write(path,path.as_posix())
 for path in pathlib.Path('assets/boryajourney/textures').rglob('*'):
  if path.is_file():out.write(path,path.as_posix())
 out.writestr('CREDITS.txt','Боря 1.0.0 — разработчик оригинала DoNila.\nНаш дневник — разработчик доработки GG_godd.\nСнимок фона — Minecraft 1.21.1, Iris и Complementary Unbound r5.10.1.\n')
