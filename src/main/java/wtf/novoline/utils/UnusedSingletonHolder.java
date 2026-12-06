package wtf.novoline.utils;

import wtf.novoline.irc.SkidUnionIrcListener;

public enum UnusedSingletonHolder {
   INSTANCE;

   private final SkidUnionIrcListener skidUnionIrcListener = new SkidUnionIrcListener();
}
