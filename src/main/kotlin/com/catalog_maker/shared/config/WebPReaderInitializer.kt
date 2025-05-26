package com.catalog_maker.shared.config

import com.twelvemonkeys.imageio.plugins.webp.WebPImageReaderSpi
import jakarta.annotation.PostConstruct
import org.springframework.stereotype.Component
import javax.imageio.ImageIO

@Component
class WebPReaderInitializer {

    @PostConstruct
    fun registerWebPReader() {
        val readerSpi = WebPImageReaderSpi()
        ImageIO.scanForPlugins() // Escanea para agregar los lectores
    }
}
