/*
 * Decompiled with CFR 0.152.
 */
package wtf.novoline.utils.task;

import wtf.novoline.module.Modules;
import wtf.novoline.utils.TaskTiming;
import wtf.novoline.utils.ScheduledTask;
import java.util.List;
import net.minecraft.util.BlockPos;
import wtf.novoline.module.player.BedBreaker;
import wtf.novoline.module.visuals.ClickGUI;
import wtf.novoline.utils.notification.NotificationType;

public class BedWhitelistTask
extends ScheduledTask {
    public final ClickGUI clickGUI;

    @Override
    public void execute() {
        BedBreaker bedBreaker = (BedBreaker)Modules.BEDBREAKER.getModule();
        List<BlockPos> list = bedBreaker.sortByDistance(bedBreaker.getList2());
        if (list.size() < 2) {
            bedBreaker.getList().add(list.get(0));
        } else {
            bedBreaker.getList().add(list.get(0));
            bedBreaker.getList().add(list.get(1));
        }
        ClickGUI.handleClickGUI(this.clickGUI, bedBreaker.getDisplayName(), "Your bed has been whitelisted", 3500, NotificationType.INFO);
    }

    @Override
    public void tick() {
    }

    public BedWhitelistTask(ClickGUI clickGUI, int delay, TaskTiming uPDATEKind) {
        super(delay, uPDATEKind);
        this.clickGUI = clickGUI;
    }
}

