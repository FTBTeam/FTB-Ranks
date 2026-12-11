package dev.ftb.mods.ftbranks.impl.condition;

import dev.ftb.mods.ftblibrary.integration.stages.StageHelper;
import dev.ftb.mods.ftblibrary.snbt.SNBTCompoundTag;
import dev.ftb.mods.ftbranks.api.RankCondition;
import dev.ftb.mods.ftbranks.api.RankException;
import net.minecraft.server.level.ServerPlayer;

public class GameStageCondition implements RankCondition {
    protected final String stage;

    public GameStageCondition(SNBTCompoundTag tag) {
        if (!tag.contains("stage", SNBTCompoundTag.TAG_STRING)) throw new RankException("missing 'stage' field");
        stage = tag.getString("stage");
    }

    @Override
    public String getType() {
        return "gamestage";
    }

    @Override
    public boolean isRankActive(ServerPlayer player) {
        return StageHelper.getInstance().getProvider().has(player, stage);
    }

    @Override
    public void save(SNBTCompoundTag tag) {
        tag.putString("stage", stage);
    }
}
