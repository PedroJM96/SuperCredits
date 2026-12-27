package com.pedrojm96.supercredits;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.bstats.bukkit.Metrics;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import com.pedrojm96.core.CoreConfig;
import com.pedrojm96.core.CoreLog;
import com.pedrojm96.core.CorePlayerPoints;
import com.pedrojm96.core.CorePlugin;
import com.pedrojm96.core.CoreSpigotUpdater;
import com.pedrojm96.core.CoreVariables;
import com.pedrojm96.core.CoreVault;
import com.pedrojm96.core.CoreViaVersion;
import com.pedrojm96.core.command.CoreCommands;
import com.pedrojm96.core.data.CoreMySQL;
import com.pedrojm96.core.data.CoreMySQLConnection;
import com.pedrojm96.core.data.CoreSQL;
import com.pedrojm96.core.data.CoreSQLite;
import com.pedrojm96.core.data.CoreSQLiteConnection;
import com.pedrojm96.core.effect.CoreParticleCompat;
import com.pedrojm96.core.inventory.menu.CoreMenu;
import com.pedrojm96.core.libraryloader.CoreLoader;
import com.pedrojm96.core.libraryloader.CoreURLClassLoader;
import com.pedrojm96.core.libraryloader.CoreURLClassLoaderHelper;
import com.pedrojm96.core.libraryloader.LibraryLoader;
import com.pedrojm96.supercredits.hook.VaultEconomyBridge;
import com.pedrojm96.supercredits.storage.CreditsStorage;
import com.pedrojm96.supercredits.storage.SqlCreditsStorage;
import com.pedrojm96.supercredits.subcommands.AdminCommandsAdd;
import com.pedrojm96.supercredits.subcommands.AdminCommandsCheck;
import com.pedrojm96.supercredits.subcommands.AdminCommandsHelp;
import com.pedrojm96.supercredits.subcommands.AdminCommandsMysteryBox;
import com.pedrojm96.supercredits.subcommands.AdminCommandsOpen;
import com.pedrojm96.supercredits.subcommands.AdminCommandsReload;
import com.pedrojm96.supercredits.subcommands.AdminCommandsRemove;
import com.pedrojm96.supercredits.subcommands.AdminCommandsSet;
import com.pedrojm96.supercredits.subcommands.PlayerCommandsBalance;
import com.pedrojm96.supercredits.subcommands.PlayerCommandsHelp;
import com.pedrojm96.supercredits.subcommands.PlayerCommandsPay;
import com.pedrojm96.supercredits.subcommands.PlayerCommandsShop;
import com.pedrojm96.supercredits.subcommands.PlayerCommandsShops;
import com.pedrojm96.supercredits.subcommands.PlayerCommandsTop;



public class SuperCredits implements CoreLoader{
	
	public CoreLog log;
	public CoreConfig config;
	public CoreConfig configMessages;
	public CoreConfig configShops;
	public CoreConfig configMysteryBox;
	public CoreSQL coreData;
	public CreditsStorage storage;
	public boolean mysql;
	private BukkitTask syncTask;
	
	
	public Map<String, CoreMenu> menus = new HashMap<String, CoreMenu>();
	/**
	 * Lista de ubicaciones de las cajas misteriosas, se usas para hacer las animaciones de las particulas de las cajas estaticas.
	 */
	public Map<String, Location> loc =  new HashMap<String, Location>();
	public Map<String, List<Integer>> runblockid =  new HashMap<String,  List<Integer>>();
	/**
	 * Lista de cajas misteriosas ejecutamndo la animacion de entrga de premios.
	 */
	
	public Map<String, String> rum =  new HashMap<String,  String>();
	
	
	
	
	public SCAPI api;
	
	public final JavaPlugin instance;
	public final CorePlugin loader;
	public  static SuperCredits plugin;
	private final CoreURLClassLoaderHelper classPathAppender;
	
	
	
