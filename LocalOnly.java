import java.util.*;
import java.util.zip.*;
import java.io.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

// Turn off optional web panels and the external language-model adapter in the supplied base.
class LocalOnly implements Opcodes {
 static final Map<String,String> methods=Map.of("wheel/Wheel","выбрал","debug/Panel","start","debug/WeatherPanel","register","debug/SkillsPanel","register","talk/TalkPanel","start","face/FacePanel","start","mind/Mind","ask","mind/Llm","call");
 public static void main(String[] args)throws Exception{
  try(var z=new ZipFile(args[0]);var out=new ZipOutputStream(new FileOutputStream(args[1]))){
   // Keep the block atlas at mip level four. Preserve pixel edges and UV bounds.
   String paw="assets/mcfriend/textures/block/borya_paw.png";
   var src=javax.imageio.ImageIO.read(z.getInputStream(z.getEntry(paw)));
   var tex=new java.awt.image.BufferedImage(64,64,java.awt.image.BufferedImage.TYPE_INT_ARGB);
   var graphics=tex.createGraphics();
   graphics.drawImage(src,0,0,64,64,null);graphics.dispose();
   out.putNextEntry(new ZipEntry(paw));javax.imageio.ImageIO.write(tex,"png",out);out.closeEntry();
   String gauge="assets/mcfriend/models/item/gauge.json";
   var model=new String(z.getInputStream(z.getEntry(gauge)).readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);
   out.putNextEntry(new ZipEntry(gauge));out.write(model.replace("item/clock\"","item/clock_00\"").getBytes(java.nio.charset.StandardCharsets.UTF_8));out.closeEntry();
   for(var entry:methods.entrySet()){
    String key="net/donila/friend/"+entry.getKey()+".class";
    var c=new ClassNode();new ClassReader(z.getInputStream(z.getEntry(key))).accept(c,0);
    var m=c.methods.stream().filter(x->x.name.equals(entry.getValue())).findFirst().orElseThrow();
    if(entry.getKey().equals("wheel/Wheel")){
     // Guard the original Cyrillic entry point, which Mixin cannot select by name.
     var method=new MethodNode(m.access,m.name,m.desc,null,null);
     m.name="borya$pick";c.methods.add(method);
     method.visitVarInsn(ALOAD,0);
     method.visitMethodInsn(INVOKESTATIC,"borya/Companion","wheel","(Lnet/minecraft/class_3222;)Z",false);
     var allowed=new Label();method.visitJumpInsn(IFNE,allowed);method.visitInsn(ICONST_0);method.visitInsn(IRETURN);
     method.visitLabel(allowed);method.visitFrame(F_SAME,0,null,0,null);
     method.visitVarInsn(ALOAD,0);method.visitVarInsn(ALOAD,1);
     method.visitMethodInsn(INVOKESTATIC,c.name,m.name,m.desc,false);method.visitInsn(IRETURN);
    }else{
    m.instructions.clear();m.tryCatchBlocks.clear();m.localVariables=null;m.visibleLocalVariableAnnotations=null;m.invisibleLocalVariableAnnotations=null;
    if(m.desc.endsWith("Z")){m.visitInsn(ICONST_0);m.visitInsn(IRETURN);}
    else if(m.desc.endsWith("V"))m.visitInsn(RETURN);
    else{m.visitLdcInsn("");m.visitInsn(ARETURN);}
    }
    var cw=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(cw);
    out.putNextEntry(new ZipEntry(key));out.write(cw.toByteArray());out.closeEntry();
   }
  }
 }
}
