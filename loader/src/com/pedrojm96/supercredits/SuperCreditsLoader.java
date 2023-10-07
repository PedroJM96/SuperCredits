package com.pedrojm96.supercredits;

import org.bukkit.plugin.java.JavaPlugin;

import com.pedrojm96.core.CoreLog;
import com.pedrojm96.core.CorePlugin;
import com.pedrojm96.core.libraryloader.CoreClassLoader;
import com.pedrojm96.core.libraryloader.CoreLoader;

public class SuperCreditsLoader extends JavaPlugin implements CorePlugin{


    private final CoreLoader plugin;
    public CoreLog log;
    
    public SuperCreditsLoader() {
    	this.log = new CoreLog(this,CoreLog.Color.BLUE);
    	CoreClassLoader loader = new CoreClassLoader(getClass().getClassLoader(), "supercredits-plugin.jarinjar" ,this.log);
		this.plugin = loader.instantiatePlugin("com.pedrojm96.supercredits.SuperCredits", CorePlugin.class, this);
		if(this.plugin==null) {
    		this.getServer().getPluginManager().disablePlugin(this);
    	}
    }
  
    @Override
    public void onLoad() {
        this.plugin.onLoad();
    }

    @Override
    public void onEnable() {
        this.plugin.onEnable();
    }

    @Override
    public void onDisable() {
        this.plugin.onDisable();
    }

	@Override
	public CoreLog getLog() {
		// TODO Auto-generated method stub
		return this.log;
	}

	@Override
	public JavaPlugin getInstance() {
		// TODO Auto-generated method stub
		return this;
	}
}
