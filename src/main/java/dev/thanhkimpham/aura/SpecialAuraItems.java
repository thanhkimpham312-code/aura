package dev.thanhkimpham.aura;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

/** 1% chance for exactly one of the two rare cards in eligible generated chests. */
public final class SpecialAuraItems {
    private SpecialAuraItems() {}
    private static Item register(SpecialAura type) {
        Identifier id=Identifier.fromNamespaceAndPath(AuraMod.MOD_ID,type.key+"_aura_card");
        ResourceKey<Item> key=ResourceKey.create(Registries.ITEM,id);
        return Registry.register(BuiltInRegistries.ITEM,key,
            new Card(type,new Item.Properties().setId(key).stacksTo(1)));
    }
    public static final Item CHESS=register(SpecialAura.I_HATE_CHESS);
    public static final Item MAGNUS=register(SpecialAura.TOUCH_ME_MAGNUS);
    public static void register() {
        CHESS.toString();MAGNUS.toString();
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries->{
            entries.accept(CHESS);entries.accept(MAGNUS);
        });
        LootTableEvents.MODIFY.register((key,builder,source,registries)->{
            if(!source.isBuiltin()||!key.identifier().getPath().startsWith("chests/"))return;
            LootPool.Builder pool=LootPool.lootPool()
                .when(LootItemRandomChanceCondition.randomChance(0.01f));
            pool.add(LootItem.lootTableItem(CHESS).setWeight(1));
            pool.add(LootItem.lootTableItem(MAGNUS).setWeight(1));
            builder.withPool(pool);
        });
    }
    private static final class Card extends Item {
        private final SpecialAura type;
        private Card(SpecialAura type, Properties properties){super(properties);this.type=type;}
        @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
            if(level.isClientSide())return InteractionResult.SUCCESS;
            if(!(player instanceof ServerPlayer p))return InteractionResult.PASS;
            // Cards are retained as reusable toggles. The first use unlocks
            // and equips; later uses of the SAME card toggle Normal/Special.
            if(!SpecialAuraManager.owns(p,type)){
                SpecialAuraManager.learnAndEquip(p,type);
                p.displayClientMessage(Component.literal("Mo khoa: "+type.title+" (10,000 AURA)"),false);
            }else{
                SpecialAura chosen=SpecialAuraManager.equipped(p);
                SpecialAuraManager.equip(p,chosen==type?SpecialAura.NONE:type);
            }
            return InteractionResult.SUCCESS;
        }
    }
}
