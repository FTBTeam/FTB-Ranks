package dev.ftb.mods.ftbranks.impl.condition;

import dev.ftb.mods.ftblibrary.snbt.SNBTCompoundTag;
import dev.ftb.mods.ftbteams.api.TeamStagesHelper;
import net.minecraft.server.level.ServerPlayer;

public class TeamStageCondition extends GameStageCondition {
    public TeamStageCondition(SNBTCompoundTag tag) {
        super(tag);
    }

    @Override
    public String getType() {
        return "teamstage";
    }

    @Override
    public boolean isRankActive(ServerPlayer player) {
        return TeamStagesHelper.hasTeamStage(player, stage);
    }
}
