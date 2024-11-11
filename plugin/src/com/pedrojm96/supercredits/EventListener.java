package com.pedrojm96.supercredits;

import java.util.HashMap;
import java.util.Set;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import com.pedrojm96.core.CoreColor;
import com.pedrojm96.core.CoreUtils;
import com.pedrojm96.core.CoreViaVersion;
import com.pedrojm96.core.data.CoreSQL;
import com.pedrojm96.core.inventory.menu.CoreMenu;
import com.pedrojm96.core.inventory.menu.CoreMenuItem;




public class EventListener implements Listener{
	
	private SuperCredits plugin;
	
	public EventListener(SuperCredits plugin) {
		this.plugin = plugin;
	}
	
	@EventHandler
	public void onPlayerJoin(PlayerJoinEvent e){
		String playerUUID = e.getPlayer().getUniqueId().toString();
		String playerName = e.getPlayer().getName().toLowerCase();
		new BukkitRunnable() {
			@Override
			public void run() {
				
				
				if(plugin.coreData.checkData(CoreSQL.WHERE("name:"+playerName.toLowerCase()), "name")) {
					HashMap<String, String> datas = plugin.coreData.get(CoreSQL.WHERE("name:"+playerName.toLowerCase()), "uuid","value");
					String dataUUID = datas.get("uuid");
					if(!playerUUID.equals(dataUUID)) {
						plugin.coreData.update(CoreSQL.WHERE("name:"+playerName.toLowerCase()), "uuid:"+playerUUID);
					}
					plugin.getAPI().cache.put(playerName.toLowerCase(), Integer.valueOf(datas.get("value")));
				}else if(plugin.coreData.checkData(CoreSQL.WHERE("uuid:"+playerUUID), "uuid")) {
					plugin.coreData.update(CoreSQL.WHERE("uuid:"+playerUUID), "name:"+playerName.toLowerCase());
					plugin.getAPI().cache.put(playerName.toLowerCase(), plugin.getAPI().getValue(playerName));
				}else {
					plugin.coreData.insert("name:"+playerName.toLowerCase(),"uuid:"+playerUUID,"value:"+plugin.config.getInt("default-balance"),"time:"+System.currentTimeMillis());
					plugin.getAPI().cache.put(playerName.toLowerCase(), plugin.config.getInt("default-balance"));
				}
			}
		}.runTask(plugin.getInstance());
		
		
		
		
	}
	
