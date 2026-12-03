package co.udea.agora.service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.CRC32;
import javax.imageio.ImageIO;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;

public final class ArchivosPrueba {
    private ArchivosPrueba() {}

    public static byte[] pdf(int longitud) throws IOException {
        try (var documento = new PDDocument(); var salida = new ByteArrayOutputStream()) {
            documento.addPage(new PDPage());
            documento.save(salida);
            byte[] base = salida.toByteArray();
            if (longitud <= base.length) return base;
            int posicion = new String(base, StandardCharsets.ISO_8859_1).lastIndexOf("startxref");
            byte[] pdf = new byte[longitud];
            System.arraycopy(base, 0, pdf, 0, posicion);
            int fin = longitud - base.length + posicion;
            Arrays.fill(pdf, posicion, fin, (byte) ' ');
            System.arraycopy(base, posicion, pdf, fin, base.length - posicion);
            return pdf;
        }
    }

    public static byte[] pngUnMiB() throws IOException {
        var salida = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB), "png", salida);
        byte[] base = salida.toByteArray();
        salida.reset();
        // Insertar un bloque auxiliar antes de IEND, con longitud y CRC válidos.
        int fin = base.length - 12;
        salida.write(base, 0, fin);
        var datos = new byte[1024 * 1024 - base.length - 12];
        var tipo = "qaQa".getBytes(StandardCharsets.US_ASCII);
        var crc = new CRC32();
        crc.update(tipo);
        crc.update(datos);
        var bloque = new DataOutputStream(salida);
        bloque.writeInt(datos.length);
        bloque.write(tipo);
        bloque.write(datos);
        bloque.writeInt((int) crc.getValue());
        salida.write(base, fin, 12);
        return salida.toByteArray();
    }
}