	public SuperCredits(CorePlugin loader) {
		this.loader = loader;
        this.instance = loader.getInstance();
        this.log = loader.getLog();
        this.classPathAppender = new CoreURLClassLoader(getClass().getClassLoader());
        //this.classPathAppender = new JarInJarClassPathAppender(getClass().getClassLoader());
    }
	
	
	public void banner() {
		this.log.line();
		this.log.println(" _____                       _____              _ _ _       ");
		this.log.println("/  ___|                     /  __ \\            | (_) |      ");
		this.log.println("\\ `--. _   _ _ __   ___ _ __| /  \\/_ __ ___  __| |_| |_ ___ ");
		this.log.println(" `--. \\ | | | '_ \\ / _ \\ '__| |   | '__/ _ \\/ _` | | __/ __|");
		this.log.println("/\\__/ / |_| | |_) |  __/ |  | \\__/\\ | |  __/ (_| | | |_\\__ \\");
		this.log.println("\\____/ \\__,_| .__/ \\___|_|   \\____/_|  \\___|\\__,_|_|\\__|___/");
		this.log.println("            | |                                             ");
		this.log.println("            |_|                                             ");
		this.log.line();
		
	}
	
	public void loadDependencies() {
		 this.log.info("Loading Libraries...");
		 LibraryLoader lib = new LibraryLoader(this.classPathAppender, this.log,this.loader);
		 try {
			  lib.loadLib( "commons-lang", "commons-lang", "2.6");
			  lib.loadLib( "commons-codec", "commons-codec", "1.15");
			  lib.loadLib( "com.google.code.gson", "gson", "2.9.0");
		      lib.loadLib( "org.slf4j", "slf4j-api", "1.7.25");
		      lib.loadLib( "org.slf4j", "slf4j-simple", "1.7.25");
		      lib.loadLib( "com.zaxxer", "HikariCP", "4.0.3");
		 } catch (IOException e) {
		      e.printStackTrace();
		 } 	
    }
	
	
	
	
	public void onEnable() {
		plugin = this;
		this.log = this.loader.getLog();
		banner();
		log.info("SuperCredits v" + this.instance.getDescription().getVersion() + " is being loaded...");
		log.info("Plugin Create by PedroJM96.");
		loadDependencies();
		
		this.getInstance().getServer().getPluginManager().registerEvents(new EventListener(this), this.getInstance());
		/******************************************************************************************************************
		 *                                      Carga de configuracion                                                    *
		 ******************************************************************************************************************/
		this.log.info("Loading configuration...");
		this.config = new CoreConfig(this.getInstance(),"config",this.log,this.getInstance().getResource("config.yml"),true);
		log.seDebug(this.config.getBoolean("debug"));
		if(this.config.contains("dataStorage.type")) {
			this.config.set("data-storage.type", this.config.getString("dataStorage.type"));
			this.config.set("data-storage.host", this.config.getString("dataStorage.host"));
			this.config.set("data-storage.port", this.config.getInt("dataStorage.port"));
			this.config.set("data-storage.database", this.config.getString("dataStorage.database"));
			this.config.set("data-storage.username", this.config.getString("dataStorage.username"));
			this.config.set("data-storage.password", this.config.getString("dataStorage.password"));
			this.config.setNull("dataStorage");
			this.config.silenSave();
		}
		
		loadMessages();
		AllString.load(this.config, this.configMessages);
		this.configShops = new CoreConfig(this.getInstance(),"shops",this.log,this.getInstance().getResource("shops.yml"),false);
		loadMenus();
		this.configMysteryBox = new CoreConfig(this.getInstance(),"mysterybox",this.log,this.getInstance().getResource("mysterybox.yml"),false);
		//Se obyiene el comando principal personalizado de la configuracion....
		List<String> cmds = new ArrayList<String>();
		if(config.isSet("aliases")){
			cmds.addAll(config.getStringList("aliases"));
		}
		//Comando principal personalizado....
		PlayerCommand cm = new PlayerCommand(config.getString("command"),cmds ,this);
		//Se a�aden la lista de sub comandos de comando princepal personalisado cred
		cm.addSubCommand(Arrays.asList("help","ayuda","?"), new PlayerCommandsHelp(this));
		cm.addSubCommand(Arrays.asList("pay"), new PlayerCommandsPay(this));
		cm.addSubCommand(Arrays.asList("balance","bal","me","value"), new PlayerCommandsBalance(this));
		cm.addSubCommand(Arrays.asList("shop","tienda"), new PlayerCommandsShop(this));
		cm.addSubCommand(Arrays.asList("shops","tiendas"), new PlayerCommandsShops(this));
		cm.addSubCommand(Arrays.asList("top"), new PlayerCommandsTop(this));
		 
		//Se a�ade el comando princelpal personalisado al cargador de eventos
		CoreCommands.registerCommand(cm, this.loader);
		 
		//Comando principal supercredits
		AdminCommand ac = new AdminCommand(this);
		//se a�aden todos los sub comandos.
		ac.addSubCommand(Arrays.asList("help","ayuda","?"), new AdminCommandsHelp(this));
		ac.addSubCommand(Arrays.asList("add","give"), new AdminCommandsAdd(this));
		ac.addSubCommand(Arrays.asList("set"), new AdminCommandsSet(this));
		ac.addSubCommand(Arrays.asList("remove","delete"), new AdminCommandsRemove(this));
		ac.addSubCommand(Arrays.asList("see","check"), new AdminCommandsCheck(this));
		ac.addSubCommand(Arrays.asList("open"), new AdminCommandsOpen(this));
		ac.addSubCommand(Arrays.asList("mysterybox"), new AdminCommandsMysteryBox(this));
		ac.addSubCommand(Arrays.asList("reload"), new AdminCommandsReload(this));
		//se a�ade el comando principal al ejecutor de comandos.
		CoreCommands.registerCommand(ac, this.loader);
		
		if(this.config.getString("data-storage.type").equalsIgnoreCase("mysql")) {
			this.mysql = true;
			CoreMySQLConnection coreConnection = new CoreMySQLConnection(
					this.loader,
					this.config.getString("data-storage.host"),
					this.config.getInt("data-storage.port"),
					this.config.getString("data-storage.database"),
					this.config.getString("data-storage.username"),
					this.config.getString("data-storage.password"),
					false);
			this.coreData = new CoreMySQL(coreConnection, "supercredits");
		}else {
			this.mysql = false;
			CoreSQLiteConnection coreConnection = new CoreSQLiteConnection(this.loader);
			this.coreData = new CoreSQLite(coreConnection, "supercredits");
		}
		this.storage = new SqlCreditsStorage(this.log, this.coreData, "supercredits", this.mysql);
		if(!this.storage.initialize()) {
			log.error("Failed to initialize SuperCredits database storage.");
		}
		
		api = new SCAPI(this);
		if(this.mysql) {
			this.syncTask = Utils.rundatasql(this);
		}
		
		
		
		CoreVariables.iniUcode();
		if(CoreVault.isVaultPresent()) {
			if(config.getBoolean("vault")) {
				try {
					VaultEconomyBridge.registerEconomy(this);
				} catch (NoClassDefFoundError e) {
					log.debug("Vault API not available to register SuperCredits economy provider: " + e.getMessage());
				} catch (RuntimeException e) {
					log.debug("Failed to register SuperCredits Vault economy provider.", e);
				}
			}
			CoreVault.setupAll();
			CoreVault.hookCoreServices();
			if(CoreVault.hasPermissions()) {
				log.alert("Hooked Vault Permissions");
			}
			if(CoreVault.hasChat()) {
				log.alert("Hooked Vault Chat");
			}
			if(CoreVault.hasEconomy()) {
				log.alert("Hooked Vault economy");
			}
		}
		if(CorePlayerPoints.setup()) {
			CorePlayerPoints.hookCoreServices();
			log.alert("Hooked PlayerPoints");
		}
		if(Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")){
			log.alert("Hooked PlaceholderAPI");
			CoreVariables.placeholderAPI(true);
			new PlaceholderApiExpansion(this).register();
		}
		if(CoreViaVersion.Setup()) {
			log.alert("Hooked ViaVersion");
			
		}
		
		loadMysteryBoxes();
		@SuppressWarnings("unused")
		Metrics metrics = new Metrics(this.getInstance(),474);
		checkForUpdates();
		 
		this.log.line();
		
	}

