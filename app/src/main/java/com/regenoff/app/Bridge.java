package com.regenoff.app;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;

/**
 * Minimal client for the Driftwood VHAL bridge on 127.0.0.1:8899.
 * The bridge takes one text command per connection and runs the privileged
 * VHAL write itself, so this app needs no car/system permission - just a
 * local socket. Protocol: "SETI <propId> <value>" / "GETI <propId>",
 * replies "OK", "OK <value>" or "ERR <message>".
 */
public final class Bridge {
    public static final String HOST = "127.0.0.1";
    public static final int PORT = 8899;

    // Fisker Ocean regen VHAL properties (confirmed on MY23 R9.3.7).
    public static final int ICC_REGENLVL   = 557843914; // 0x214005ca  write (request): 0 Off/Low, 1 Normal, 2 High
    public static final int VCU_REGENLVLFB = 557846549; // 0x21401015  read  (VCU feedback)

    private Bridge() {}

    /** Send one command, return the trimmed reply, or null if the bridge could not be reached. */
    public static String send(String command, int timeoutMs) {
        Socket s = new Socket();
        try {
            s.connect(new InetSocketAddress(HOST, PORT), timeoutMs);
            s.setSoTimeout(timeoutMs);
            OutputStream out = s.getOutputStream();
            out.write((command + "\n").getBytes("UTF-8"));
            out.flush();
            InputStream in = s.getInputStream();
            byte[] buf = new byte[256];
            int n = in.read(buf);
            if (n <= 0) return "";
            return new String(buf, 0, n, "UTF-8").trim();
        } catch (Exception e) {
            return null;
        } finally {
            try { s.close(); } catch (Exception ignored) {}
        }
    }

    /** Write the regen level. Returns true when the bridge acknowledges with OK. */
    public static boolean setRegen(int level) {
        String r = send("SETI " + ICC_REGENLVL + " " + level, 2000);
        return r != null && r.startsWith("OK");
    }

    /** Read the VCU regen feedback (0/1/2), or -1 if unavailable. */
    public static int readRegenFeedback() {
        String r = send("GETI " + VCU_REGENLVLFB, 2000);
        if (r == null) return -1;
        String[] p = r.trim().split("\\s+");
        if (p.length >= 2 && p[0].equals("OK")) {
            try { return Integer.parseInt(p[1]); } catch (NumberFormatException e) { return -1; }
        }
        return -1;
    }
}
