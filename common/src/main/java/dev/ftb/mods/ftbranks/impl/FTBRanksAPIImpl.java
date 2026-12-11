package dev.ftb.mods.ftbranks.impl;

import dev.architectury.platform.Platform;
import dev.ftb.mods.ftbranks.api.FTBRanksAPI;
import dev.ftb.mods.ftbranks.api.PermissionValue;
import dev.ftb.mods.ftbranks.api.RankManager;
import dev.ftb.mods.ftbranks.api.event.RankEvent;
import dev.ftb.mods.ftbranks.api.event.RegisterConditionsEvent;
import dev.ftb.mods.ftbranks.impl.condition.*;
import dev.ftb.mods.ftbranks.impl.permission.BooleanPermissionValue;
import dev.ftb.mods.ftbranks.impl.permission.NumberPermissionValue;
import dev.ftb.mods.ftbranks.impl.permission.StringPermissionValue;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.apache.commons.lang3.math.NumberUtils;

public class FTBRanksAPIImpl extends FTBRanksAPI {
	private static RankManagerImpl manager;

	@Override
    public RankManager getManager() {
		return manager;
	}

	@Override
	public PermissionValue parsePermissionValue(String str) {
		if (str == null) {
			return null;
		} else if (str.startsWith("\"") && str.endsWith("\"")) {
			return StringPermissionValue.of(str.substring(1, str.length() - 1));
		} else if (str.equalsIgnoreCase("true") || str.equalsIgnoreCase("false")) {
			return BooleanPermissionValue.of(str.equalsIgnoreCase("true"));
		} else if (NumberUtils.isCreatable(str)) {
			return NumberPermissionValue.of(NumberUtils.createNumber(str));
		} else {
			return StringPermissionValue.of(str);
		}
	}

	public static void serverStarting(MinecraftServer server) {
		manager = new RankManagerImpl(server);

		RankEvent.REGISTER_CONDITIONS.invoker().accept(new RegisterConditionsEvent((id, factory) -> manager.registerCondition(id, factory)));
	}

	public static void serverStarted(MinecraftServer server) {
		try {
			manager.load();
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}

	public static void serverStopped(MinecraftServer server) {
		manager = null;
	}

	public static void worldSaved(ServerLevel event) {
		if (manager != null) {
			manager.saveRanksNow();
			manager.savePlayersNow();
		}
	}

	public static void registerConditions(RegisterConditionsEvent event) {
		event.registerSimple("always_active", () -> AlwaysActiveCondition.INSTANCE);
		event.registerSimple("creative_mode", CreativeModeCondition::new);
		event.registerSimple("fake_player", FakePlayerCondition::new);
		event.registerSimple("op", OPCondition::new);
		event.registerSimple("spawn", SpawnCondition::new);

		event.register("dimension", DimensionCondition::new);
		event.register("playtime", PlaytimeCondition::new);
		event.register("rank_added", RankAddedCondition::new);
		event.register("rank_applies", RankAppliesCondition::new);
		event.register("stat", StatCondition::new);
		event.register("gamestage", GameStageCondition::new);
		if (Platform.isModLoaded("ftbteams")) {
			event.register("teamstage", TeamStageCondition::new);
		}

		event.register("and", AndCondition::new);
		event.register("not", NotCondition::new);
		event.register("or", OrCondition::new);
		event.register("xor", XorCondition::new);
	}
}
