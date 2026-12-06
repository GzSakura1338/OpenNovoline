package cc.novoline.auth.minecraft.user;

import cc.novoline.auth.minecraft.exceptions.ParseException;
import cc.novoline.auth.minecraft.user.preq.Validatable;
import org.apache.log4j.Logger;

public interface Parser<V extends Validatable> {
   V parseResponse(Logger logger, String string) throws ParseException;
}
