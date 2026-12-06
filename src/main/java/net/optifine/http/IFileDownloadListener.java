package net.optifine.http;

public interface IFileDownloadListener {
   void fileDownloadFinished(String string, byte[] bArray, Throwable throwable);
}
