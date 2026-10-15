# Builds an LP storage hall east (+X) of the executing position: sorted chest storage plus request, crafting, smelting and supply on one network. Stand on open ground, face south, away from the build stations.
fill ~-1 ~ ~-1 ~32 ~4 ~6 air
fill ~-1 ~-1 ~-1 ~32 ~-1 ~6 smooth_stone
execute positioned ~-1 ~-1 ~-1 run kill @e[type=item,dx=34,dy=6,dz=8]

# Input: module upgrade on the chassis gives the extractor its own slots (4 action speed, 1 stack extraction); it empties the chest onto the network.
setblock ~ ~ ~2 chest{Items:[{Slot:0b,id:"minecraft:cobblestone",count:64},{Slot:1b,id:"minecraft:dirt",count:64},{Slot:2b,id:"minecraft:sand",count:32},{Slot:3b,id:"minecraft:gravel",count:32},{Slot:4b,id:"minecraft:iron_ingot",count:32},{Slot:5b,id:"minecraft:gold_ingot",count:16},{Slot:6b,id:"minecraft:diamond",count:8},{Slot:7b,id:"minecraft:emerald",count:8},{Slot:8b,id:"minecraft:oak_log",count:32},{Slot:9b,id:"minecraft:birch_log",count:16},{Slot:10b,id:"minecraft:redstone",count:32},{Slot:11b,id:"minecraft:raw_iron",count:8},{Slot:12b,id:"minecraft:raw_copper",count:8},{Slot:13b,id:"minecraft:wheat_seeds",count:16},{Slot:14b,id:"minecraft:bone",count:8},{Slot:15b,id:"logisticspipes:pipe_basic",count:16},{Slot:16b,id:"logisticspipes:module_item_sink",count:4},{Slot:17b,id:"minecraft:iron_sword",count:1,components:{"minecraft:enchantments":{levels:{"minecraft:sharpness":3}}}},{Slot:18b,id:"minecraft:diamond_pickaxe",count:1,components:{"minecraft:enchantments":{levels:{"minecraft:efficiency":2}}}}]}
setblock ~ ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_chassis_mk2",upgradeManager:{UpgradeInventory_items:[{index:0,id:"logisticspipes:upgrade_module_upgrade",count:1}]},"chassisUpgradeManagers.listSize":2,"chassisUpgradeManagers.listItem.0":{ModuleUpgradeInventory_itemsCount:2,ModuleUpgradeInventory_items:[{index:0,id:"logisticspipes:upgrade_action_speed",count:4},{index:1,id:"logisticspipes:upgrade_item_stack_extraction",count:1}]},"modules.listSize":1,"modules.listItem.0":{"slotted_module.slot":0,"slotted_module.name":"extractor"}}
setblock ~ ~ ~4 logisticspipes:power_junction
setblock ~ ~ ~5 logisticspipes:creative_power_source
setblock ~1 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}

# Storage: every chest has a chassis Mk2 with a sink (where items go) and a provider (what requests can take).
setblock ~2 ~ ~2 chest
setblock ~2 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_chassis_mk2","modules.listSize":2,"modules.listItem.0":{"slotted_module.slot":0,"slotted_module.name":"item_sink",filterInvitemsCount:9,filterInvitems:[{index:0,id:"minecraft:cobblestone",count:1},{index:1,id:"minecraft:dirt",count:1},{index:2,id:"minecraft:sand",count:1},{index:3,id:"minecraft:gravel",count:1}]},"modules.listItem.1":{"slotted_module.slot":1,"slotted_module.name":"provider"}}
setblock ~3 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}
setblock ~4 ~ ~2 chest
setblock ~4 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_chassis_mk2","modules.listSize":2,"modules.listItem.0":{"slotted_module.slot":0,"slotted_module.name":"item_sink_oredict","listSize":2,"listItem.0":"c:ingots","listItem.1":"c:gems"},"modules.listItem.1":{"slotted_module.slot":1,"slotted_module.name":"provider"}}
setblock ~5 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}
setblock ~6 ~ ~2 chest
setblock ~6 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_chassis_mk2","modules.listSize":2,"modules.listItem.0":{"slotted_module.slot":0,"slotted_module.name":"item_sink_oredict","listSize":2,"listItem.0":"minecraft:logs","listItem.1":"minecraft:planks"},"modules.listItem.1":{"slotted_module.slot":1,"slotted_module.name":"provider"}}
setblock ~7 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}
setblock ~8 ~ ~2 chest
setblock ~8 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_chassis_mk2","modules.listSize":2,"modules.listItem.0":{"slotted_module.slot":0,"slotted_module.name":"enchantment_sink"},"modules.listItem.1":{"slotted_module.slot":1,"slotted_module.name":"provider"}}
setblock ~9 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}
setblock ~10 ~ ~2 chest
setblock ~10 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_chassis_mk2","modules.listSize":2,"modules.listItem.0":{"slotted_module.slot":0,"slotted_module.name":"item_sink_mod","listSize":1,"listItem.0":"Logistic Pipes 2"},"modules.listItem.1":{"slotted_module.slot":1,"slotted_module.name":"provider"}}
setblock ~11 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}
setblock ~12 ~ ~2 chest{Items:[{Slot:0b,id:"minecraft:redstone",count:1}]}
setblock ~12 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_chassis_mk2","modules.listSize":2,"modules.listItem.0":{"slotted_module.slot":0,"slotted_module.name":"item_sink_polymorphic"},"modules.listItem.1":{"slotted_module.slot":1,"slotted_module.name":"provider"}}
setblock ~13 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}
setblock ~14 ~ ~2 chest
setblock ~14 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_chassis_mk2","modules.listSize":2,"modules.listItem.0":{"slotted_module.slot":0,"slotted_module.name":"item_sink",defaultdestination:1b},"modules.listItem.1":{"slotted_module.slot":1,"slotted_module.name":"provider"}}
setblock ~15 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}