	public void loadMysteryBoxes() {
		CoreParticleCompat.cancelAll();
		this.loc.clear();
		this.runblockid.clear();
		if (configMysteryBox != null && configMysteryBox.isSet("locations") && configMysteryBox.getConfigurationSection("locations") != null) {
			ConfigurationSection section = configMysteryBox.getConfigurationSection("locations");
			Set<String> key = section.getKeys(false);
			for (String nodo : key) {
				String worldName = configMysteryBox.getString("locations." + nodo + ".world");
				org.bukkit.World world = (worldName != null) ? Bukkit.getServer().getWorld(worldName) : null;
				if (world == null) {
					log.alert("MysteryBox '" + nodo + "' references unknown world: " + worldName);
					continue;
				}
				Location boxLoc = new Location(
						world,
						configMysteryBox.getInt("locations." + nodo + ".x"),
						configMysteryBox.getInt("locations." + nodo + ".y"),
						configMysteryBox.getInt("locations." + nodo + ".z"));
				this.loc.put(nodo, boxLoc);
				this.runblockid.put(nodo, Arrays.asList(
						CoreParticleCompat.playCircle(this.getInstance(), boxLoc, 2, 10, "PORTAL"),
						CoreParticleCompat.playCircle(this.getInstance(), boxLoc, 1.5, 10, "LAVA")));
			}
		}
	}
	
	
	public SCAPI getAPI() {
		return api;
	}

