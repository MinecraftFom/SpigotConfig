package com.fomdev.sconf.command;

import com.fomdev.sconf.api.ConfigAPI;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class CommandConfig {
    public static class ConfigCommand implements CommandExecutor {
        @Override
        public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
            switch (args.length) {
                case 1 -> {
                    switch (args[0]) {
                        case "list" -> {
                            for (String k : ConfigAPI.getEntries()) {
                                sender.sendMessage(ChatColor.AQUA + k);
                            }
                            return true;
                        }
                        case "reload" -> {
                            ConfigAPI.initConfig();
                            sender.sendMessage(ChatColor.YELLOW + "Successfully reloaded");
                            return true;
                        }
                        case "save" -> {
                            ConfigAPI.saveAllConfig();
                            sender.sendMessage(ChatColor.YELLOW + "Successfully saved");
                            return true;
                        }

                        default -> {
                            return false;
                        }
                    }
                }

                case 2 -> {
                    if (args[0].equals("create")) {
                        File file = new File("./config", args[1] + ".yml");
                        if (!file.exists()) {
                            try {
                                file.createNewFile();
                            } catch (IOException ignored) {

                            }
                        }

                        sender.sendMessage(ChatColor.YELLOW + "Successfully created @0.yml".replace("@0", args[1]));
                        return true;
                    }

                    return false;
                }

                case 3 -> {
                    if (args[0].equals("get")) {
                        Map<String, Object> map = ConfigAPI.getConfigs(args[1]);
                        if (map == null) {
                            sender.sendMessage(ChatColor.RED + "Config not found");
                            return true;
                        }

                        Object value = map.get(args[2]);
                        String type = ChatColor.YELLOW + switch (value) {
                            case Boolean b -> "(BOOL)    ";
                            case Byte b -> "(BYTE)    ";
                            case Double v -> "(DOUBLE)  ";
                            case Float v -> "(FLOAT)   ";
                            case Integer i -> "(INT)     ";
                            case Long l -> "(LONG)    ";
                            case Short i -> "(SHORT)   ";
                            case String s -> "(STRING)  ";
                            case null, default -> "(UNKNOWN) ";
                        };

                        sender.sendMessage(type + ChatColor.GOLD + value.toString());
                        return true;
                    }

                    return false;
                }

                case 5 -> {
                    if (args[0].equals("write")) {
                        Class<?> type;
                        switch (args[3]) {
                            case "bool" -> {
                                type = Boolean.class;
                                break;
                            }

                            case "byte" -> {
                                type = Byte.class;
                                break;
                            }

                            case "double" -> {
                                type = Double.class;
                                break;
                            }

                            case "float" -> {
                                type = Float.class;
                                break;
                            }

                            case "int" -> {
                                type = Integer.class;
                                break;
                            }

                            case "long" -> {
                                type = Long.class;
                                break;
                            }

                            case "short" -> {
                                type = Short.class;
                                break;
                            }

                            case "string" -> {
                                type = String.class;
                                break;
                            }

                            default -> {
                                return false;
                            }
                        }

                        Object value = type.equals(Boolean.class)? (args[4].equals("true")? true: args[4].equals("false")? false: null): type.cast(args[4]);
                        ConfigAPI.setConfigFor(args[1], args[2], value);
                        sender.sendMessage(ChatColor.YELLOW + "Successfully set config");
                        return true;
                    }

                    return false;
                }

                default -> {
                    return false;
                }
            }
        }
    }

    public static class ConfigCompletion implements TabCompleter {
        @Override
        public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
            switch (args.length) {
                case 1 -> {
                    return List.of("create", "get", "list", "reload", "save", "write");
                }
                case 2 -> {
                    return args[0].equals("get") || args[0].equals("write")? new ArrayList<>(ConfigAPI.getEntries()): Collections.emptyList();
                }
                case 3 -> {
                    Map<String, Object> map = ConfigAPI.getConfigs(args[1]);

                    return args[0].equals("get") || args[0].equals("write")? new ArrayList<>(map.keySet()): Collections.emptyList();
                }
                case 4 -> {
                    return args[0].equals("write")? List.of("bool", "byte", "double", "float", "int", "long", "short", "string"): Collections.emptyList();
                }
                case 5 -> {
                    return args[0].equals("write") && args[3].equals("bool")? List.of("true", "false"): Collections.emptyList();
                }
                default -> {
                    return Collections.emptyList();
                }
            }
        }
    }
}