	@EventHandler
	public void onPlayerQuit(PlayerQuitEvent e){
		String playerName = e.getPlayer().getName().toLowerCase();
		
		for(String nodo : plugin.rum.keySet() ) {
			
			if(plugin.rum.get(nodo).equalsIgnoreCase(e.getPlayer().getName())) {
				
				plugin.rum.remove(nodo);
				break;
			}
		}


		new BukkitRunnable() {
			@Override
			public void run() {
				if(plugin.getAPI().cache.containsKey(playerName.toLowerCase())) {
					plugin.getAPI().cache.remove(playerName.toLowerCase());
				}
			}
		}.runTask(plugin.getInstance());
	}
	/**
	  * To activate the menus.
	  * "menu" config.yml
	  * "list" menus.yml
	  * 
	  * Para ejecutar los comandos internos del menu.
	  * 
	  * @param e
	  */
	 @EventHandler
	 public void onMenuClick(InventoryClickEvent e)
	 {
		 if(e.isCancelled()){
			 return;
		 }
		  
		 for(String menu : plugin.menus.keySet()){
			 CoreMenu m = plugin.menus.get(menu);
			 Player p = (Player) e.getWhoClicked();
			 if (CoreUtils.getTitleInventory(e).equals(CoreColor.colorCodes(m.getName()))){
				 ItemStack itemInHand = e.getCurrentItem();
				 if(itemInHand == null){
					 break;
				 }
				 e.setCancelled(true);
				 
				 for (CoreMenuItem item : m.items){
					 if (item.like(itemInHand,e.getSlot(),p))
					 {
						 if(item.isCommand()){
		    					
							 if(item.getVersionCheck() && (CoreViaVersion.getApi()!= null)) {
								 int playerversion = CoreViaVersion.getPlayerClientVersion(p);
								 boolean vali=false;
								 for(String realversion : item.getVersionList()) {
									 int protocolversion = CoreViaVersion.getProtocolVersion(realversion);
									 if(protocolversion==playerversion) {
										 vali = true;
										 break;
									 }
								 }
								 if(vali) {
									 if(item.hasPerm(p)){
										 
											 int credits = plugin.getAPI().getCacheValue(p); 
											 if(credits >= item.getPrice() || item.getPrice() == 0){
												 
												 new BukkitRunnable() {
														@Override
														public void run() {
															plugin.getAPI().removeValue(p, item.getPrice());
														}
													}.runTask(plugin.getInstance());
												 
												 p.sendMessage(CoreColor.colorCodes(AllString.prefix+AllString.reward_given));
												 item.executeCommands(p,plugin.getInstance(),AllString.prefix);
												 if(plugin.config.getBoolean("firework")){
													 Utils.forFirework(p,plugin.getInstance());
												 }
												 if(plugin.config.getBoolean("Sound")){
					            						boolean mc18 = Bukkit.getBukkitVersion().split("-")[0].contains("1.8");
					                					boolean mc17 = Bukkit.getBukkitVersion().split("-")[0].contains("1.7");
					                					if(mc18 || mc17){
					            							p.playSound(p.getLocation(), Sound.valueOf("CLICK"), 2.0F, 2.0F);
					            						}else{
					            							p.playSound(p.getLocation(), Sound.valueOf("UI_BUTTON_CLICK"), 2.0F, 2.0F);
					            						}
					                					
					            						
					            						
												 }
												 
											 }else{
												 String creditsnameplural = plugin.config.getString("credits-name-plural");
												 p.sendMessage(CoreColor.colorCodes(AllString.prefix+AllString.error_no_value.replaceAll("<cre>", creditsnameplural)));
											 }
										 
									 }else{
										 p.sendMessage(CoreColor.colorCodes(AllString.prefix+AllString.error_claim_no_permission));
									 }
								 }else {
									 String versionformat = "";
									 for(String local : item.getVersionList()) {
										 versionformat = versionformat + local+" ";
									 }
									 p.sendMessage(CoreColor.colorCodes(item.getNoVersionMessage().replaceAll("<version>", versionformat)));
								 }
							 }else {
								 if(item.hasPerm(p)){
									 
									 int credits = plugin.getAPI().getCacheValue(p); 
									 if(credits >= item.getPrice() || item.getPrice() == 0){
										 new BukkitRunnable() {
												@Override
												public void run() {
													plugin.getAPI().removeValue(p, item.getPrice());
												}
											}.runTask(plugin.getInstance());
										 p.sendMessage(CoreColor.colorCodes(AllString.prefix+AllString.reward_given));
										 item.executeCommands(p,plugin.getInstance(),AllString.prefix);
										 if(plugin.config.getBoolean("firework")){
											 Utils.forFirework(p,plugin.getInstance());
										 }
										 if(plugin.config.getBoolean("Sound")){
			            						boolean mc18 = Bukkit.getBukkitVersion().split("-")[0].contains("1.8");
			                					boolean mc17 = Bukkit.getBukkitVersion().split("-")[0].contains("1.7");
			                					if(mc18 || mc17){
			            							p.playSound(p.getLocation(), Sound.valueOf("CLICK"), 2.0F, 2.0F);
			            						}else{
			            							p.playSound(p.getLocation(), Sound.valueOf("UI_BUTTON_CLICK"), 2.0F, 2.0F);
			            						}
			                					
			            						
			            						
										 }
										 
									 }else{
										 String creditsnameplural = plugin.config.getString("credits-name-plural");
										 p.sendMessage(CoreColor.colorCodes(AllString.prefix+AllString.error_no_value.replaceAll("<cre>", creditsnameplural)));
									 }
									 
								 }else{
									 p.sendMessage(CoreColor.colorCodes(AllString.prefix+AllString.error_claim_no_permission));
								 }
							 }
						 }
						 if(!item.kOpen()){
							 p.closeInventory();;
						 }
						 
						 break;
					 }
					
				 }
				 break;
			 }
		 }
		  
	 }
	 
	 
	 /**
	  * To activate the menus.
	  * "menu" config.yml
	  * "list" menus.yml
	  * 
	  * Cuando envia un mensage en chat vemos si es igual al comando de un menu.
	  * 
	  * @param e
	  */
	 @EventHandler(priority=EventPriority.HIGH)
	 public void onCommandMenu(PlayerCommandPreprocessEvent e){
		 if(e.isCancelled()){
				return;
		 }
		 if(!plugin.config.getBoolean("menu")) {
			 return;
		 }
		 
		 Player p = e.getPlayer();

		 for(String menu : plugin.menus.keySet()){
			 if(plugin.menus.get(menu).getCommands() != null && e.getMessage().equalsIgnoreCase("/"+ plugin.menus.get(menu).getCommands())){
				 e.setCancelled(true);
				 CoreMenu m = plugin.menus.get(menu);
				 
				 
				 if(m.getWorlds() != null ) {
			    	 boolean isworld =false;
					 for(String world : m.getWorlds()) {
						 if(world.equalsIgnoreCase(p.getWorld().getName())) {
							  isworld = true;
							  break;  
				    	  } 
					 }
					 if(!isworld) {
						 CoreColor.message(e.getPlayer(), AllString.prefix + AllString.error_no_world);
			    		 return; 
					 } 
			       }
				 
			      
			      if(m.getPerm() == null || m.getPerm() == ""){
			    	  if(m.getSound()!=null){
			    		 p.playSound(p.getLocation(), m.getSound(), 1.0F, 1.0F);
			    	  }
			    	  m.open(p);
			    	  break;
			      }
			      
			      if(!p.hasPermission(m.getPerm())){
			    	  e.getPlayer().sendMessage(AllString.prefix + AllString.error_no_permission);
			    	  break;
			      }
			      if(m.getSound()!=null){
			    	  p.playSound(p.getLocation(), m.getSound(), 1.0F, 1.0F);
			      }
			      m.open(p);
			      break;
			 }
		 }	
	 }
	 
	 
	 
