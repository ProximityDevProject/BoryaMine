package borya;

import net.donila.friend.talk.Sounds;
import net.minecraft.registry.Registries;
import net.minecraft.sound.*;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import java.util.Locale;

final class Voice {
 static SoundEvent silas,purr;
 static SoundEvent sound(String path){
  var id=Identifier.of("boryajourney",path);
  return Registry.register(Registries.SOUND_EVENT,id,SoundEvent.of(id));
 }
 static void init(){silas=sound("silas");purr=sound("purr");}
 static void react(Journey.Life l,SoundEvent sound){
  if(!l.near||l.yes("silent")||!l.ready("reaction",35))return;
  l.p.playSoundToPlayer(sound,SoundCategory.NEUTRAL,l.yes("soft")?.19f:.76f,1);
  l.n.putLong("voiceUntil",l.now+48);
 }
 static String mood(String text){
  String t=text.toLowerCase(Locale.ROOT);
  if(t.contains("обижен")||t.contains("больно")||t.contains("опять?")||t.contains("уже занят")||t.contains("помиримся")||t.contains("не готов")||t.contains("нужен отдых")||t.contains("отдохнуть"))return "ворчит";
  if(t.contains("ранен")||t.contains("страшно")||t.contains("осторожно"))return "испуг";
  if(t.endsWith("?"))return "вопрос";
  return t.endsWith("!")?"радость":"спокойно";
 }
 static void play(Journey.Life l,String s){
  if(l.b==null||l.yes("silent")||l.b.isSleeping()||l.b.погиб())return;
  boolean alarm=s.equals("Я ранен! Помоги мне!");
  if(!alarm&&(l.b.distanceTo(l.p)>24||l.b.bubble().говорит()||l.active("voiceUntil")))return;
  String tone=mood(s);
  l.n.putLong("voiceUntil",l.now+38);
  // Dialogue bubbles sound through the original client. Short journal replies use its server API.
  if(!l.yes("soft")&&!alarm&&l.b.distanceTo(l.p)<15){Sounds.голосом(l.b,tone);return;}
  boolean mad=tone.equals("ворчит");
  int number=1+l.w.random.nextInt(mad?5:6);
  var clip=Registries.SOUND_EVENT.get(Identifier.of("mcfriend",(mad?"mad":"calm")+number));
  if(clip!=null)l.p.playSoundToPlayer(clip,SoundCategory.NEUTRAL,l.yes("soft")?.22f:.7f,1);
 }
}
