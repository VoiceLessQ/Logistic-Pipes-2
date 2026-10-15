# Builds an LP storage hall east (+X) of the executing position: sorted chest storage plus request, crafting, smelting and supply on one network. Stand on open ground, face south, away from the build stations.
fill ~-1 ~ ~-1 ~32 ~4 ~6 air
fill ~-1 ~-1 ~-1 ~32 ~-1 ~6 smooth_stone
execute positioned ~-1 ~-1 ~-1 run kill @e[type=item,dx=34,dy=6,dz=8]

# Input: module upgrade on the chassis gives the extractor its own slots (4 action speed, 1 stack extraction); it empties the chest onto the network.
setblock ~ ~ ~2 chest{Items:[{Slot:0b,id:"minecraft:cobblestone",Count:64b},{Slot:1b,id:"minecraft:dirt",Count:64b},{Slot:2b,id:"minecraft:sand",Count:32b},{Slot:3b,id:"minecraft:gravel",Count:32b},{Slot:4b,id:"minecraft:iron_ingot",Count:32b},{Slot:5b,id:"minecraft:gold_ingot",Count:16b},{Slot:6b,id:"minecraft:diamond",Count:8b},{Slot:7b,id:"minecraft:emerald",Count:8b},{Slot:8b,id:"minecraft:oak_log",Count:32b},{Slot:9b,id:"minecraft:birch_log",Count:16b},{Slot:10b,id:"minecraft:redstone",Count:32b},{Slot:11b,id:"minecraft:raw_iron",Count:8b},{Slot:12b,id:"minecraft:raw_copper",Count:8b},{Slot:13b,id:"minecraft:wheat_seeds",Count:16b},{Slot:14b,id:"minecraft:bone",Count:8b},{Slot:15b,id:"logisticspipes:pipe_basic",Count:16b},{Slot:16b,id:"logisticspipes:module_item_sink",Count:4b},{Slot:17b,id:"minecraft:iron_sword",Count:1b,tag:{Enchantments:[{id:"minecraft:sharpness",lvl:3s}]}},{Slot:18b,id:"minecraft:diamond_pickaxe",Count:1b,tag:{Enchantments:[{id:"minecraft:efficiency",lvl:2s}]}}]}
setblock ~ ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_chassis_mk2",upgradeManager:{UpgradeInventory_items:[{index:0,id:"logisticspipes:upgrade_module_upgrade",Count:1b}]},"chassisUpgradeManagers.listSize":2,"chassisUpgradeManagers.listItem.0":{ModuleUpgradeInventory_itemsCount:2,ModuleUpgradeInventory_items:[{index:0,id:"logisticspipes:upgrade_action_speed",Count:4b},{index:1,id:"logisticspipes:upgrade_item_stack_extraction",Count:1b}]},"modules.listSize":1,"modules.listItem.0":{"slotted_module.slot":0,"slotted_module.name":"extractor"}}
setblock ~ ~ ~4 logisticspipes:power_junction
setblock ~ ~ ~5 logisticspipes:creative_power_source
setblock ~1 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}

# Storage: every chest has a chassis Mk2 with a sink (where items go) and a provider (what requests can take).
setblock ~2 ~ ~2 chest
setblock ~2 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_chassis_mk2","modules.listSize":2,"modules.listItem.0":{"slotted_module.slot":0,"slotted_module.name":"item_sink",filterInvitemsCount:9,filterInvitems:[{index:0,id:"minecraft:cobblestone",Count:1b},{index:1,id:"minecraft:dirt",Count:1b},{index:2,id:"minecraft:sand",Count:1b},{index:3,id:"minecraft:gravel",Count:1b}]},"modules.listItem.1":{"slotted_module.slot":1,"slotted_module.name":"provider"}}
setblock ~3 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}
setblock ~4 ~ ~2 chest
setblock ~4 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_chassis_mk2","modules.listSize":2,"modules.listItem.0":{"slotted_module.slot":0,"slotted_module.name":"item_sink_oredict","listSize":2,"listItem.0":"forge:ingots","listItem.1":"forge:gems"},"modules.listItem.1":{"slotted_module.slot":1,"slotted_module.name":"provider"}}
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
setblock ~12 ~ ~2 chest{Items:[{Slot:0b,id:"minecraft:redstone",Count:1b}]}
setblock ~12 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_chassis_mk2","modules.listSize":2,"modules.listItem.0":{"slotted_module.slot":0,"slotted_module.name":"item_sink_polymorphic"},"modules.listItem.1":{"slotted_module.slot":1,"slotted_module.name":"provider"}}
setblock ~13 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}
setblock ~14 ~ ~2 chest
setblock ~14 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_chassis_mk2","modules.listSize":2,"modules.listItem.0":{"slotted_module.slot":0,"slotted_module.name":"item_sink",defaultdestination:1b},"modules.listItem.1":{"slotted_module.slot":1,"slotted_module.name":"provider"}}
setblock ~15 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}

# Request table: right-click to browse and order everything stored or craftable.
setblock ~16 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_request_table"}
setblock ~17 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}

