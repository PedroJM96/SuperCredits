package com.pedrojm96.supercredits;

import java.util.List;
import java.util.Random;
import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.FireworkEffect.Type;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import com.pedrojm96.core.CoreReflection;
import com.pedrojm96.core.CoreVariables;
import com.pedrojm96.core.CoreVersion;
import com.pedrojm96.core.command.CoreExecuteComands;
import com.pedrojm96.core.effect.CoreTitles;






public class Utils {
	@SuppressWarnings("deprecation")
	public static void setMoney(double money,Player p,SuperCredits plugin){
		double i = money - plugin.economy.getBalance(p.getName());
		if (i > 0) {
			plugin.economy.depositPlayer(p, i);
		} else {
			plugin.economy.withdrawPlayer(p, -i);
		}
	}
	
	
	public static void rundatasql(SuperCredits plugin){
			new BukkitRunnable()
		    {
		
			@Override
			public void run()
		    {
				for(Player player : Bukkit.getOnlinePlayers()) {
					plugin.getAPI().updateCacheValue(player);
				}
		    }
		    }.runTaskTimer(plugin.getInstance(), 0L, 5000L);
	}
	
	
	
	public static void fireword(Player p){
		//Spawn the Firework
		Firework fw;
	    if(CoreVersion.getVersion().esMayorIgual(CoreVersion.v1_21)) {
	    	fw = (Firework) p.getWorld().spawnEntity(p.getLocation(),  CoreReflection.getEntityType("FIREWORK_ROCKET"));
	    }else {
	    	fw = (Firework) p.getWorld().spawnEntity(p.getLocation(),  CoreReflection.getEntityType("FIREWORK"));
	    }
		
        FireworkMeta fwm = fw.getFireworkMeta();

        //random
        Random r = new Random();

        //sets type
        int rt = r.nextInt(5) + 1;
        Type type = Type.BALL;
        if (rt == 1) type = Type.BALL;
        if (rt == 2) type = Type.BALL_LARGE;
        if (rt == 3) type = Type.BURST;
        if (rt == 4) type = Type.CREEPER;
        if (rt == 5) type = Type.STAR;

        //colors
        //To be Added
        int a = r.nextInt(256);
        int b = r.nextInt(256);
        int g = r.nextInt(256);
        Color c1 = Color.fromRGB(a, g, b);

        a = r.nextInt(256);
        b = r.nextInt(256);
        g = r.nextInt(256);
        Color c2 = Color.fromRGB(a, g, b);


        //effect
        FireworkEffect effect = FireworkEffect.builder().flicker(r.nextBoolean()).withColor(c1).withFade(c2).with(type).trail(r.nextBoolean()).build();

        //applied effects
        fwm.addEffect(effect);

        //random power! moar sulphur!
        int rp = r.nextInt(2) + 1;
        fwm.setPower(rp);

        //aaaaaand set it
        fw.setFireworkMeta(fwm);
        
	}
	
	
	public static void forFirework(final Player p,JavaPlugin plugin){
		for(int i=0;i<5;i++){
			int m = i*10;
			plugin.getServer().getScheduler().scheduleSyncDelayedTask(plugin, new Runnable() {
				  public void run() {
					  fireword(p);
				  }
				}, m);
		}
		
	}
	
	
	public static void executeCommands(Player p,List<String> c,SuperCredits plugin)
	{
	    if ((c != null) && (c.size() > 0))
	    {
	    	for(String s : c){
	    		CoreExecuteComands co = new CoreExecuteComands(p,s,plugin.getInstance(),AllString.prefix);
	    		co.execute();
	    	}
	    	
	    }
	}
	
	public static void getRewar(Player p,SuperCredits plugin){
		
		if(!plugin.configMysteryBox.isSet("reward")){
			 return;
		 }
		 ConfigurationSection section = plugin.configMysteryBox.getConfigurationSection("reward");
		 Set<String> key = section.getKeys(false);
		 int chances = 0;
		 for (String nodo : key){
			 ConfigurationSection nodos = section.getConfigurationSection(nodo);
			 chances = chances + nodos.getInt("chance");
		 }
		 //System.out.println("Total chances: "+chances);
		 Random rnd = new Random();
		 int ram = (int) (rnd.nextDouble() * chances + 0);
		 //System.out.println("Numero randon dentro del chances: "+ram);
		 int antc = 0;
		 int inic = 0;
		 for (String nodo : key){
			 ConfigurationSection nodos = section.getConfigurationSection(nodo);
			 antc = antc + nodos.getInt("chance");
			 //System.out.println("Rango del nodo "+nodo +": ("+ inic+","+antc+")");
			 if((ram >= inic) && (ram < antc)){
				 //System.out.println("El valor randon: "+ram +" esta dentro del intervalo del nodo"+nodo+" ("+ inic+","+antc+")");
				 if ((nodos.isSet("commands")) && (nodos.isList("commands"))) {
					List<String> cs = nodos.getStringList("commands");
					executeCommands(p,cs,plugin);
					String rw = nodos.getString("name");
					CoreTitles.sendTitles(p, 20, 50, 20, CoreVariables.replace(plugin.configMysteryBox.getString("mysterybox-title").replaceAll("<reward>", rw), p), CoreVariables.replace(plugin.configMysteryBox.getString("mysterybox-subtitle"),p));
			     }
				 break;
			 }
			 inic = inic + nodos.getInt("chance");
		 }
		 
	}
}
