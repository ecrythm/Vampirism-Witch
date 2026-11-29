package com.vampirismwitch.faction;

import com.vampirismwitch.VampirismWitch;
import de.teamlapen.faction.api.FactionRegistries;
import de.teamlapen.faction.api.factions.IFaction;
import de.teamlapen.faction.api.factions.skills.ISkill;
import de.teamlapen.faction.api.factions.skills.ISkillTree;
import de.teamlapen.faction.api.registries.skills.DeferredSkill;
import de.teamlapen.faction.api.registries.skills.DeferredSkillRegister;
import de.teamlapen.faction.common.factions.skills.Skill;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.neoforged.bus.api.IEventBus;

public final class WitchSkills {
    private WitchSkills() { }
    public static final DeferredSkillRegister SKILLS = DeferredSkillRegister.create(VampirismWitch.MOD_ID);
    private static final ResourceKey<ISkillTree> LEVEL_TREE = ResourceKey.create(
            FactionRegistries.Keys.SKILL_TREE,
            Identifier.fromNamespaceAndPath(VampirismWitch.MOD_ID, "witch/level"));
    private static final TagKey<IFaction<?>> ONLY_WITCHES = TagKey.create(
            FactionRegistries.Keys.FACTION,
            Identifier.fromNamespaceAndPath(VampirismWitch.MOD_ID, "is_witch"));

    // Root skill, cost zero: granted automatically by FactionAPI on joining Witch.
    public static final DeferredSkill<IWitchPlayer, ISkill<IWitchPlayer>> CAULDRON_MASTERY =
            SKILLS.registerSkill("cauldron_mastery", properties ->
                    new Skill<IWitchPlayer>(properties.cost(0).withDescription()
                            .tree(LEVEL_TREE).factions(ONLY_WITCHES)) {
                        @Override public int getSkillPointCost() { return 0; }
                    });

    // Purchasable skill available after the free Becoming a Witch root.
    public static final DeferredSkill<IWitchPlayer, ISkill<IWitchPlayer>> POTION_RESISTANCE =
            SKILLS.registerSkill("potion_resistance", properties ->
                    new Skill<IWitchPlayer>(properties.cost(1).withDescription()
                            .tree(LEVEL_TREE).factions(ONLY_WITCHES)) {
                        @Override public int getSkillPointCost() { return 1; }
                    });

    public static final DeferredSkill<IWitchPlayer, ISkill<IWitchPlayer>> POTION_BUFF =
            SKILLS.registerSkill("potion_buff", properties ->
                    new Skill<IWitchPlayer>(properties.cost(1).withDescription()
                            .actionSkill(WitchActions.POTION_BUFF)
                            .tree(LEVEL_TREE).factions(ONLY_WITCHES)) {
                        @Override public int getSkillPointCost() { return 1; }
                    });

    // Unlocks the witch's broom. The broom itself also needs witch level 4 (see BroomRules).
    public static final DeferredSkill<IWitchPlayer, ISkill<IWitchPlayer>> BROOM_MASTERY =
            SKILLS.registerSkill("broom_mastery", properties ->
                    new Skill<IWitchPlayer>(properties.cost(1).withDescription()
                            .tree(LEVEL_TREE).factions(ONLY_WITCHES)) {
                        @Override public int getSkillPointCost() { return 1; }
                    });

    public static void register(IEventBus modBus) {
        SKILLS.register(modBus);
    }
}
