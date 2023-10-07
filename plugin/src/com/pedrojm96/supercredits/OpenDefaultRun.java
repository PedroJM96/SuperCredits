package com.pedrojm96.supercredits;

import java.util.Random;

import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.scheduler.BukkitRunnable;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.CoreVariables;
import com.pedrojm96.core.effect.CoreParticleEffect;
import com.pedrojm96.core.effect.CoreSound;

public class OpenDefaultRun extends BukkitRunnable{

	
	private int step = 0;
	private int times = 0;
	private int time2 = 0;
	
	private ArmorStand armor_stand;
	
	private Location origenlocation;
	
	private String name;
	
	private Player player;
	
	private SuperCredits plugin;
	
	public OpenDefaultRun(SuperCredits plugin,Location location,ArmorStand armor_stand,Player player,String name) {
		this.plugin = plugin;
		this.armor_stand = armor_stand;
		this.origenlocation = location;
		this.name = name;
		this.player = player;
	}
	
	
	
	@SuppressWarnings("deprecation")
	@Override
	public void run() {
		// TODO Auto-generated method stub
		if(!plugin.rum.containsKey(name)) {
			if(plugin.configMysteryBox.getBoolean("mysterybox-hologram-enable")){
				
				armor_stand.setCustomName(CoreColor.colorCodes(plugin.configMysteryBox.getString("mysterybox-hologram")));
				armor_stand.setCustomNameVisible(true);
			}
			armor_stand.setHelmet(new ItemStack(Material.AIR));
			armor_stand.teleport(origenlocation.clone().add(0.5D, -0.7D, 0.5D));
			cancel();
			return;
		}
		
		
		//Cuando esta ca��endo la caja
		if(step <= 60){
			
			 CoreParticleEffect.ENCHANTMENT_TABLE.playAll(armor_stand.getEyeLocation(), 0, 0, 0, 2, 1);
			 CoreParticleEffect.REDSTONE.playAll(armor_stand.getEyeLocation(), 0, 0, 0, 2, 1);
			 
			 ParticleAnimation.NOTE.Spiral(armor_stand.getEyeLocation(), time2);
			 
			 armor_stand.teleport(armor_stand.getLocation().subtract(0.0D, 0.07D, 0.0D));
			 if(time2==0){
				 time2= 16;
			 }
			 time2 -=1;
		}
		
		//para reproducir el sonido de caida
		if (step <= 90){
			 if (times == 4)
	            {
					
				 armor_stand.getWorld().playSound(armor_stand.getLocation(), CoreSound.NOTE_BASS_GUITAR.load(), 1.0F, 0.7F);
				 
	            }
				
			 if (times == 8)
	            {
				 	armor_stand.getWorld().playSound(armor_stand.getLocation(), CoreSound.NOTE_BASS_GUITAR.load(), 1.0F, 0.7F);
				 	armor_stand.getWorld().playSound(armor_stand.getLocation(), CoreSound.NOTE_STICKS.load(), 1.0F, 1.0F);
				 
	              times = 0;
	            }
		 }
		
		//Cuando toco el vaul
		if (step == 70){
			 new BukkitRunnable()
	            {
	              int step3 = 0;
	              float pitch = 1.0F;
	              
	              public void run()
	              {
	                this.step3 += 1;
	                this.pitch = ((float)(this.pitch + 0.03D));
	                if (this.step3 <= 8) {
	                	armor_stand.getWorld().playSound(armor_stand.getLocation(), CoreSound.FIREWORK_TWINKLE2.load(), 1.0F, this.pitch);
	                	
	                } else {
	                  cancel();
	                }
	              }
	            }.runTaskTimer(plugin.getInstance(), 0L, 3L);
		}
		
		
		//Ocurre una explocion
		if (step == 120)
          {
			
			CoreParticleEffect.SMOKE_LARGE.playAll(armor_stand.getEyeLocation(), 0, 0, 0, 5, 1);
			
            for (int i = 0; i < 15; i++)
            {
            	CoreParticleEffect.EXPLOSION_NORMAL.playAll(armor_stand.getEyeLocation(), 0, 0, 0, 5, 1);
            	CoreParticleEffect.LAVA.playAll(armor_stand.getEyeLocation(), 0, 0, 0, 5, 1);
            }
            
            armor_stand.getWorld().playSound(armor_stand.getLocation(), CoreSound.EXPLODE.load(), 1.0F, 1.0F);

          }
		
		
		//Sonido secundario despues de la explocion
		if (step == 160){
			 
			armor_stand.getWorld().playSound(armor_stand.getLocation(), CoreSound.CHICKEN_EGG_POP.load(), 1.0F, 1.0F);
			
			  final Firework localFirework = (Firework)armor_stand.getWorld().spawn(armor_stand.getLocation().add(0.0D, 1.0D, 0.0D), Firework.class);
	          Random r = new Random();
	          int a = r.nextInt(256);
	          int b = r.nextInt(256);
	          int g = r.nextInt(256);
	          Color c1 = Color.fromRGB(a, g, b);
	          a = r.nextInt(256);
	          b = r.nextInt(256);
	          g = r.nextInt(256);
	          Color c2 = Color.fromRGB(a, g, b);
	          FireworkMeta localFireworkMeta = localFirework.getFireworkMeta();
	          localFireworkMeta.addEffect(FireworkEffect.builder().with(FireworkEffect.Type.BALL).flicker(false).trail(false).withColor(c1).withFade(c2).build());
	          localFirework.setFireworkMeta(localFireworkMeta);
	          plugin.getInstance().getServer().getScheduler().scheduleSyncDelayedTask(plugin.getInstance(), new Runnable() {
				  public void run() {
					  localFirework.detonate();
				  }
				}, 2L);
	          
		 }
		
		//Salen muchas particulas del vaul a esperar que termmine la animacuion
		if (step >= 160){
				CoreParticleEffect.EXPLOSION_NORMAL.playAll(armor_stand.getEyeLocation(), 0, 0, 0, 5, 1);
				CoreParticleEffect.CRIT.playAll(armor_stand.getEyeLocation(), 0, 0, 0, 2, 1);
		 }
		
		//se termina la animacion
		if(step >= 200){
			if(plugin.configMysteryBox.getBoolean("mysterybox-hologram-enable")){
				armor_stand.setCustomName(CoreVariables.replace(plugin.configMysteryBox.getString("mysterybox-hologram"), player));
				armor_stand.setCustomNameVisible(true);
			}
			armor_stand.setHelmet(new ItemStack(Material.AIR));
			armor_stand.teleport(origenlocation.clone().add(0.5D, -0.7D, 0.5D));
			plugin.rum.remove(name);
			
			armor_stand.getWorld().playSound(armor_stand.getLocation(), CoreSound.SUCCESSFUL_HIT.load(), 1.0F, 1.0F);
			
			
			Utils.getRewar(player,plugin);
			Utils.forFirework(player,plugin.getInstance());
			cancel();
		}
		
		step += 1;
		times += 1;
	}

}