# Crafting: logs -> planks -> sticks, planks -> chest, iron + sticks -> iron pickaxe.
setblock ~18 ~ ~2 logisticspipes:crafting_table{matrixitemsCount:9,matrixitems:[{index:0,id:"minecraft:oak_log",Count:1b}]}
setblock ~18 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_crafting",dummyInvitemsCount:11,dummyInvitems:[{index:0,id:"minecraft:oak_log",Count:1b},{index:9,id:"minecraft:oak_planks",Count:4b}]}
setblock ~19 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}
setblock ~20 ~ ~2 logisticspipes:crafting_table{matrixitemsCount:9,matrixitems:[{index:1,id:"minecraft:oak_planks",Count:1b},{index:4,id:"minecraft:oak_planks",Count:1b}]}
setblock ~20 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_crafting",dummyInvitemsCount:11,dummyInvitems:[{index:1,id:"minecraft:oak_planks",Count:1b},{index:4,id:"minecraft:oak_planks",Count:1b},{index:9,id:"minecraft:stick",Count:4b}]}
setblock ~21 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}
setblock ~22 ~ ~2 logisticspipes:crafting_table{matrixitemsCount:9,matrixitems:[{index:0,id:"minecraft:oak_planks",Count:1b},{index:1,id:"minecraft:oak_planks",Count:1b},{index:2,id:"minecraft:oak_planks",Count:1b},{index:3,id:"minecraft:oak_planks",Count:1b},{index:5,id:"minecraft:oak_planks",Count:1b},{index:6,id:"minecraft:oak_planks",Count:1b},{index:7,id:"minecraft:oak_planks",Count:1b},{index:8,id:"minecraft:oak_planks",Count:1b}]}
setblock ~22 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_crafting",dummyInvitemsCount:11,dummyInvitems:[{index:0,id:"minecraft:oak_planks",Count:1b},{index:1,id:"minecraft:oak_planks",Count:1b},{index:2,id:"minecraft:oak_planks",Count:1b},{index:3,id:"minecraft:oak_planks",Count:1b},{index:5,id:"minecraft:oak_planks",Count:1b},{index:6,id:"minecraft:oak_planks",Count:1b},{index:7,id:"minecraft:oak_planks",Count:1b},{index:8,id:"minecraft:oak_planks",Count:1b},{index:9,id:"minecraft:chest",Count:1b}]}
setblock ~23 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}
setblock ~24 ~ ~2 logisticspipes:crafting_table{matrixitemsCount:9,matrixitems:[{index:0,id:"minecraft:iron_ingot",Count:1b},{index:1,id:"minecraft:iron_ingot",Count:1b},{index:2,id:"minecraft:iron_ingot",Count:1b},{index:4,id:"minecraft:stick",Count:1b},{index:7,id:"minecraft:stick",Count:1b}]}
setblock ~24 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_crafting",dummyInvitemsCount:11,dummyInvitems:[{index:0,id:"minecraft:iron_ingot",Count:1b},{index:1,id:"minecraft:iron_ingot",Count:1b},{index:2,id:"minecraft:iron_ingot",Count:1b},{index:4,id:"minecraft:stick",Count:1b},{index:7,id:"minecraft:stick",Count:1b},{index:9,id:"minecraft:iron_pickaxe",Count:1b}]}
setblock ~25 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}

# Smelting: furnace above a chassis with two crafter modules; sneaky upgrade inserts from the top.
setblock ~26 ~1 ~3 furnace{Items:[{Slot:1b,id:"minecraft:coal",Count:16b}]}
setblock ~26 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_chassis_mk2",upgradeManager:{UpgradeInventory_items:[{index:0,id:"logisticspipes:upgrade_sneaky",Count:1b,tag:{"LPSNEAKY-SIDE":"LPSNEAKY-UP"}}]},"modules.listSize":2,"modules.listItem.0":{"slotted_module.slot":0,"slotted_module.name":"crafter",dummyInvitemsCount:11,dummyInvitems:[{index:0,id:"minecraft:raw_iron",Count:1b},{index:9,id:"minecraft:iron_ingot",Count:1b}]},"modules.listItem.1":{"slotted_module.slot":1,"slotted_module.name":"crafter",dummyInvitemsCount:11,dummyInvitems:[{index:0,id:"minecraft:raw_copper",Count:1b},{index:9,id:"minecraft:copper_ingot",Count:1b}]}}
setblock ~27 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}

# Workshop: supplier keeps sticks, chests, a pickaxe and copper stocked; missing ones are crafted or smelted.
setblock ~28 ~ ~2 chest
setblock ~28 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_supplier",supplierInvitemsCount:9,supplierInvitems:[{index:0,id:"minecraft:stick",Count:16b},{index:1,id:"minecraft:chest",Count:2b},{index:2,id:"minecraft:iron_pickaxe",Count:1b},{index:3,id:"minecraft:copper_ingot",Count:4b}]}
setblock ~29 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_transport_basic"}

# Dump chest: quick sort pushes whatever you drop in to the best storage.
setblock ~30 ~ ~2 chest{Items:[{Slot:0b,id:"minecraft:cobblestone",Count:32b},{Slot:1b,id:"minecraft:diamond",Count:4b},{Slot:2b,id:"minecraft:redstone",Count:8b}]}
setblock ~30 ~ ~3 logisticspipes:pipe{pipeIdName:"logisticspipes:pipe_chassis_mk1","modules.listSize":1,"modules.listItem.0":{"slotted_module.slot":0,"slotted_module.name":"quick_sort"}}

setblock ~ ~1 ~2 oak_sign[rotation=8]{front_text:{messages:['"INPUT"','"extractor +"','"module upgrades"','"empties itself"']}}
setblock ~2 ~1 ~2 oak_sign[rotation=8]{front_text:{messages:['"BULK"','"ItemSink:"','"cobble dirt"','"sand gravel"']}}
setblock ~4 ~1 ~2 oak_sign[rotation=8]{front_text:{messages:['"INGOTS+GEMS"','"tag sink"','"forge:ingots"','"forge:gems"']}}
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
