package com.pedrojm96.supercredits;

import java.util.Collections;
import java.util.List;

import org.bukkit.OfflinePlayer;

import com.pedrojm96.core.data.CoreSQL;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;

public class SuperCreditsVaul
  implements Economy
{
	
	private SuperCredits plugin;
	
	public SuperCreditsVaul(SuperCredits plugin) {
		this.plugin = plugin;
	}
	
	
  public EconomyResponse bankBalance(String arg0)
  {
    return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Does not handle banks.");
  }
  
  public EconomyResponse bankDeposit(String arg0, double arg1)
  {
    return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Does not handle banks.");
  }
  
  public EconomyResponse bankHas(String arg0, double arg1)
  {
    return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Does not handle banks.");
  }
  
  public EconomyResponse bankWithdraw(String arg0, double arg1)
  {
    return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Does not handle banks.");
  }
  
  public EconomyResponse createBank(String arg0, String arg1)
  {
    return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Does not handle banks.");
  }
  
  public EconomyResponse createBank(String arg0, OfflinePlayer arg1)
  {
    return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Does not handle banks.");
  }
  
  public boolean createPlayerAccount(String arg0)
  {
    return true;
  }
  
  public boolean createPlayerAccount(OfflinePlayer arg0)
  {
    return true;
  }
  
  public boolean createPlayerAccount(String arg0, String arg1)
  {
    return true;
  }
  
  public boolean createPlayerAccount(OfflinePlayer arg0, String arg1)
  {
    return true;
  }
  
  public String currencyNamePlural()
  {
    return  plugin.config.getString("credits-name-plural");
  }
  
  public String currencyNameSingular()
  {
    return plugin.config.getString("credits-name-singular");
  }
  
  public EconomyResponse deleteBank(String arg0)
  {
    return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Does not handle banks.");
  }
  
  public EconomyResponse depositPlayer(String playerName, double amount)
  {
    int credits = (int)amount;
    EconomyResponse response = new EconomyResponse(amount,  plugin.getAPI().addValue(playerName, credits), EconomyResponse.ResponseType.SUCCESS, null);
    return response;
  }
  
  public EconomyResponse depositPlayer(OfflinePlayer arg0, double arg1)
  {
    return depositPlayer(arg0.getName(), arg1);
  }
  
  public EconomyResponse depositPlayer(String arg0, String arg1, double arg2)
  {
    return depositPlayer(arg0, arg2);
  }
  
  public EconomyResponse depositPlayer(OfflinePlayer arg0, String arg1, double arg2)
  {
    return depositPlayer(arg0.getName(), arg2);
  }
  
  public String format(double amount)
  {
    StringBuilder sb = new StringBuilder();
    int points = (int)amount;
    sb.append(points + " ");
    if (points == 1) {
      sb.append(currencyNameSingular());
    } else {
      sb.append(currencyNamePlural());
    }
    return sb.toString();
  }
  
  public int fractionalDigits()
  {
    return 0;
  }
  
  public double getBalance(String playerName)
  {
    return plugin.getAPI().getValue(playerName);
  }
  
  public double getBalance(OfflinePlayer arg0)
  {
    return getBalance(arg0.getName());
  }
  
  public double getBalance(String arg0, String arg1)
  {
    return getBalance(arg0);
  }
  
  public double getBalance(OfflinePlayer arg0, String arg1)
  {
    return getBalance(arg0);
  }
  
  public List<String> getBanks()
  {
    return Collections.emptyList();
  }
  
  public String getName()
  {
    return plugin.getInstance().getName();
  }
  
  public boolean has(String arg0, double arg1)
  {
    int current = plugin.getAPI().getValue(arg0);
    return current >= arg1;
  }
  
  public boolean has(OfflinePlayer arg0, double arg1)
  {
    return has(arg0.getName(),arg1);
  }
  
  public boolean has(String arg0, String arg1, double arg2)
  {
	  return has(arg0,arg2);
  }
  
  public boolean has(OfflinePlayer arg0, String arg1, double arg2)
  {
	  return has(arg0,arg2);
  }
  
  public boolean hasAccount(String playername)
  {
    boolean has = false;
    
    
    has = plugin.coreData.checkData(CoreSQL.WHERE("name:"+playername.toLowerCase()), "name");
    return has;
  }
  
  public boolean hasAccount(OfflinePlayer arg0)
  {
    return hasAccount(arg0.getName());
  }
  
  public boolean hasAccount(String arg0, String arg1)
  {
    return hasAccount(arg0);
  }
  
  public boolean hasAccount(OfflinePlayer arg0, String arg1)
  {
    return hasAccount(arg0.getName());
  }
  
  public boolean hasBankSupport()
  {
    return false;
  }
  
  public EconomyResponse isBankMember(String arg0, String arg1)
  {
    return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Does not handle banks.");
  }
  
  public EconomyResponse isBankMember(String arg0, OfflinePlayer arg1)
  {
    return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Does not handle banks.");
  }
  
  public EconomyResponse isBankOwner(String arg0, String arg1)
  {
    return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Does not handle banks.");
  }
  
  public EconomyResponse isBankOwner(String arg0, OfflinePlayer arg1)
  {
    return new EconomyResponse(0.0D, 0.0D, EconomyResponse.ResponseType.NOT_IMPLEMENTED, "Does not handle banks.");
  }
  
  public boolean isEnabled()
  {
    return plugin.getInstance().isEnabled();
  }
  
  public EconomyResponse withdrawPlayer(String playerName, double amount)
  {
    int credits = (int)amount;
    
    EconomyResponse response = new EconomyResponse(amount, plugin.getAPI().removeValue(playerName, credits), EconomyResponse.ResponseType.SUCCESS, null);
    return response;
  }
  
  public EconomyResponse withdrawPlayer(OfflinePlayer playerName, double amount)
  {
    return withdrawPlayer(playerName.getName(),amount);
  }
  
  public EconomyResponse withdrawPlayer(String arg0, String arg1, double arg2)
  {
    return withdrawPlayer(arg0, arg2);
  }
  
  public EconomyResponse withdrawPlayer(OfflinePlayer arg0, String arg1, double arg2)
  {
    return withdrawPlayer(arg0, arg2);
  }
}
