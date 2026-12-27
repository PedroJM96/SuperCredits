package com.pedrojm96.supercredits;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class CreditsChangeEvent extends Event {
    private static final HandlerList handlerList = new HandlerList();
    
    
    private int newAmount;
   
    private Player player;
    

    public CreditsChangeEvent(String name, int newAmount) {
        this.player = Bukkit.getPlayerExact(name);
    
        this.newAmount = newAmount;
    }
    
    public CreditsChangeEvent(Player player, int newAmount) {
        this.player = player;
     
        this.newAmount = newAmount;
    }

    @Override
    public HandlerList getHandlers() {
        return handlerList;
    }
 
    public int getNewBalance() {
        return this.newAmount;
    }

    /**
     * @deprecated Use {@link #getNewBalance()} instead.
     */
    @Deprecated
    public int getNewbBalance() {
        return getNewBalance();
    }
    
    public Player getPlayer() {
        return this.player;
    }

    public static HandlerList getHandlerList() {
        return handlerList;
    }
}
