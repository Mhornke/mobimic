package com.example.myapplication

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.util.Log
import android.media.AudioRecord
import android.media.MediaRecorder
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.nio.ByteBuffer
import kotlin.math.abs

class MicStreamer(
    private val targetIp: String,
    private val targetPort: Int = 50005,
    private val onLevelChanged: (Float) -> Unit = {},
    private val onLatencyChanged: (Long) -> Unit,
    private val onConnectionChanged: (Boolean) -> Unit = {},
) {
    companion object {
        const val SAMPLE_RATE = 48000
        const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
        const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
        const val PACKET_SIZE = 1920 // 20 ms a 48kHz, 16-bit, mono
    }

    @Volatile
    private var isStreaming = false
    private var streamThread: Thread? = null

    private fun calculateLevel(buffer: ByteArray, bytesRead: Int): Float {
        var maxAmp = 0

        // Percorre de 2 em 2 bytes (step 2) até o penúltimo byte lido
        for (i in 0 until bytesRead - 1 step 2) {
            // 1. Remonte o `sample` usando (buffer[i + 1].toInt() shl 8) or (buffer[i].toInt() and 0xFF)
            val high = buffer[i + 1].toInt() shl 8
            val low = buffer[i].toInt() and 0xFF
            val sample = high or low

            // 2. Pegue `val amp = abs(sample)`

            val amp = abs(sample)
            // 3. Se `amp > maxAmp`, atualize `maxAmp = amp`

            if (amp > maxAmp) {
                maxAmp = amp
            }
        }

        // 4. Retorne `(maxAmp / 32767f).coerceIn(0f, 1f)`
        return (maxAmp / 32767f).coerceIn(0f, 1f)
    }

    @SuppressLint("MissingPermission")
    fun start() {
        if (isStreaming) return
        isStreaming = true

        streamThread = Thread {
            // 1. Calcule o minBufferSize com AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT)
            val minBufferSize =
                AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT)

            //    e defina bufferSize = maxOf(minBufferSize, PACKET_SIZE * 2)
            val bufferSize = maxOf(minBufferSize, PACKET_SIZE * 2)

            // 2. Instancie o AudioRecord usando:
            //    MediaRecorder.AudioSource.MIC, SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT, bufferSize
            val audiorecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE,
                CHANNEL_CONFIG,
                AUDIO_FORMAT,
                bufferSize
            )

            // 3. Instancie o DatagramSocket() e resolva o IP com InetAddress.getByName(targetIp)
            val socket = DatagramSocket()

            val address = InetAddress.getByName(targetIp)

            // 4. Crie o array de leitura: val buffer = ByteArray(PACKET_SIZE)
            val buffer = ByteArray(PACKET_SIZE)


            val pongThread = Thread {
                val pongBuffer = ByteArray(12)
                val pongPacket = DatagramPacket(pongBuffer, pongBuffer.size)
                socket.soTimeout = 3000

                try {
                    while (isStreaming) {

                        // 1. Trava aqui até o PC devolver os 12 bytes dentro de `pongBuffer`
                        socket.receive(pongPacket)
                        onConnectionChanged(true)

                        // 2. Pula os 4 primeiros bytes ("PING") e lê os 8 bytes do timestamp original
                        val sentTime = ByteBuffer.wrap(pongBuffer, 4, 8).long

                        // 3. Calcula o tempo de ida e volta (em ms) e divide por 2 (só a ida)
                        val rttMs = (System.nanoTime() - sentTime) / 1_000_000L
                        val latencyMs = rttMs / 2
                        Log.d("MicStreamer", "PONG recebido | rtt: ${rttMs}ms | ida${latencyMs}ms")

                        // 4. Agora sim envia o número pronto para a tela
                        onConnectionChanged(true)
                        onLatencyChanged(latencyMs)

                    }
                } catch (_: Exception) {
                    // Normal cair aqui quando `socket.close()` rodar no stop()
                    onConnectionChanged(false)
                }
            }
            pongThread.start()

            // 5. Inicie a gravação com audioRecord.startRecording()
            audiorecord.startRecording()

            var packetCount = 0

            try {
                while (isStreaming) {
                    val bytesRead = audiorecord.read(buffer, 0, buffer.size)

                    if (bytesRead > 0) {
                        val packet = DatagramPacket(buffer, bytesRead, address, targetPort)
                        socket.send(packet)
                        onLevelChanged(calculateLevel(buffer, bytesRead))

                        packetCount++
                        if (packetCount == 1 || packetCount % 50 == 0) {
                            val pingBytes = ByteBuffer.allocate(12)
                                .put("PING".toByteArray())
                                .putLong(System.nanoTime())
                                .array()
                            socket.send(
                                DatagramPacket(
                                    pingBytes,
                                    pingBytes.size,
                                    address,
                                    targetPort
                                )
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("MicStreamer", "Erro no stream", e)
            } finally {
                audiorecord.stop()
                audiorecord.release()
                socket.close()
            }

            // 6. Dentro de try { while (isStreaming) { ... } } finally { ... }:
            //    - Leia os bytes: val bytesRead = audioRecord.read(buffer, 0, buffer.size)
            //    - Se bytesRead > 0, crie um DatagramPacket(buffer, bytesRead, address, targetPort)
            //      e envie com socket.send(packet)
            //    - No bloco finally, pare e libere tudo:
            //      audioRecord.stop(), audioRecord.release() e socket.close()
        }

        streamThread?.start()
    }

    fun stop() {
        isStreaming = false
        streamThread?.join(500)
        streamThread = null
    }
}