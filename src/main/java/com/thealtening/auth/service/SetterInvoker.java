package com.thealtening.auth.service;

import java.lang.invoke.MethodHandle;

public class SetterInvoker {
   public static void invoke(MethodHandle methodHandle, Object object) throws Throwable {
      methodHandle.invokeExact(object);
   }
}
