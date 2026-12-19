package dev.caraalink.media

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.google.common.collect.ImmutableList

/**
 * Daftar stasiun radio untuk media Android Auto.
 *
 * EDIT DI SINI: tambah / hapus / ganti stasiun sesuai kebutuhanmu.
 * Syarat [streamUrl]: URL stream audio langsung yang publik (mp3 / aac / m3u8),
 * bukan halaman web. Seed di bawah sengaja memakai sumber yang jelas boleh
 * di-hotlink (lembaga penyiaran publik / stream yang mengizinkan tautan langsung).
 */
object RadioStation {

    data class Station(
        val id: String,
        val name: String,
        val streamUrl: String,
        val genre: String = "",
    )

    // Stasiun Yogyakarta (Jogja). URL dari radio-browser.info (diverifikasi komunitas);
    // kalau ada yang mati, cek ulang di perangkat atau ganti URL-nya di sini.
    // Catatan: Geronimo FM & Swaragama FM belum punya URL stream publik yang terverifikasi,
    // jadi belum dimasukkan. Kalau punya URL-nya, tambahkan baris Station(...) sendiri.
    val stations: List<Station> = listOf(
        Station("retjo-buntung", "Retjo Buntung 99.4 FM", "http://45.64.97.82:9940/", "Jogja"),
        Station("jiz-fm", "Jiz 89.5 FM", "https://pu.klikhost.com/proxy/jizfm/stream", "Jogja"),
        Station("yasika-fm", "Yasika FM Jogja", "https://i.klikhost.com:9610/stream", "Jogja"),
        Station("pop-fm", "POP FM Jogja", "https://i.klikhost.com:9154/stream", "Jogja"),
        Station("voks-radio", "Voks Radio Jogja 105.3 FM", "https://svara-stream.radioddns.net/yogyakarta_voksradio", "Jogja"),
        Station("campursari", "Radio Campursari Yogyakarta", "https://a8.siar.us/listen/campursari/stream", "Campursari"),
        Station("rri-jogja-pro1", "RRI Pro 1 Yogyakarta", "https://stream-node0.rri.co.id/streaming/17/9017/rrijogjapro1.mp3", "RRI"),
        Station("rri-jogja-pro2", "RRI Pro 2 Yogyakarta", "https://stream-node0.rri.co.id/streaming/17/9017/rrijogjapro2.mp3", "RRI"),
        Station("rri-jogja-pro4", "RRI Pro 4 Yogyakarta", "https://stream-node0.rri.co.id/streaming/17/9017/rrijogjapro4.mp3", "RRI"),
    )

    fun mediaItems(): ImmutableList<MediaItem> =
        ImmutableList.copyOf(stations.map(::toItem))

    fun byId(id: String): MediaItem? = stations.firstOrNull { it.id == id }?.let(::toItem)

    private fun toItem(s: Station): MediaItem = MediaItem.Builder()
        .setMediaId(s.id)
        .setUri(s.streamUrl)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(s.name)
                .setStation(s.name)
                .setGenre(s.genre)
                .setIsBrowsable(false)
                .setIsPlayable(true)
                .setMediaType(MediaMetadata.MEDIA_TYPE_RADIO_STATION)
                .build(),
        )
        .build()
}
