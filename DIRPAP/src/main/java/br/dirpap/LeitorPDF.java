
package br.dirpap;

import java.io.File;
import java.io.IOException;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

public class LeitorPDF {

    public String extrairTexto(File arquivo) throws IOException {

        try (PDDocument pdf = Loader.loadPDF(arquivo)) {

            PDFTextStripper leitor = new PDFTextStripper();
            return leitor.getText(pdf);
        }
    }
}
