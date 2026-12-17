package borya;

final class Wardrobe {
 static final String[] keys={"outfit","hat22","coat22","pack22"};
 static final String[] slots={"Шарфы и банты","Головные уборы","Одежда","За спиной"};
 static final String[][] names={
  {"Снять с шеи","Алый шарф","Морской бант","","Золотая звезда","Мятный шарф","Сиреневый шарф","Янтарный шарф"},
  {"Снять шапку","Соломенная шляпа","Берет с пером","Шапка с помпоном","Цилиндр","Каска шахтёра","Корона долины"},
  {"Снять одежду","Зелёный жилет","Свитер в полоску","Плащ дождя","Фартук кузнеца","Камзол смотрителя"},
  {"Снять со спины","Походный ранец","Сумка почтальона","Туристический коврик"}
 };
 static final String[] conditions={"Доступно сразу","Пройди первую главу","Пройди вторую главу","Заверши экспедицию","Заверши сюжет","Построй загон","Построй кузницу","Построй шахту","Построй большой дом"};
 static final int[][] gate={{0,1,2,0,4,0,0,5},{0,0,0,0,2,7,8},{0,0,0,1,6,4},{0,3,2,0}};
 static boolean open(Journey.Life l,int g){
  return switch(g){case 0->true;case 1,2->l.i("legend")>=g;case 3->l.i("trips")>0;case 4->l.i("legend")>=6;default->l.i("bestEstate")>=g-4;};
 }
 static int look(Journey.Life l){
  if(l.i("outfit")==3){l.n.putInt("pack22",1);l.n.remove("outfit");}
  int result=0;
  for(int s=0;s<4;s++)result|=l.i(keys[s])<<(4*s);
  return result;
 }
 static int visible(Journey.Life l){
  if(l.b==null)return look(l);
  var state=Companion.controller(l.p,l.b);
  if(state.containsUuid("user")&&state.getUuid("user").equals(l.p.getUuid()))state.putInt("appearance",look(l));
  return state.contains("appearance")?state.getInt("appearance"):look(l);
 }
 static String flags(Journey.Life l){
  String result="";for(int i=0;i<conditions.length;i++)result+=open(l,i)?"1":"0";return result;
 }
 static String choose(Journey.Life l,String action){
  look(l);
  if(action.equals("undress")){
   for(String k:keys)l.n.remove(k);
   return "Все украшения сняты";
  }
  int s=action.charAt(5)-48,i=action.charAt(6)-48;
  if(i>=names[s].length||names[s][i].isEmpty())return "Нет такой вещи";
  int g=gate[s][i];
  if(!open(l,g))return conditions[g];
  l.n.putInt(keys[s],i);
  return i==0?"Снято · "+slots[s]:names[s][i];
 }
}
