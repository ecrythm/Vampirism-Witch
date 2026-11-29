package com.vampirismwitch.broom;

import com.vampirismwitch.VampirismWitch;
import com.vampirismwitch.faction.WitchSkills;
import de.teamlapen.faction.api.event.SkillEvents;
import de.teamlapen.faction.api.factions.skills.ISkillHandler;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Applies to both the skill GUI and the server-side purchase check. */
@EventBusSubscriber(modid = VampirismWitch.MOD_ID)
public final class BroomSkillRequirement {
    private BroomSkillRequirement() {}

    @SubscribeEvent
    public static void check(SkillEvents.SkillUnlockCheckEvent<?> event) {
        if (event.skill().value() == WitchSkills.BROOM_MASTERY.value()
                && !BroomRules.meetsLevel(event.getPlayer())) {
            event.setResult(ISkillHandler.Result.LOCKED_BY_PLAYER_STATE);
        }
    }
}
