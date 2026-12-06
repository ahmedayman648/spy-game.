package com.spy.game;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.net.*;
import java.util.Collections;

@CapacitorPlugin(name = "Lan")
public class LanPlugin extends Plugin {
    static final int PORT = 47777;
    DatagramSocket sock;

    @PluginMethod
    public void start(PluginCall call) {
        if (sock != null) { call.resolve(); return; }
        new Thread(() -> {
            try {
                sock = new DatagramSocket(null);
                sock.setReuseAddress(true);
                sock.setBroadcast(true);
                sock.bind(new InetSocketAddress(PORT));
                byte[] buf = new byte[65000];
                while (!sock.isClosed()) {
                    DatagramPacket p = new DatagramPacket(buf, buf.length);
                    sock.receive(p);
                    JSObject o = new JSObject();
                    o.put("ip", p.getAddress().getHostAddress());
                    o.put("data", new String(p.getData(), 0, p.getLength(), "UTF-8"));
                    notifyListeners("msg", o);
                }
            } catch (Exception e) { sock = null; }
        }).start();
        call.resolve();
    }

    @PluginMethod
    public void send(PluginCall call) {
        final String data = call.getString("data");
        final String ip = call.getString("ip");
        new Thread(() -> {
            try {
                byte[] b = data.getBytes("UTF-8");
                DatagramSocket s = new DatagramSocket();
                s.setBroadcast(true);
                if (ip == null) {
                    for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                        if (!ni.isUp() || ni.isLoopback()) continue;
                        for (InterfaceAddress ia : ni.getInterfaceAddresses()) {
                            InetAddress br = ia.getBroadcast();
                            if (br != null) s.send(new DatagramPacket(b, b.length, br, PORT));
                        }
                    }
                } else {
                    s.send(new DatagramPacket(b, b.length, InetAddress.getByName(ip), PORT));
                }
                s.close();
            } catch (Exception e) { }
        }).start();
        call.resolve();
    }
}
