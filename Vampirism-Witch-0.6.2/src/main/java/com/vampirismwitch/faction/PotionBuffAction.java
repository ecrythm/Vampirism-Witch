package com.vampirismwitch.faction;

import com.vampirismwitch.VampirismWitch;
import de.teamlapen.faction.api.FactionRegistries;
import de.teamlapen.faction.api.factions.IFaction;
import de.teamlapen.faction.api.factions.actions.IActionResult;
import de.teamlapen.faction.common.factions.actions.DefaultAction;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public final class PotionBuffAction extends DefaultAction<IWitchPlayer> {
    public static final int DURATION = 1200;
    public static final int COOLDOWN = 2400;
    private static final TagKey<IFaction<?>> WITCHES = TagKey.create(
            FactionRegistries.Keys.FACTION, Identifier.fromNamespaceAndPath(VampirismWitch.MOD_ID, "is_witch"));

    @Override public TagKey<IFaction<?>> factions() { return WITCHES; }
    @Override public boolean isEnabled() { return true; }
    @Override public int getCooldown(IWitchPlayer player) { return COOLDOWN; }
    @Override public IActionResult canBeUsedBy(IWitchPlayer player) {
        return player.getSkillHandler().isSkillEnabled(WitchSkills.POTION_BUFF)
                ? IActionResult.SUCCESS : IActionResult.NOT_UNLOCKED;
    }

    @Override protected IActionResult activateServer(IWitchPlayer player, ActivationContext context) {
        int roll = player.asEntity().getRandom().nextInt(11);
        var effect = switch (roll) {
            case 0, 1 -> MobEffects.STRENGTH;
            case 2, 3 -> MobEffects.SPEED;
            case 4, 5 -> MobEffects.REGENERATION;
            case 6, 7 -> MobEffects.RESISTANCE;
            default -> MobEffects.ABSORPTION;
        };
        int amplifier = roll < 8 ? roll % 2 : roll - 8;
        addEffectInstance(player, new MobEffectInstance(effect, DURATION, amplifier));
        return IActionResult.SUCCESS;
    }
}