# Request table: right-click to browse and order everything stored or craftable.
setblock ~16 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_request_table"}
setblock ~17 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}

# Crafting: logs -> planks -> sticks, planks -> chest, iron + sticks -> iron pickaxe.
setblock ~18 ~ ~2 logisticspipes:crafting_table{matrixitemsCount:9,matrixitems:[{index:0,id:"minecraft:oak_log",count:1}]}
setblock ~18 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_crafting",dummyInvitemsCount:11,dummyInvitems:[{index:0,id:"minecraft:oak_log",count:1},{index:9,id:"minecraft:oak_planks",count:4}]}
setblock ~19 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}
setblock ~20 ~ ~2 logisticspipes:crafting_table{matrixitemsCount:9,matrixitems:[{index:1,id:"minecraft:oak_planks",count:1},{index:4,id:"minecraft:oak_planks",count:1}]}
setblock ~20 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_crafting",dummyInvitemsCount:11,dummyInvitems:[{index:1,id:"minecraft:oak_planks",count:1},{index:4,id:"minecraft:oak_planks",count:1},{index:9,id:"minecraft:stick",count:4}]}
setblock ~21 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}
setblock ~22 ~ ~2 logisticspipes:crafting_table{matrixitemsCount:9,matrixitems:[{index:0,id:"minecraft:oak_planks",count:1},{index:1,id:"minecraft:oak_planks",count:1},{index:2,id:"minecraft:oak_planks",count:1},{index:3,id:"minecraft:oak_planks",count:1},{index:5,id:"minecraft:oak_planks",count:1},{index:6,id:"minecraft:oak_planks",count:1},{index:7,id:"minecraft:oak_planks",count:1},{index:8,id:"minecraft:oak_planks",count:1}]}
setblock ~22 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_crafting",dummyInvitemsCount:11,dummyInvitems:[{index:0,id:"minecraft:oak_planks",count:1},{index:1,id:"minecraft:oak_planks",count:1},{index:2,id:"minecraft:oak_planks",count:1},{index:3,id:"minecraft:oak_planks",count:1},{index:5,id:"minecraft:oak_planks",count:1},{index:6,id:"minecraft:oak_planks",count:1},{index:7,id:"minecraft:oak_planks",count:1},{index:8,id:"minecraft:oak_planks",count:1},{index:9,id:"minecraft:chest",count:1}]}
setblock ~23 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}
setblock ~24 ~ ~2 logisticspipes:crafting_table{matrixitemsCount:9,matrixitems:[{index:0,id:"minecraft:iron_ingot",count:1},{index:1,id:"minecraft:iron_ingot",count:1},{index:2,id:"minecraft:iron_ingot",count:1},{index:4,id:"minecraft:stick",count:1},{index:7,id:"minecraft:stick",count:1}]}
setblock ~24 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_crafting",dummyInvitemsCount:11,dummyInvitems:[{index:0,id:"minecraft:iron_ingot",count:1},{index:1,id:"minecraft:iron_ingot",count:1},{index:2,id:"minecraft:iron_ingot",count:1},{index:4,id:"minecraft:stick",count:1},{index:7,id:"minecraft:stick",count:1},{index:9,id:"minecraft:iron_pickaxe",count:1}]}
setblock ~25 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}

