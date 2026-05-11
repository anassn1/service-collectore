package com.yourname.siem.servicecollectore.service;

import com.yourname.siem.servicecollectore.dto.IngestRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Locale;

@Service
public class UdpSyslogListener implements CommandLineRunner {

    private final IngestService ingestService;

    @Value("${syslog.udp.port:514}")
    private int udpPort;

    public UdpSyslogListener(IngestService ingestService) {
        this.ingestService = ingestService;
    }

    @Override
    public void run(String... args) {
        Thread listenerThread = new Thread(this::startUdpServer, "udp-syslog-listener");
        listenerThread.setDaemon(true);
        listenerThread.start();
    }

    private void startUdpServer() {
        byte[] buffer = new byte[8192];

        try (DatagramSocket socket = new DatagramSocket(udpPort)) {
            System.out.println("UDP Syslog listener started on port " + udpPort);

            while (true) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                String rawMessage = new String(
                        packet.getData(),
                        packet.getOffset(),
                        packet.getLength(),
                        StandardCharsets.UTF_8
                ).trim();

                String senderIp = packet.getAddress().getHostAddress();

                System.out.println("Received UDP from " + senderIp + ": " + rawMessage);

                SourceInfo sourceInfo = detectSource(rawMessage, senderIp);

                IngestRequest request = new IngestRequest(
                        sourceInfo.sourceType(),
                        sourceInfo.vendor(),
                        sourceInfo.product(),
                        senderIp,
                        rawMessage,
                        Instant.now()
                );

                ingestService.ingest(request);
                System.out.println("Saved syslog event from " + senderIp + " as "
                        + sourceInfo.vendor() + "/" + sourceInfo.product());
            }
        } catch (Exception e) {
            System.err.println("UDP Syslog listener failed on port " + udpPort);
            e.printStackTrace();
        }
    }

    private SourceInfo detectSource(String rawMessage, String senderIp) {
        String msg = rawMessage == null ? "" : rawMessage.toLowerCase(Locale.ROOT);

        // Détection FortiGate
        if (msg.contains("devname=") || msg.contains("devid=") || msg.contains("vd=") || msg.contains("logid=")) {
            return new SourceInfo("syslog", "fortinet", "fortigate");
        }

        // Détection Cisco ASA
        if (msg.contains("%asa-") || msg.contains("asa-")) {
            return new SourceInfo("syslog", "cisco", "asa");
        }

        // Fallback générique syslog
        return new SourceInfo("syslog", "unknown", senderIp);
    }

    private record SourceInfo(String sourceType, String vendor, String product) {
    }
}