/*
 * Decompiled with CFR 0.152.
 */
package net.optifine.http;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.Socket;
import java.nio.charset.Charset;
import java.util.Map;
import net.optifine.http.HttpPipelineConnection;
import net.optifine.http.HttpPipelineRequest;
import net.optifine.http.HttpRequest;

public class HttpPipelineSender
extends Thread {
    private static Charset ASCII = Charset.forName("ASCII");
    private HttpPipelineConnection httpPipelineConnection = null;

    private void writeRequest(HttpRequest httpRequest, OutputStream outputStream) throws IOException {
        this.write(outputStream, httpRequest.getMethod() + " " + httpRequest.getFile() + " " + httpRequest.getHttp() + "\r\n");
        Map<String, String> headers = httpRequest.getHeaders();
        for (String string : headers.keySet()) {
            String string2 = httpRequest.getHeaders().get(string);
            this.write(outputStream, string + ": " + string2 + "\r\n");
        }
        this.write(outputStream, "\r\n");
    }

    @Override
    public void run() {
        HttpPipelineRequest httpPipelineRequest = null;
        try {
            this.connect();
            while (!Thread.interrupted()) {
                httpPipelineRequest = this.httpPipelineConnection.getNextRequestSend();
                HttpRequest httpRequest = httpPipelineRequest.getHttpRequest();
                OutputStream outputStream = this.httpPipelineConnection.getOutputStream();
                this.writeRequest(httpRequest, outputStream);
                this.httpPipelineConnection.onRequestSent(httpPipelineRequest);
            }
        }
        catch (InterruptedException interruptedException) {
            return;
        }
        catch (Exception exception) {
            this.httpPipelineConnection.onExceptionSend(httpPipelineRequest, exception);
        }
    }

    private void write(OutputStream outputStream, String string) throws IOException {
        byte[] byArray = string.getBytes(ASCII);
        outputStream.write(byArray);
    }

    public HttpPipelineSender(HttpPipelineConnection httpPipelineConnection) {
        super("HttpPipelineSender");
        this.httpPipelineConnection = httpPipelineConnection;
    }

    private void connect() throws IOException {
        String host = this.httpPipelineConnection.getHost();
        int port = this.httpPipelineConnection.getPort();
        Proxy proxy = this.httpPipelineConnection.getProxy();
        Socket socket = new Socket(proxy);
        socket.connect(new InetSocketAddress(host, port), 5000);
        this.httpPipelineConnection.setSocket(socket);
    }
}

