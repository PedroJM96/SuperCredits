package com.pedrojm96.supercredits;

import be.maximvdw.placeholderapi.PlaceholderAPI;
import be.maximvdw.placeholderapi.PlaceholderReplaceEvent;
import be.maximvdw.placeholderapi.PlaceholderReplacer;

public class MVdWPlaceholderAPI {

	public static void register(SuperCredits plugin) {
		PlaceholderAPI.registerPlaceholder(plugin.getInstance(), "supercredits_credits", new PlaceholderReplacer()  {  
			
			@Override
			public String onPlaceholderReplace(PlaceholderReplaceEvent e) {
				// TODO Auto-generated method stub
				return String.valueOf(plugin.getAPI().getCacheValue(e.getPlayer()));
			}
				
		});
		
	}
}