	 @EventHandler
	  public void onPlayerInteractEvent(PlayerInteractEvent e)
	  {
		Player p = e.getPlayer();
		
		 if (e.getAction() == Action.RIGHT_CLICK_BLOCK){
			 if(!plugin.configMysteryBox.isSet("locations")){
				 return;
			 }
			 
			 Material bl = e.getClickedBlock().getLocation().getBlock().getType();
			 if(!(bl == Material.CHEST || bl == Material.ENDER_CHEST || bl == Material.TRAPPED_CHEST)){
					return;
				}
			 ConfigurationSection section = plugin.configMysteryBox.getConfigurationSection("locations");
			 
			 if(section == null) {
				 return;
			 }
			 
			 Set<String> key = section.getKeys(false);
			 for (String nodo : key){
				 Location loc = new Location(Bukkit.getServer().getWorld(plugin.configMysteryBox.getString("locations." + nodo + ".world")), plugin.configMysteryBox.getInt("locations." + nodo + ".x"), plugin.configMysteryBox.getInt("locations." + nodo + ".y"), plugin.configMysteryBox.getInt("locations." + nodo + ".z"));
				 Location local = new Location(e.getClickedBlock().getLocation().getWorld(), e.getClickedBlock().getLocation().getBlockX(), e.getClickedBlock().getLocation().getBlockY(), e.getClickedBlock().getLocation().getBlockZ());
				 if (local.equals(loc)){
					 e.setCancelled(true);
					 
					 if (!p.hasPermission("supercredits.player.mysterybox")){
						
						 CoreColor.message(p, AllString.prefix+AllString.error_claim_no_permission);
						 return;
					 }
					 if(plugin.rum.containsKey(nodo)) {
						 CoreColor.message(p, AllString.prefix+AllString.error_mysterybox_in_use);
						 return;
					 }
					 
					 int po = plugin.getAPI().getCacheValue(p);
					 int t = po - plugin.configMysteryBox.getInt("mysterybox-price");
					 
					 if(t < 0){
						 String cre =  plugin.config.getString("credits-name");
						 CoreColor.message(p, AllString.prefix+AllString.error_no_value.replaceAll("<cre>", cre));
						 return;
					 }
					 new BukkitRunnable() {
							@Override
							public void run() {
								plugin.getAPI().removeValue(p, plugin.configMysteryBox.getInt("mysterybox-price"));
							}
						}.runTask(plugin.getInstance());
					 
					 
					 String ani = plugin.configMysteryBox.getString("mysterybox-animacion");
					 switch(ani) {
					 case "DEFAULT":
						OpeningEffects.OpenDefault(local, p, nodo,plugin);
						
						break;
					 case "LAVA":
						OpeningEffects.OpenLava(local, p, nodo,plugin);
						
						break;
					 default:
						OpeningEffects.OpenDefault(local, p, nodo,plugin);
						
						break;
					 } 
					 
					 plugin.rum.put(nodo,p.getName());
					 break;
				 }
				 
				 
			 }
		 }
	  }
	 
	 
	 
