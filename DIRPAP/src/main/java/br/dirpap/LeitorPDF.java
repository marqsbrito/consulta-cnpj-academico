package br.dirpap;

import java.io.IOException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

public class LeitorPDF {

    public String extrairTexto(byte[] arquivo) throws IOException {
        // O PDF chega pelo servidor como bytes p/ n ser preciso salvá-lo no disco(espero que funcione ._. ).
        //Eu do futuro: funcionou :)
        try (PDDocument pdf = Loader.loadPDF(arquivo)) {
            if (pdf.getNumberOfPages() > 30) {
                throw new IOException("PDF com mais de 30 páginas; confira manualmente.");
            }
            return new PDFTextStripper().getText(pdf);
        }
    }
}