# Smelting: furnace above a chassis with two crafter modules; sneaky upgrade inserts from the top.
setblock ~26 ~1 ~3 furnace{Items:[{Slot:1b,id:"minecraft:coal",count:16}]}
setblock ~26 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_chassis_mk2",upgradeManager:{UpgradeInventory_items:[{index:0,id:"logisticspipes:upgrade_sneaky",count:1,components:{"minecraft:custom_data":{"LPSNEAKY-SIDE":"LPSNEAKY-UP"}}}]},"modules.listSize":2,"modules.listItem.0":{"slotted_module.slot":0,"slotted_module.name":"crafter",dummyInvitemsCount:11,dummyInvitems:[{index:0,id:"minecraft:raw_iron",count:1},{index:9,id:"minecraft:iron_ingot",count:1}]},"modules.listItem.1":{"slotted_module.slot":1,"slotted_module.name":"crafter",dummyInvitemsCount:11,dummyInvitems:[{index:0,id:"minecraft:raw_copper",count:1},{index:9,id:"minecraft:copper_ingot",count:1}]}}
setblock ~27 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}

# Workshop: supplier keeps sticks, chests, a pickaxe and copper stocked; missing ones are crafted or smelted.
setblock ~28 ~ ~2 chest
setblock ~28 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_supplier",supplierInvitemsCount:9,supplierInvitems:[{index:0,id:"minecraft:stick",count:16},{index:1,id:"minecraft:chest",count:2},{index:2,id:"minecraft:iron_pickaxe",count:1},{index:3,id:"minecraft:copper_ingot",count:4}]}
setblock ~29 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}

# Dump chest: quick sort pushes whatever you drop in to the best storage.
setblock ~30 ~ ~2 chest{Items:[{Slot:0b,id:"minecraft:cobblestone",count:32},{Slot:1b,id:"minecraft:diamond",count:4},{Slot:2b,id:"minecraft:redstone",count:8}]}
setblock ~30 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_chassis_mk1","modules.listSize":1,"modules.listItem.0":{"slotted_module.slot":0,"slotted_module.name":"quick_sort"}}

setblock ~ ~1 ~2 oak_sign[rotation=8]{front_text:{messages:['"INPUT"','"extractor +"','"module upgrades"','"empties itself"']}}
setblock ~2 ~1 ~2 oak_sign[rotation=8]{front_text:{messages:['"BULK"','"ItemSink:"','"cobble dirt"','"sand gravel"']}}
setblock ~4 ~1 ~2 oak_sign[rotation=8]{front_text:{messages:['"INGOTS+GEMS"','"tag sink"','"c:ingots"','"c:gems"']}}
setblock ~6 ~1 ~2 oak_sign[rotation=8]{front_text:{messages:['"WOOD"','"tag sink"','"logs, planks"','""']}}
setblock ~8 ~1 ~2 oak_sign[rotation=8]{front_text:{messages:['"ENCHANTED"','"enchantment"','"sink"','""']}}
setblock ~10 ~1 ~2 oak_sign[rotation=8]{front_text:{messages:['"LP PARTS"','"mod sink:"','"Logistic Pipes 2"','""']}}
setblock ~12 ~1 ~2 oak_sign[rotation=8]{front_text:{messages:['"REDSTONE"','"polymorphic:"','"takes what"','"it holds"']}}
setblock ~14 ~1 ~2 oak_sign[rotation=8]{front_text:{messages:['"OVERFLOW"','"default route"','"everything else"','""']}}
setblock ~16 ~1 ~2 oak_sign[rotation=8]{front_text:{messages:['"REQUEST TABLE"','"right-click"','"order stored or"','"craftable items"']}}
setblock ~18 ~1 ~2 oak_sign[rotation=8]{front_text:{messages:['"CRAFT"','"log -> planks"','""','""']}}
setblock ~20 ~1 ~2 oak_sign[rotation=8]{front_text:{messages:['"CRAFT"','"planks -> sticks"','""','""']}}
setblock ~22 ~1 ~2 oak_sign[rotation=8]{front_text:{messages:['"CRAFT"','"planks -> chest"','""','""']}}
setblock ~24 ~1 ~2 oak_sign[rotation=8]{front_text:{messages:['"CRAFT"','"iron pickaxe"','""','""']}}
setblock ~26 ~ ~2 oak_sign[rotation=8]{front_text:{messages:['"SMELT"','"raw iron, raw"','"copper on demand"','""']}}
setblock ~28 ~1 ~2 oak_sign[rotation=8]{front_text:{messages:['"WORKSHOP"','"supplier keeps"','"16 sticks 2 chest"','"pickaxe 4 copper"']}}
setblock ~30 ~1 ~2 oak_sign[rotation=8]{front_text:{messages:['"DUMP"','"quick sort"','"drop items in"','""']}}

tellraw @a {"text":"LP storage hall built: input, 7 sorted storage chests, request table, 4 crafters, furnace, workshop supplier, dump chest. Rerun to reset.","color":"green"}