	 @EventHandler
	 public void onBlockBreakEvent(BlockBreakEvent e) {
		 Player player = e.getPlayer();
		 if(!plugin.configMysteryBox.isSet("locations")){
			 return;
		 }
		 Material bl = e.getBlock().getType();
		 if(!(bl == Material.CHEST || bl == Material.ENDER_CHEST || bl == Material.TRAPPED_CHEST)){
					return;
		 }
		 ConfigurationSection section = plugin.configMysteryBox.getConfigurationSection("locations");
		 if(section == null) {
			 return;
		 }
		 
		 Set<String> key = section.getKeys(false);
		 for (String nodo : key){
			 Location loc = new Location(Bukkit.getServer().getWorld(plugin.configMysteryBox.getString("locations." + nodo + ".world")), plugin.configMysteryBox.getInt("locations." + nodo + ".x"), plugin.configMysteryBox.getInt("locations." + nodo + ".y"), plugin.configMysteryBox.getInt("locations." + nodo + ".z"));
			 Location local = new Location(e.getBlock().getLocation().getWorld(), e.getBlock().getLocation().getBlockX(), e.getBlock().getLocation().getBlockY(), e.getBlock().getLocation().getBlockZ());
			 if (local.equals(loc)){
				 if (!player.hasPermission("supercredits.admin")){
					 e.setCancelled(true);
					 CoreColor.message(player,AllString.prefix + AllString.error_no_destroy_permission);
					 return;
				 }
				 if(plugin.rum.containsKey(nodo)) {
					 e.setCancelled(true);
					 CoreColor.message(player,AllString.prefix + AllString.error_no_destroy_in_use);
					 return;
				 }
				 plugin.configMysteryBox.setNull("locations." +nodo);
				 plugin.configMysteryBox.silenSave();
				 for(Entity et: plugin.loc.get(nodo).getChunk().getEntities()){
					 if(et.getLocation().equals(plugin.loc.get(nodo).clone().add(0.5D, -0.7D, 0.5D))){
						 et.remove();
					 }
				 }
				 for(Integer ide : plugin.runblockid.get(nodo)) {
						if (ide != null) {
					    	Bukkit.getScheduler().cancelTask(ide.intValue());
					    }
				 }
				 plugin.loc.remove(nodo);
				 CoreColor.message(player, AllString.prefix+AllString.mysterybox_remove);
				 break;
			 }
				 
		 }
	 }
	
}