	public CreditsStorage getStorage() {
		return this.storage;
	}
	
	public void checkForUpdates() {
		if(config.getBoolean("update-check")){
			new BukkitRunnable() {
				@Override
				public void run() {
					CoreSpigotUpdater updater = new CoreSpigotUpdater(instance, 31074);
		        	try {
		                if (updater.checkForUpdates()) {
		                	log.alert("An update was found! for SuperCredits. Please update to recieve latest version. download: " + updater.getResourceURL());
		                }	
		            } catch (Exception e) {
		            	
		            	log.error("Failed to check for a update on spigot.");
		            }
				}
        		
        	}.runTaskAsynchronously(this.getInstance());
        	
        	
        } 
    }
	
	public void loadMenus(){
		menus = new HashMap<String, CoreMenu>();
		Set<String> keymenu =  configShops.getKeys(false);
		for (String nodomenu : keymenu){
			ConfigurationSection sectionmenu = configShops.getConfigurationSection(nodomenu);
			CoreMenu menu = new CoreMenu(sectionmenu.getString("settings-name"),sectionmenu.getConfigurationSection("items"),this.loader);
			menu.setPerm(sectionmenu.getString("settings-permission"));
			menu.setRows(sectionmenu.getInt("settings-rows"));
			menu.setCommands(sectionmenu.getString("settings-open-commands"));
			menu.setSound(sectionmenu.getString("settings-open-sound"));
			menu.setWorld(sectionmenu.getString("settings-world"));
			menu.setGlassEnable(sectionmenu.getBoolean("settings-glass-enable"));
			menu.setGlasscolor(sectionmenu.getInt("settings-glass-color"));
			menu.load("https://pedrojm96.com/minecraft-plugin/supercredits/sc-shops-yml/");
			menus.put(nodomenu, menu);
		}
		
	}
	
	
	public void loadMessages(){
		String m = config.getString("messages");
		switch(m.toUpperCase()){
		case "EN":
			this.configMessages = new CoreConfig(this.getInstance(),"messages_EN",this.log,this.getInstance().getResource("messages_EN.yml"),true);
			break;
		case "ES":
			this.configMessages = new CoreConfig(this.getInstance(),"messages_ES",this.log,this.getInstance().getResource("messages_ES.yml"),true);
			break;
		default:
			this.configMessages = new CoreConfig(this.getInstance(),"messages_EN",this.log,this.getInstance().getResource("messages_EN.yml"),true);
			break;
		}
	}



	public CoreLog getLog() {
		// TODO Auto-generated method stub
		return this.log;
	}



	public JavaPlugin getInstance() {
		// TODO Auto-generated method stub
		return this.instance;
	}
	
	
	public void onDisable() {
		CoreParticleCompat.cancelAll();
		if(this.syncTask != null) {
			this.syncTask.cancel();
			this.syncTask = null;
		}
		this.rum.clear();
		this.loc.clear();
		this.runblockid.clear();
		if(this.storage != null) {
			this.storage.close();
		} else if(this.coreData != null) {
			this.coreData.close();
		}
		if(CoreVault.isVaultPresent() && this.config != null && this.config.getBoolean("vault")) {
			try {
				VaultEconomyBridge.unregisterEconomy();
			} catch (NoClassDefFoundError | RuntimeException ignored) {
				// Vault unavailable during shutdown.
			}
		}
		CorePlayerPoints.reset();
		CoreVault.reset();
    }


	@Override
	public void onLoad() {
		// TODO Auto-generated method stub
		
	}
	
}
