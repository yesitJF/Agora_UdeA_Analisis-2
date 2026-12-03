package co.udea.agora.service;

import co.udea.agora.config.Limites;
import co.udea.agora.exception.ValidacionException;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.nio.file.Files;
import java.util.HashSet;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import org.apache.pdfbox.Loader;

/** Comprueba el formato antes de persistir metadatos o bytes. */
enum FormatoAcademico {
    PDF("application/pdf", "", "", ""),
    DOCX("application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "word/document.xml", "wordprocessingml", "document"),
    PPTX("application/vnd.openxmlformats-officedocument.presentationml.presentation",
            "ppt/presentation.xml", "presentationml", "presentation"),
    XLSX("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "xl/workbook.xml", "spreadsheetml", "workbook");

    private static final int MAX_EXPANDIDO = 128 * Limites.MIB;
    private static final int MAX_ENTRADAS = 10000;
    private final String mime;
    private final String parte;
    private final String vocabulario;
    private final String raiz;

    FormatoAcademico(String mime, String parte, String vocabulario, String raiz) {
        this.mime = mime;
        this.parte = parte;
        this.vocabulario = vocabulario;
        this.raiz = raiz;
    }

    static void validar(String nombre, String mime, byte[] bytes) {
        for (var formato : values()) {
            if (nombre == null || !nombre.toLowerCase(Locale.ROOT).endsWith("." + formato.name().toLowerCase(Locale.ROOT))
                    || !formato.mime.equals(mime)) continue;
            try {
                if (formato == PDF ? pdfValido(bytes) : formato.officeValido(bytes)) return;
            } catch (IOException | XMLStreamException e) {
                // Un documento ilegible recibe el mismo error de campo que uno mal declarado.
            }
        }
        throw new ValidacionException(Map.of("archivo", "El contenido debe coincidir con el tipo y la extensión del documento."));
    }

    private static boolean pdfValido(byte[] bytes) throws IOException {
        if (bytes.length < 8 || !new String(bytes, 0, 5, StandardCharsets.US_ASCII).equals("%PDF-")) return false;
        try (var documento = Loader.loadPDF(bytes)) {
            return documento.getNumberOfPages() > 0;
        }
    }

    private boolean officeValido(byte[] bytes) throws IOException, XMLStreamException {
        var temporal = Files.createTempFile("agora-material-", ".zip");
        try {
            Files.write(temporal, bytes);
            try (var zip = new ZipFile(temporal.toFile())) {
                if (zip.size() > MAX_ENTRADAS) return false;
                var nombres = new HashSet<String>();
                long total = 0;
                for (var entradas = zip.entries(); entradas.hasMoreElements();) {
                    var entrada = entradas.nextElement();
                    if (!nombres.add(entrada.getName()) || entrada.getSize() < 0
                            || entrada.getSize() > MAX_EXPANDIDO - total) return false;
                    total += entrada.getSize();
                }
                return verificarParte(zip, "[Content_Types].xml") && verificarParte(zip, "_rels/.rels")
                        && verificarParte(zip, parte);
            }
        } finally {
            Files.deleteIfExists(temporal);
        }
    }

    private boolean verificarParte(ZipFile zip, String nombre) throws IOException, XMLStreamException {
        ZipEntry entrada = zip.getEntry(nombre);
        if (entrada == null) return false;
        try (var xml = new LecturaAcotada(zip.getInputStream(entrada), entrada.getSize())) {
            return xmlValido(xml, nombre);
        }
    }

    // El tamaño del directorio ZIP procede del cliente. Comprobar también los bytes leídos.
    private static final class LecturaAcotada extends FilterInputStream {
        private long restantes;

        LecturaAcotada(InputStream entrada, long restantes) {
            super(entrada);
            this.restantes = restantes;
        }

        @Override
        public int read() throws IOException {
            int valor = in.read();
            if (valor >= 0 && --restantes < 0) throw new IOException("Longitud ZIP inválida");
            return valor;
        }

        @Override
        public int read(byte[] bytes, int inicio, int largo) throws IOException {
            int n = in.read(bytes, inicio, largo);
            if (n > 0 && (restantes -= n) < 0) throw new IOException("Longitud ZIP inválida");
            return n;
        }
    }

    private boolean xmlValido(InputStream xml, String nombre) throws XMLStreamException {
        var factory = XMLInputFactory.newFactory();
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        var lector = factory.createXMLStreamReader(xml);
        String nsTipos = "http://schemas.openxmlformats.org/package/2006/content-types";
        boolean manifiesto = nombre.equals("[Content_Types].xml");
        boolean relaciones = nombre.equals("_rels/.rels");
        String nsRel = "http://schemas.openxmlformats.org/package/2006/relationships";
        boolean valida = false;
        int profundidad = 0;
        try {
            while (lector.hasNext()) {
                int evento = lector.next();
                if (evento == XMLStreamConstants.DTD) return false;
                if (evento == XMLStreamConstants.END_ELEMENT) profundidad--;
                if (evento != XMLStreamConstants.START_ELEMENT) continue;
                profundidad++;
                String ns = lector.getNamespaceURI();
                if (profundidad == 1) {
                    if (relaciones) {
                        if (!"Relationships".equals(lector.getLocalName()) || !nsRel.equals(ns)) return false;
                    } else if (manifiesto) {
                        if (!"Types".equals(lector.getLocalName()) || !nsTipos.equals(ns)) return false;
                    } else {
                        valida = raiz.equals(lector.getLocalName()) &&
                                (("http://schemas.openxmlformats.org/" + vocabulario + "/2006/main").equals(ns)
                                || ("http://purl.oclc.org/ooxml/" + vocabulario + "/main").equals(ns));
                    }
                }
                if (relaciones && profundidad == 2 && nsRel.equals(ns) && "Relationship".equals(lector.getLocalName())) {
                    var tipo = lector.getAttributeValue(null, "Type");
                    var destino = lector.getAttributeValue(null, "Target");
                    if ("http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument".equals(tipo)
                            || "http://purl.oclc.org/ooxml/officeDocument/relationships/officeDocument".equals(tipo)) {
                        if (valida || "External".equals(lector.getAttributeValue(null, "TargetMode"))
                                || !(parte.equals(destino) || ("/" + parte).equals(destino))) return false;
                        valida = true;
                    }
                }
                if (manifiesto && profundidad == 2 && nsTipos.equals(ns) && "Override".equals(lector.getLocalName())
                        && ("/" + parte).equals(lector.getAttributeValue(null, "PartName"))) {
                    if (!(mime + ".main+xml").equals(lector.getAttributeValue(null, "ContentType"))) return false;
                    valida = true;
                }
            }
            return valida;
        } finally {
            lector.close();
        }
    }
}
