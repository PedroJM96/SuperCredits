package com.pedrojm96.supercredits;

import com.pedrojm96.core.CoreConfig;

public class AllString {
	
	public static String prefix;
	public static String error_no_permission;
	public static String error_no_console;
	public static String use_command_pay;
	public static String error_no_register;
	public static String error_no_numb;
	public static String error_no_online;
	public static String error_pay_no_value;
	public static String value_added;
	public static String value_pay;
	public static String player_balance;
	public static String help_command_pay;
	public static String help_description_pay;
	public static String help_command_balance;
	public static String help_description_balance;
	public static String help_command_top;
	public static String help_description_top;
	public static String help_command_shop;
	public static String help_description_shop;
	public static String help_command_shops;
	public static String help_description_shops;
	public static String help_command_reload;
	public static String help_description_reload;
	public static String help_command_add;
	public static String help_description_add;
	public static String help_command_remove;
	public static String help_description_remove;
	public static String help_command_set;
	public static String help_description_set;
	public static String help_command_check;
	public static String help_description_check;
	public static String help_command_open;
	public static String help_description_open;
	public static String help_command_mysterybox_create;
	public static String help_description_mysterybox_create;
	public static String help_command_mysterybox_remove;
	public static String help_description_mysterybox_remove;
	public static String use_command_shop;
	public static String error_no_shop;
	public static String error_shop_no_permission;
	public static String player_top_format;
	public static String error_no_value;
	public static String reward_given;
	public static String error_claim_no_permission;
	public static String use_command_add;
	public static String use_command_set;
	public static String value_set;
	public static String use_command_remove;
	public static String value_remove;
	public static String use_command_check;
	public static String check_value;
	public static String use_command_open;
	public static String open_shop;
	
	public static String use_command_mysterybox_create;
	public static String use_command_mysterybox_remove;
	public static String error_no_chest;
	public static String error_already_mysterybox;
	public static String mysterybox_created;
	public static String mysterybox_remove;
	public static String error_no_mysterybox;
	public static String use_admin_command;
	public static String error_no_destroy_permission;
	public static String error_no_destroy_in_use;
	public static String error_no_world;
	
	public static String error_mysterybox_in_use;
	public static String error_already_mysterybox_name;
	
	public static String config_loaded;
	
	
	
	public static void load(CoreConfig config,CoreConfig messages) {
		prefix = config.getString("prefix");
		error_no_permission = messages.getString("error-no-permission");
		error_no_console = messages.getString("error-no-console");
		use_command_pay = messages.getString("use-command-pay");
		error_no_register = messages.getString("error-no-register");
		error_no_numb = messages.getString("error-no-numb");
		error_no_online = messages.getString("error-no-online");
		error_pay_no_value = messages.getString("error-pay-no-value");
		value_added = messages.getString("value-added");
		value_pay = messages.getString("value-pay");
		player_balance = messages.getString("player-balance");
		help_command_pay = messages.getString("help-command-pay");
		help_description_pay = messages.getString("help-description-pay");
		help_command_balance = messages.getString("help-command-balance");
		help_description_balance = messages.getString("help-description-balance");
		help_command_top = messages.getString("help-command-top");
		help_description_top = messages.getString("help-description-top");
		help_command_shop = messages.getString("help-command-shop");
		help_description_shop = messages.getString("help-description-shop");
		help_command_shops = messages.getString("help-command-shops");
		help_description_shops = messages.getString("help-description-shops");
		help_command_reload = messages.getString("help-command-reload");
		help_description_reload = messages.getString("help-description-reload");
		help_command_add = messages.getString("help-command-add");
		help_description_add = messages.getString("help-description-add");
		help_command_remove = messages.getString("help-command-remove");
		help_description_remove = messages.getString("help-description-remove");
		help_command_set = messages.getString("help-command-set");
		help_description_set = messages.getString("help-description-set");
		help_command_check = messages.getString("help-command-check");
		help_description_check = messages.getString("help-description-check");
		help_command_open = messages.getString("help-command-open");
		help_description_open = messages.getString("help-description-open");
		help_command_mysterybox_create = messages.getString("help-command-mysterybox-create");
		help_description_mysterybox_create = messages.getString("help-description-mysterybox-create");
		help_command_mysterybox_remove = messages.getString("help-command-mysterybox-remove");
		help_description_mysterybox_remove = messages.getString("help-description-mysterybox-remove");
		use_command_shop = messages.getString("use-command-shop");
		error_no_shop = messages.getString("error-no-shop");
		error_shop_no_permission = messages.getString("error-shop-no-permission");
		player_top_format = messages.getString("player-top-format");
		error_no_value = messages.getString("error-no-value");
		reward_given = messages.getString("reward-given");
		error_claim_no_permission = messages.getString("error-claim-no-permission");
		use_command_add = messages.getString("use-command-add");
		use_command_set = messages.getString("use-command-set");
		value_set = messages.getString("value-set");
		use_command_remove = messages.getString("use-command-remove");
		value_remove = messages.getString("value-remove");
		use_command_check = messages.getString("use-command-check");
		check_value = messages.getString("check-value");
		use_command_open = messages.getString("use-command-open");
		open_shop = messages.getString("open-shop");
		
		use_command_mysterybox_create = messages.getString("use-command-mysterybox-create");
		use_command_mysterybox_remove = messages.getString("use-command-mysterybox-remove");
		error_no_chest = messages.getString("error-no-chest");
		error_already_mysterybox = messages.getString("error-already-mysterybox");
		mysterybox_created = messages.getString("mysterybox-created");
		mysterybox_remove = messages.getString("mysterybox-remove");
		error_no_mysterybox = messages.getString("error-no-mysterybox");
		use_admin_command = messages.getString("use-admin-command");
		error_no_destroy_permission = messages.getString("error-no-destroy-permission");
		error_no_destroy_in_use = messages.getString("error-no-destroy-in-use");
		error_no_world = messages.getString("error-no-destroy-in-use");
		error_mysterybox_in_use = messages.getString("error-mysterybox-in-use");
		error_already_mysterybox_name = messages.getString("error-already-mysterybox-name");
		
		config_loaded = messages.getString("config-loaded");
	}
}
