package com.safefilter.app

import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.nio.ByteBuffer
import java.util.Locale
import kotlin.concurrent.thread

class DomainFilterVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    @Volatile private var running = false

    private val blockedDomains = setOf(
        "example-blocked-site.invalid"
    )

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {
        if (!running) startFiltering()
        return START_STICKY
    }

    private fun startFiltering() {
        try {
            vpnInterface = Builder()
                .setSession("SafeFilter")
                .addAddress("10.0.0.1", 32)
                .addDnsServer("10.0.0.2")
                .addRoute("10.0.0.2", 32)
                .establish()

            val descriptor = vpnInterface ?: return
            running = true

            thread(name = "SafeFilterDNS") {
                val input = FileInputStream(descriptor.fileDescriptor)
                val output = FileOutputStream(descriptor.fileDescriptor)
                val buffer = ByteArray(32767)

                while (running) {
                    try {
                        val length = input.read(buffer)
                        if (length <= 0) continue

                        val packet = buffer.copyOf(length)
                        val response = processDnsPacket(packet)
                        if (response != null) {
                            output.write(response)
                        }
                    } catch (_: Exception) {
                        if (running) stopFiltering()
                    }
                }
            }
        } catch (_: Exception) {
            stopFiltering()
        }
    }

    private fun processDnsPacket(packet: ByteArray): ByteArray? {
        if (packet.size < 28) return null
        if ((packet[0].toInt() shr 4) != 4) return null
        if (packet[9].toInt() and 255 != 17) return null

        val ipHeader = (packet[0].toInt() and 15) * 4
        if (packet.size < ipHeader + 8) return null

        val sourcePort = readShort(packet, ipHeader)
        val destPort = readShort(packet, ipHeader + 2)
        if (destPort != 53) return null

        val dnsStart = ipHeader + 8
        val dns = packet.copyOfRange(dnsStart, packet.size)
        val domain = readDomain(dns) ?: return null

        val blocked = blockedDomains.any {
            domain == it || domain.endsWith(".$it")
        }

        val answer = if (blocked) {
            val result = dns.copyOf()
            if (result.size < 12) return null
            result[2] = 0x81.toByte()
            result[3] = 0x83.toByte()
            result[6] = 0
            result[7] = 0
            result[8] = 0
            result[9] = 0
            result[10] = 0
            result[11] = 0
            result
        } else {
            forwardDns(dns) ?: return null
        }

        return makeUdpResponse(
            packet, ipHeader, sourcePort, destPort, answer
        )
    }

    private fun readDomain(dns: ByteArray): String? {
        if (dns.size < 17) return null
        var position = 12
        val labels = mutableListOf<String>()

        while (position < dns.size) {
            val size = dns[position++].toInt() and 255
            if (size == 0) break
            if (size > 63 || position + size > dns.size) return null

            labels.add(
                String(dns, position, size, Charsets.US_ASCII)
            )
            position += size
        }

        return labels.joinToString(".").lowercase(Locale.ROOT)
    }

    private fun forwardDns(query: ByteArray): ByteArray? {
        return try {
            DatagramSocket().use { socket ->
                if (!protect(socket)) return null
                socket.soTimeout = 4000

                val server = InetAddress.getByName("1.1.1.1")
                socket.send(
                    DatagramPacket(query, query.size, server, 53)
                )

                val data = ByteArray(4096)
                val reply = DatagramPacket(data, data.size)
                socket.receive(reply)
                data.copyOf(reply.length)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun makeUdpResponse(
        original: ByteArray,
        ipHeader: Int,
        sourcePort: Int,
        destPort: Int,
        dns: ByteArray
    ): ByteArray {
        val result = ByteArray(ipHeader + 8 + dns.size)
        System.arraycopy(original, 0, result, 0, ipHeader)

        val sourceIp = original.copyOfRange(12, 16)
        val destinationIp = original.copyOfRange(16, 20)

        System.arraycopy(destinationIp, 0, result, 12, 4)
        System.arraycopy(sourceIp, 0, result, 16, 4)

        result[2] = (result.size shr 8).toByte()
        result[3] = result.size.toByte()
        result[10] = 0
        result[11] = 0

        val udp = ipHeader
        putShort(result, udp, destPort)
        putShort(result, udp + 2, sourcePort)
        putShort(result, udp + 4, 8 + dns.size)
        putShort(result, udp + 6, 0)

        System.arraycopy(dns, 0, result, udp + 8, dns.size)

        val checksum = ipChecksum(result, ipHeader)
        putShort(result, 10, checksum)

        return result
    }

    private fun readShort(data: ByteArray, offset: Int): Int =
        ((data[offset].toInt() and 255) shl 8) or
        (data[offset + 1].toInt() and 255)

    private fun putShort(data: ByteArray, offset: Int, value: Int) {
        data[offset] = (value shr 8).toByte()
        data[offset + 1] = value.toByte()
    }

    private fun ipChecksum(data: ByteArray, length: Int): Int {
        var sum = 0L
        var i = 0
        while (i < length) {
            sum += readShort(data, i)
            i += 2
        }
        while ((sum shr 16) != 0L) {
            sum = (sum and 0xffff) + (sum shr 16)
        }
        return sum.inv().toInt() and 0xffff
    }

    private fun stopFiltering() {
        running = false
        vpnInterface?.close()
        vpnInterface = null
        stopSelf()
    }

    override fun onDestroy() {
        stopFiltering()
        super.onDestroy()
    }
}
