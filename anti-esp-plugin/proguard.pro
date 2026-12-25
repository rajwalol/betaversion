-dontshrink
-dontoptimize
-keepattributes *Annotation*,Signature,Exceptions,InnerClasses,EnclosingMethod
-keep public class com.betaversion.antiesp.AntiEspPlugin {
    public <init>();
    public void onEnable();
    public void onDisable();
}
-keepclassmembers class * {
    @org.bukkit.event.EventHandler <methods>;
}
