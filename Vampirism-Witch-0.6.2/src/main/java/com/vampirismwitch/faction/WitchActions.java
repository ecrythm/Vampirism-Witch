package com.vampirismwitch.faction;

import com.vampirismwitch.VampirismWitch;
import de.teamlapen.faction.api.factions.actions.IAction;
import de.teamlapen.faction.api.registries.actions.DeferredAction;
import de.teamlapen.faction.api.registries.actions.DeferredActionRegister;
import net.neoforged.bus.api.IEventBus;

public final class WitchActions {
    private WitchActions() {}
    public static final DeferredActionRegister<IWitchPlayer> ACTIONS = DeferredActionRegister.create(VampirismWitch.MOD_ID);
    public static final DeferredAction<IWitchPlayer, IAction<IWitchPlayer>, PotionBuffAction> POTION_BUFF =
            ACTIONS.registerAction("potion_buff", PotionBuffAction::new);
    public static void register(IEventBus bus) { ACTIONS.register(bus); }
}
